package com.cyberspectraa.spacesoul.space;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.SoulCoreFlight;
import com.cyberspectraa.spacesoul.flight.AstroFlight;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.UUID;

/** Shared player gravity and Core environmental shield, replacing the Moon-only modifier. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID)
public final class MoonEnvironment {
    private static final UUID GRAVITY=UUID.fromString("da286729-93c4-45c1-b4e9-105d1a9d1a40");
    @SubscribeEvent public static void gravity(TickEvent.PlayerTickEvent e){
        if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p))return;
        var surface=PlanetSurfaces.of(p.level().dimension());
        var a=p.getAttribute(ForgeMod.ENTITY_GRAVITY.get());
        if(a!=null){
            var old=a.getModifier(GRAVITY);
            if(old!=null&&(surface==null||Math.abs(old.getAmount()-(surface.gravity-1))>1e-6)){a.removeModifier(GRAVITY);old=null;}
            if(surface!=null&&old==null)a.addTransientModifier(new AttributeModifier(GRAVITY,"Planetary gravity",surface.gravity-1,AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
        boolean space=SpaceTravel.SPACE.equals(p.level().dimension());
        if(space&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()){
            var q=AstroFlight.position(p).subtract(SolarSystem.sunCenter(p.level().getDayTime(),0));
            double gap=CloseBodyGeometry.gap(q.x,q.y,q.z,SolarSystem.SUN_HALF_EDGE);
            double heat=SolarHeat.intensity(gap);
            if(heat>0){
                if(p.tickCount%20==0)p.hurt(p.damageSources().onFire(),SolarHeat.damage(gap,SoulCoreFlight.hasCore(p)));
                if(p.tickCount%60==0)p.displayClientMessage(Component.literal("Solar heat! Move away from the Sun."),true);
            }
        }
        LifeSupport.tick(p,surface,space);
        // Retire the old duplicate vacuum damage timer.
        p.getPersistentData().remove("spacesoul_exposure");
    }
}
