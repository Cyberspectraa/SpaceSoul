package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.*;
import com.cyberspectraa.spacesoul.space.SpaceTravel;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Small vanilla particle trail; client only, no world entities or network traffic. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT)
public final class CoreFlightEffects {
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        Minecraft mc=Minecraft.getInstance();
        var p=mc.player;
        if(p==null||mc.level==null||!p.getAbilities().flying||p.isSpectator()||!SoulCoreFlight.hasCore(p)||mc.options.getCameraType().isFirstPerson())return;
        boolean cosmic=SpaceTravel.SPACE.equals(mc.level.dimension())&&AstroNetwork.client().enabled()&&AstroNetwork.client().speed()>10000;
        Vec3 velocity=p.getDeltaMovement();
        if(!cosmic&&velocity.lengthSqr()<.02)return;
        if(!cosmic&&p.tickCount%3!=0)return;
        Vec3 direction=cosmic?p.getLookAngle():velocity.normalize();
        Vec3 behind=p.position().add(0,.75,0).subtract(direction.scale(.65));
        for(int i=0;i<(cosmic?3:1);i++){
            double x=(p.getRandom().nextDouble()-.5)*.4,y=(p.getRandom().nextDouble()-.5)*.4,z=(p.getRandom().nextDouble()-.5)*.4;
            mc.level.addParticle(ParticleTypes.END_ROD,behind.x+x,behind.y+y,behind.z+z,-direction.x*.12,-direction.y*.12,-direction.z*.12);
        }
    }
}
