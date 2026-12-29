package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.ship.KestrelEntity;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Align torso at render time without changing the player's actual camera/look. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT)
public final class ShipPilotPose {
    private record Saved(float body,float old){}
    private static final java.util.Map<AbstractClientPlayer,Saved> saved=new java.util.WeakHashMap<>();
    @SubscribeEvent public static void before(RenderPlayerEvent.Pre e){
        if(!(e.getEntity() instanceof AbstractClientPlayer p)||!(p.getVehicle() instanceof KestrelEntity ship)||!ship.modern())return;
        float partial=e.getPartialTick(),yaw=Mth.rotLerp(partial,ship.yRotO,ship.getYRot());
        // LivingEntityRenderer derives riding yaw from vehicle only for LivingEntity vehicles.
        // Keep the torso forward; restore player animation state after rendering.
        saved.put(p,new Saved(p.yBodyRot,p.yBodyRotO));p.yBodyRot=yaw;p.yBodyRotO=yaw;
    }
    @SubscribeEvent public static void after(RenderPlayerEvent.Post e){
        if(e.getEntity() instanceof AbstractClientPlayer p){var s=saved.remove(p);if(s!=null){p.yBodyRot=s.body();p.yBodyRotO=s.old();}}
    }
    private ShipPilotPose(){}
}
