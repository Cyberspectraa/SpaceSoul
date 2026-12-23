package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.space.SpaceTravel;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = SpaceSoul.MOD_ID, value = Dist.CLIENT)
public final class SpaceFlight {
    private static final double THRUST = 0.055;
    private static final double BOOST_THRUST = 0.095;
    private static final double CRUISE_SPEED = 1.0;
    private static final double BOOST_SPEED = 2.0;
    private static final KeyMapping BRAKE = new KeyMapping(
            "key.spacesoul.brake", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, "key.categories.spacesoul");
    private static LocalPlayer activePlayer;
    private static Vec3 momentum = Vec3.ZERO;
    private static Vec3 previousPosition;

    private SpaceFlight() {}

    @Mod.EventBusSubscriber(modid = SpaceSoul.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Keys {
        @SubscribeEvent
        public static void register(RegisterKeyMappingsEvent event) {
            event.register(BRAKE);
        }
    }

    @SubscribeEvent
    public static void resetOutsideSpace(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player != activePlayer || !SpaceTravel.SPACE.equals(player.level().dimension())) {
            reset();
        }
    }

    @SubscribeEvent
    public static void updateMovement(MovementInputUpdateEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!(event.getEntity() instanceof LocalPlayer player) || player != minecraft.player) return;
        if (!SpaceTravel.SPACE.equals(player.level().dimension()) || !player.getAbilities().flying
                || player.isPassenger() || !player.isAlive()) {
            reset();
            return;
        }
        // Drop old momentum on dimension changes, respawns, or server position corrections.
        if (activePlayer != player || previousPosition == null
                || player.position().distanceToSqr(previousPosition) > 16.0) {
            momentum = Vec3.ZERO;
        }
        activePlayer = player;
        previousPosition = player.position();
        if (player.horizontalCollision) momentum = new Vec3(0, momentum.y, 0);
        if (player.verticalCollision) momentum = new Vec3(momentum.x, 0, momentum.z);

        Input input = event.getInput();
        boolean boost = minecraft.options.keySprint.isDown();
        double forward = (input.up ? 1 : 0) - (input.down ? 1 : 0);
        double strafe = (input.left ? 1 : 0) - (input.right ? 1 : 0);
        double vertical = (input.jumping ? 1 : 0) - (input.shiftKeyDown ? 1 : 0);
        double yaw = Math.toRadians(player.getYRot());
        Vec3 sideways = new Vec3(Math.cos(yaw), 0, Math.sin(yaw));
        Vec3 thrust = player.getLookAngle().scale(forward).add(sideways.scale(strafe)).add(0, vertical, 0);

        if (BRAKE.isDown()) {
            momentum = momentum.scale(0.70);
            if (momentum.lengthSqr() < 0.000225) momentum = Vec3.ZERO;
        } else if (thrust.lengthSqr() > 0.0001) {
            // Releasing boost must not erase accumulated momentum.
            double limit = boost ? BOOST_SPEED : Math.max(CRUISE_SPEED, momentum.length());
            momentum = momentum.add(thrust.normalize().scale(boost ? BOOST_THRUST : THRUST));
            if (momentum.lengthSqr() > limit * limit) momentum = momentum.normalize().scale(limit);
        }

        // Vanilla flying provides collision handling and normal movement packets.
        // Suppress its directional input and replace its per-tick damped velocity
        // with our independent, persistent momentum before movement is integrated.
        input.forwardImpulse = 0;
        input.leftImpulse = 0;
        input.up = input.down = input.left = input.right = false;
        input.jumping = input.shiftKeyDown = false;
        player.setSprinting(false);
        player.setDeltaMovement(momentum);
    }

    private static void reset() {
        activePlayer = null;
        previousPosition = null;
        momentum = Vec3.ZERO;
    }
}
