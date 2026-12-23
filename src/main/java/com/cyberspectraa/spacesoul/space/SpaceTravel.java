package com.cyberspectraa.spacesoul.space;

import com.cyberspectraa.spacesoul.SpaceSoul;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SpaceSoul.MOD_ID)
public final class SpaceTravel {
    public static final ResourceKey<Level> SPACE = ResourceKey.create(
            Registries.DIMENSION, new ResourceLocation(SpaceSoul.MOD_ID, "space"));
    private static final String DATA = "spacesoul_travel";
    private static final double ENTRY_Y = 128.0;

    private SpaceTravel() {}

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("spacesoul")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("space").executes(context -> enter(context.getSource())))
                .then(Commands.literal("return").executes(context -> leave(context.getSource())))
                .then(Commands.literal("look")
                    .then(Commands.literal("earth").executes(context -> look(context.getSource(),0)))
                    .then(Commands.literal("moon").executes(context -> look(context.getSource(),1)))
                    .then(Commands.literal("sun").executes(context -> look(context.getSource(),2)))));
    }

    private static int enter(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        if (inSpace(player)) {
            source.sendFailure(Component.literal("You are already in space."));
            return 0;
        }
        ServerLevel destination = source.getServer().getLevel(SPACE);
        if (destination == null) {
            source.sendFailure(Component.literal("Space dimension is unavailable."));
            return 0;
        }
        // Save the actual departure point once; repeat entries must not overwrite it.
        restoreFlight(player);
        CompoundTag data = new CompoundTag();
        data.putString("dimension", player.level().dimension().location().toString());
        data.putDouble("x", player.getX());
        data.putDouble("y", player.getY());
        data.putDouble("z", player.getZ());
        data.putFloat("yaw", player.getYRot());
        data.putFloat("pitch", player.getXRot());
        player.getPersistentData().put(DATA, data);
        player.stopRiding();
        player.teleportTo(destination, 0.5, ENTRY_Y, 0.5, 0.0F, 0.0F);
        enableFlight(player);
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0;
        source.sendSuccess(() -> Component.literal("Welcome to space! Earth is ahead. W/A/S/D to thrust, Ctrl to boost, X to brake. Fly toward Earth to land, or use /spacesoul return."), false);
        return 1;
    }

    private static int look(CommandSourceStack source,int body) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player=source.getPlayerOrException();
        if(!inSpace(player)){
            source.sendFailure(Component.literal("Enter space first with /spacesoul space."));
            return 0;
        }
        long day=player.level().getDayTime();
        Vec3 center=body==0?EarthPlanet.CENTER:body==1?SolarSystem.moonCenter(day,0):SolarSystem.sunCenter(day,0);
        Vec3 direction=center.subtract(player.getEyePosition()).normalize();
        float yaw=(float)Math.toDegrees(Math.atan2(-direction.x,direction.z));
        float pitch=(float)-Math.toDegrees(Math.atan2(direction.y,Math.hypot(direction.x,direction.z)));
        player.connection.teleport(player.getX(),player.getY(),player.getZ(),yaw,pitch);
        return 1;
    }

    private static int leave(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return returnToSurface(source.getPlayerOrException(), source, false);
    }

    private static int returnToSurface(ServerPlayer player, CommandSourceStack source, boolean earthLanding) {
        if (!inSpace(player)) {
            source.sendFailure(Component.literal("You are not in the SpaceSoul space dimension."));
            return 0;
        }
        CompoundTag data = player.getPersistentData().getCompound(DATA);
        ResourceLocation id = ResourceLocation.tryParse(data.getString("dimension"));
        ServerLevel destination = id == null ? null : source.getServer().getLevel(
                ResourceKey.create(Registries.DIMENSION, id));
        double x = data.getDouble("x"), y = data.getDouble("y"), z = data.getDouble("z");
        float yaw = data.getFloat("yaw"), pitch = data.getFloat("pitch");
        // A missing or obstructed departure point falls back to the Overworld spawn area.
        if (destination == null || destination.dimension().equals(SPACE)
                || (earthLanding && !destination.dimension().equals(Level.OVERWORLD))
                || !safeReturn(player, destination, x, y, z)) {
            destination = source.getServer().overworld();
            BlockPos spawn = destination.getSharedSpawnPos();
            BlockPos surface = destination.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn);
            x = surface.getX() + 0.5;
            y = Math.max(surface.getY(), destination.getMinBuildHeight() + 1);
            z = surface.getZ() + 0.5;
            if (!safeReturn(player, destination, x, y, z)) {
                source.sendFailure(Component.literal("Return location is obstructed. Ask an operator to teleport you to a safe location."));
                return 0;
            }
        }
        player.stopRiding();
        player.teleportTo(destination, x, y, z, yaw, pitch);
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0;
        restoreFlight(player);
        player.getPersistentData().remove(DATA);
        source.sendSuccess(() -> Component.literal(earthLanding ? "Landed on Earth (Overworld)." : "Returned from space."), false);
        return 1;
    }

    private static boolean safeReturn(ServerPlayer player, ServerLevel level, double x, double y, double z) {
        BlockPos feet = BlockPos.containing(x, y, z);
        if (y < level.getMinBuildHeight() || y >= level.getMaxBuildHeight()
                || !level.getWorldBorder().isWithinBounds(feet)) return false;
        level.getChunkAt(feet);
        if (!level.noCollision(player, player.getBoundingBox().move(x - player.getX(), y - player.getY(), z - player.getZ()))) return false;
        if (player.isCreative() || player.isSpectator()) return true;
        BlockPos below = feet.below();
        return level.getBlockState(below).isFaceSturdy(level, below, net.minecraft.core.Direction.UP)
                && level.getFluidState(feet).isEmpty() && level.getFluidState(feet.above()).isEmpty();
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (!inSpace(player)) {
            restoreFlight(player);
            return;
        }
        enableFlight(player);
        player.fallDistance = 0;
        // The server owns landing detection. Earth is linked to the existing Overworld.
        if (EarthPlanet.isInLandingZone(player.position(), player.level().getDayTime()) && player.tickCount % 10 == 0) {
            if (returnToSurface(player, player.createCommandSourceStack(), true) != 0) return;
        }
        // The build height is not a physical floor in space. Stay within the
        // vanilla packet-coordinate range while the deep-space rebase is pending.
        if (Math.abs(player.getY()) > 15000000) {
            player.connection.teleport(0.5,ENTRY_Y,0.5,0,0);
            player.setDeltaMovement(Vec3.ZERO);
        }
    }

    @SubscribeEvent
    public static void protectFromVoid(LivingAttackEvent event) {
        if(event.getEntity() instanceof ServerPlayer player && inSpace(player)
                && event.getSource().is(DamageTypes.FELL_OUT_OF_WORLD)) event.setCanceled(true);
    }

    private static boolean inSpace(ServerPlayer player) {
        return player.level().dimension().equals(SPACE);
    }

    private static String mode(ServerPlayer player) {
        return player.gameMode.getGameModeForPlayer().getName();
    }

    private static void enableFlight(ServerPlayer player) {
        Abilities abilities = player.getAbilities();
        CompoundTag data = player.getPersistentData().getCompound(DATA);
        if (!data.getBoolean("managedFlight") || !mode(player).equals(data.getString("flightMode"))) {
            data.putBoolean("managedFlight", true);
            data.putBoolean("previousMayfly", abilities.mayfly);
            data.putBoolean("previousFlying", abilities.flying);
            data.putString("flightMode", mode(player));
            player.getPersistentData().put(DATA, data);
        }
        if (!abilities.mayfly || !abilities.flying) {
            abilities.mayfly = true;
            abilities.flying = true;
            player.onUpdateAbilities();
        }
    }

    private static void restoreFlight(ServerPlayer player) {
        CompoundTag data = player.getPersistentData().getCompound(DATA);
        if (!data.getBoolean("managedFlight")) return;
        Abilities abilities = player.getAbilities();
        if (mode(player).equals(data.getString("flightMode"))) {
            abilities.mayfly = data.getBoolean("previousMayfly");
            abilities.flying = abilities.mayfly && data.getBoolean("previousFlying");
            player.onUpdateAbilities();
        }
        data.remove("managedFlight");
        player.getPersistentData().put(DATA, data);
    }
}
