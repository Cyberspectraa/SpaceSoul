package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.*;
import com.cyberspectraa.spacesoul.space.SpaceTravel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT)
public final class CoreLocalFlight {
    private static LocalPlayer owner;
    private static Vec3 velocity=Vec3.ZERO,previous;
    @SubscribeEvent public static void movement(MovementInputUpdateEvent e){
        Minecraft mc=Minecraft.getInstance();
        if(!(e.getEntity() instanceof LocalPlayer p)||p!=mc.player)return;
        if(TransitionHud.locked()){
            var in=e.getInput();in.forwardImpulse=0;in.leftImpulse=0;in.up=in.down=in.left=in.right=false;in.jumping=in.shiftKeyDown=false;
            velocity=Vec3.ZERO;p.setDeltaMovement(Vec3.ZERO);return;
        }
        if(!SpaceTravel.SPACE.equals(p.level().dimension())||!p.getAbilities().flying||p.isSpectator()||(!SoulCoreFlight.hasCore(p)&&!p.isCreative())){owner=null;velocity=Vec3.ZERO;previous=null;return;}
        if(owner!=p||previous==null||p.position().distanceToSqr(previous)>36)velocity=Vec3.ZERO;
        owner=p;previous=p.position();var in=e.getInput();
        double f=(in.up?1:0)-(in.down?1:0),s=(in.left?1:0)-(in.right?1:0),v=(in.jumping?1:0)-(in.shiftKeyDown?1:0);
        double yaw=Math.toRadians(p.getYRot());
        Vec3 desired=p.getLookAngle().scale(f).add(new Vec3(Math.cos(yaw),0,Math.sin(yaw)).scale(s)).add(0,v,0);
        boolean cosmic=AstroNetwork.client().enabled();
        desired=desired.lengthSqr()>0&&!cosmic?desired.normalize().scale(mc.options.keySprint.isDown()?2.7:1.1):Vec3.ZERO;
        velocity=velocity.lerp(desired,cosmic?.65:.27);
        if(velocity.lengthSqr()<.000025)velocity=Vec3.ZERO;
        if(p.horizontalCollision)velocity=new Vec3(0,velocity.y,0);
        if(p.verticalCollision)velocity=new Vec3(velocity.x,0,velocity.z);
        in.forwardImpulse=0;in.leftImpulse=0;in.up=in.down=in.left=in.right=false;in.jumping=in.shiftKeyDown=false;
        p.setSprinting(false);p.setDeltaMovement(velocity);
    }
}
