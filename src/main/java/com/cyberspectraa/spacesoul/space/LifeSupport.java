package com.cyberspectraa.spacesoul.space;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.cyberspectraa.spacesoul.flight.SoulCoreFlight;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Uses player persistent data, not vanilla underwater air or a second suffocation timer. */
public final class LifeSupport {
    private static final String KEY="spacesoul_oxygen";
    public static boolean breathable(ServerPlayer p){return net.minecraft.world.level.Level.OVERWORLD.equals(p.level().dimension())&&!p.isEyeInFluid(net.minecraft.tags.FluidTags.WATER)&&!p.isEyeInFluid(net.minecraft.tags.FluidTags.LAVA);}
    public static boolean refill(ServerPlayer p){
        int old=p.getPersistentData().contains(KEY)?p.getPersistentData().getInt(KEY):OxygenReserve.MAX;
        if(old>=OxygenReserve.MAX)return false;
        p.getPersistentData().putInt(KEY,OxygenReserve.refill(old));return true;
    }
    public static void tick(ServerPlayer p,PlanetSurfaces surface,boolean space){
        if(!p.isAlive())return;
        var data=p.getPersistentData();
        boolean hostile=surface!=null||space;
        boolean exempt=p.isCreative()||p.isSpectator();
        boolean core=SoulCoreFlight.hasCore(p);
        int old=data.contains(KEY)?data.getInt(KEY):OxygenReserve.MAX;
        // Only normal air refills the reserve. Do not refill while submerged.
        boolean breathable=breathable(p);
        int charge=exempt?OxygenReserve.MAX:!hostile&&!breathable?old:OxygenReserve.tick(old,breathable,core);
        data.putInt(KEY,charge);
        String id=space?"space":surface==null?"earth":surface.id;
        PlanetIdentity profile=PlanetIdentity.of(id);
        double sunlight=.5;
        if(surface!=null&&!surface.atmosphereOnly()){
            long day=p.level().getDayTime();Vec3 light=SolarSystem.sunCenter(day,0).subtract(SolarSystem.bodyCenter(id,day,0)).normalize();
            sunlight=Math.max(0,surface.up(day,0).dot(light));
        }
        int temperature=profile.temperature(sunlight);
        if(hostile&&!exempt&&charge==0&&p.tickCount%40==0)p.hurt(p.damageSources().drown(),2);
        // Core provides basic thermal/pressure shielding. Unshielded exposure is dangerous even with stored oxygen.
        if(hostile&&!exempt&&!core&&surface!=null&&charge<OxygenReserve.MAX*.8&&p.tickCount%100==0){
            if(temperature>80)p.hurt(p.damageSources().onFire(),2);
            else if(temperature<-80||profile.pressure()>5)p.hurt(p.damageSources().magic(),1);
        }
        if(p.tickCount%20==0||old==OxygenReserve.MAX&&charge!=old||old>0&&charge==0||old<OxygenReserve.MAX&&charge==OxygenReserve.MAX){
            AstroNetwork.life(p,charge,hostile,temperature);
        }
    }
    private LifeSupport(){}
}
