package com.cyberspectraa.spacesoul.space;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.cyberspectraa.spacesoul.item.AtmosphereDisc;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Environmental field replaces finite oxygen consumption. No duplicate vanilla air timer. */
public final class LifeSupport {
    private static final String EXPOSURE="spacesoul_unshielded";
    public static void tick(ServerPlayer p,PlanetSurfaces surface,boolean space){
        if(!p.isAlive())return;
        var data=p.getPersistentData();data.remove("spacesoul_oxygen");
        boolean hostile=surface!=null||space;
        boolean exempt=p.isCreative()||p.isSpectator();
        boolean cabin=p.getVehicle() instanceof com.cyberspectraa.spacesoul.ship.KestrelEntity ship&&ship.cabinProtects(p);
        if(!cabin){var walking=com.cyberspectraa.spacesoul.ship.CabinTravel.ship(p);cabin=walking!=null&&walking.cabinProtects(p);}
        boolean shield=AtmosphereDisc.equipped(p)||cabin;
        String id=space?"space":surface==null?"earth":surface.id;
        PlanetIdentity profile=PlanetIdentity.of(id);
        double sunlight=.5;
        if(surface!=null&&!surface.atmosphereOnly()){
            long day=p.level().getDayTime();Vec3 light=SolarSystem.sunCenter(day,0).subtract(SolarSystem.bodyCenter(id,day,0)).normalize();
            sunlight=Math.max(0,surface.up(day,0).dot(light));
        }
        int temperature=profile.temperature(sunlight);
        if(shield&&p.isEyeInFluid(net.minecraft.tags.FluidTags.WATER))p.setAirSupply(p.getMaxAirSupply());
        if(hostile&&!shield&&!exempt){
            int ticks=FieldProtection.exposure(data.getInt(EXPOSURE),hostile,shield,exempt);data.putInt(EXPOSURE,ticks);
            if(ticks==1||p.tickCount%100==0)p.displayClientMessage(net.minecraft.network.chat.Component.literal("Environmental field offline! Equip an Atmosphere Module or reach breathable shelter."),true);
            if(FieldProtection.damage(ticks)&&p.tickCount%40==0)p.hurt(p.damageSources().drown(),2);
            if(FieldProtection.damage(ticks)&&p.tickCount%100==0&&surface!=null){
                if(temperature>80)p.hurt(p.damageSources().onFire(),2);
                else if(temperature<-80||profile.pressure()>5)p.hurt(p.damageSources().magic(),1);
            }
        }else data.remove(EXPOSURE);
        if(p.tickCount%10==0)AstroNetwork.life(p,shield||exempt,hostile,temperature);
    }
    private LifeSupport(){}
}
