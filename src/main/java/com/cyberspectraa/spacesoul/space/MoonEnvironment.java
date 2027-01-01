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
    private static void applyGravity(net.minecraft.world.entity.LivingEntity entity,double gravity){
        var attribute=entity.getAttribute(ForgeMod.ENTITY_GRAVITY.get());if(attribute==null)return;
        var old=attribute.getModifier(GRAVITY);
        if(old!=null&&Math.abs(old.getAmount()-(gravity-1))>1e-6){attribute.removeModifier(GRAVITY);old=null;}
        if(gravity!=1&&old==null)attribute.addTransientModifier(new AttributeModifier(GRAVITY,"Planetary gravity",gravity-1,AttributeModifier.Operation.MULTIPLY_TOTAL));
    }
    @SubscribeEvent public static void creatureGravity(net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent e){
        var entity=e.getEntity();
        if(entity instanceof net.minecraft.world.entity.player.Player||entity.level().isClientSide||entity.tickCount%20!=0)return;
        var surface=PlanetSurfaces.of(entity.level().dimension());
        applyGravity(entity,CompressedSol.vacuum(entity.level())?0:surface==null?1:surface.gravity);
    }
    /** Vanilla fall damage is based on distance, not the planet's gravitational acceleration. */
    @SubscribeEvent public static void fall(net.minecraftforge.event.entity.living.LivingFallEvent e){
        var entity=e.getEntity();if(entity.level().isClientSide)return;
        if(entity instanceof ServerPlayer p&&com.cyberspectraa.spacesoul.ship.CabinTravel.walking(p))return;
        double gravity=EntityGravity.factor(entity.level());
        if(gravity<=.001){e.setCanceled(true);entity.fallDistance=0;return;}
        if(gravity<1)e.setDistance((float)(e.getDistance()*gravity));
    }
    @SubscribeEvent public static void gravity(TickEvent.PlayerTickEvent e){
        if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p))return;
        var surface=PlanetSurfaces.of(p.level().dimension());
        boolean space=CompressedSol.vacuum(p.level());
        applyGravity(p,space?(com.cyberspectraa.spacesoul.ship.CabinTravel.walking(p)?1:0):surface==null?1:surface.gravity);
        if(space&&!CompressedSol.physical(p.level())&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()){
            var q=AstroFlight.position(p).subtract(SolarSystem.sunCenter(p.level().getDayTime(),0));
            double gap=CloseBodyGeometry.gap(q.x,q.y,q.z,SolarSystem.SUN_HALF_EDGE);
            double heat=SolarHeat.intensity(gap);
            if(heat>0){
                float damage=SolarHeat.damage(gap,com.cyberspectraa.spacesoul.item.AtmosphereDisc.equipped(p));
                if(damage>0&&p.tickCount%20==0)p.hurt(p.damageSources().onFire(),damage);
                if(p.tickCount%60==0)p.displayClientMessage(Component.literal(damage>0?"Solar heat! Move away from the Sun.":"Solar heating increasing."),true);
            }
        }
        LifeSupport.tick(p,surface,space);
        // Retire the old duplicate vacuum damage timer.
        p.getPersistentData().remove("spacesoul_exposure");
    }
}
