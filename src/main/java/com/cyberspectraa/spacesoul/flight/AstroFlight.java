package com.cyberspectraa.spacesoul.flight;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.space.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;

/** Server-owned travel in metres, independent of vanilla chunk coordinates. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID)
public final class AstroFlight {
    public static final List<String> BODIES=List.of("earth","moon","sun","mercury","venus","mars","jupiter","saturn","uranus","neptune");
    public static final double[] SPEEDS={10000,100000,1000000,10000000,299792458,2997924580.0,29979245800.0};
    public static final int DEFAULT_GEAR=2;
    private static final String OFFSET="spacesoul_astro_offset";
    private static final double LIMIT=1e14;
    private static final Vec3 ANCHOR=new Vec3(.5,128,.5);
    private static final Map<UUID,Session> SESSIONS=new HashMap<>();
    private static final class Session {
        boolean enabled,thrust;
        int gear=DEFAULT_GEAR,target=0,lastInput=-10000,lastControl=-10000;
        Vec3 previous;
        double speed;
    }
    private AstroFlight(){}
    private static boolean space(ServerPlayer p){return SpaceTravel.SPACE.equals(p.level().dimension());}
    private static boolean eligible(ServerPlayer p){return space(p)&&p.isAlive()&&!p.isSpectator()&&!p.isPassenger()&&SoulCoreFlight.hasCore(p);}
    private static Session session(ServerPlayer p){return SESSIONS.computeIfAbsent(p.getUUID(),id->new Session());}

    public static Vec3 offset(ServerPlayer p){
        CompoundTag t=p.getPersistentData().getCompound(OFFSET);
        Vec3 v=new Vec3(t.getDouble("x"),t.getDouble("y"),t.getDouble("z"));
        return valid(v)?v:Vec3.ZERO;
    }
    private static boolean valid(Vec3 v){
        return Double.isFinite(v.x)&&Double.isFinite(v.y)&&Double.isFinite(v.z)
                &&Math.max(Math.abs(v.x),Math.max(Math.abs(v.y),Math.abs(v.z)))<=LIMIT;
    }
    private static void save(ServerPlayer p,Vec3 v){
        CompoundTag t=new CompoundTag();t.putDouble("x",v.x);t.putDouble("y",v.y);t.putDouble("z",v.z);
        p.getPersistentData().put(OFFSET,t);
    }
    public static Vec3 position(ServerPlayer p){return p.position().add(offset(p));}
    public static void clear(ServerPlayer p){
        p.getPersistentData().remove(OFFSET);SESSIONS.remove(p.getUUID());
        AstroNetwork.sync(p,Vec3.ZERO,false,DEFAULT_GEAR,0,0,false);
    }
    public static void target(ServerPlayer p,String body){
        int i=BODIES.indexOf(body);
        if(space(p)&&i>=0){Session s=session(p);s.target=i;sync(p,s);}
    }
    private static void sync(ServerPlayer p,Session s){
        AstroNetwork.sync(p,offset(p),s.enabled,s.gear,s.target,s.speed,eligible(p));
    }
    public static void input(ServerPlayer p,int action){
        if(!space(p)||!p.isAlive())return;
        Session s=session(p);
        if(action==0){s.thrust=false;s.lastInput=p.tickCount;return;}
        if(action==1){if(eligible(p)&&s.enabled){s.thrust=true;s.lastInput=p.tickCount;}return;}
        if(p.tickCount-s.lastControl<3)return;
        if(action==5){s.target=(s.target+1)%BODIES.size();}
        else if(action==6){s.target=(s.target+BODIES.size()-1)%BODIES.size();}
        else{
            if(!eligible(p))return;
            switch(action){
                case 2 -> {
                    s.enabled=!s.enabled;s.thrust=false;s.speed=0;
                    if(s.enabled)SoulCoreFlight.arriveInSpace(p);
                    p.displayClientMessage(Component.literal(s.enabled?"Cosmic flight enabled. Hold W to travel.":"Cosmic flight disabled."),true);
                }
                case 3 -> s.gear=Math.min(SPEEDS.length-1,s.gear+1);
                case 4 -> s.gear=Math.max(0,s.gear-1);
                default -> {return;}
            }
        }
        s.lastControl=p.tickCount;sync(p,s);
    }

    /** Runs once after local flight integration. A missing heartbeat stops thrust. */
    public static void tick(ServerPlayer p){
        if(!space(p)){
            if(SESSIONS.containsKey(p.getUUID())||p.getPersistentData().contains(OFFSET))clear(p);
            return;
        }
        Session s=session(p);
        Vec3 local=p.position();
        double localSpeed=s.previous==null?0:Math.min(100000,local.distanceTo(s.previous)*20);
        s.previous=local;
        if(!eligible(p)){s.enabled=false;s.thrust=false;}
        if(p.tickCount-s.lastInput>10)s.thrust=false;
        Vec3 next=offset(p);boolean changed=false;
        double travelSpeed=0;
        if(s.enabled&&s.thrust){
            Vec3 start=local.add(next);
            Vec3 step=p.getLookAngle().normalize().scale(SPEEDS[s.gear]/20);
            double fraction=allowedFraction(start,step,p.level().getDayTime());
            Vec3 advance=step.scale(fraction);
            Vec3 candidate=next.add(advance);
            if(valid(candidate)){next=candidate;changed=advance.lengthSqr()>0;travelSpeed=advance.length()*20;}
            else fraction=0;
            if(fraction<1){
                s.enabled=false;s.thrust=false;
                p.displayClientMessage(Component.literal("Cosmic flight stopped at a celestial safety boundary."),true);
            }
        }
        // Local space is currently empty. Rebase coordinates without changing astronomical position.
        if(Math.max(Math.abs(local.x),Math.max(Math.abs(local.y-128),Math.abs(local.z)))>16384){
            Vec3 shifted=next.add(local.subtract(ANCHOR));
            if(valid(shifted)){
                next=shifted;changed=true;
                p.connection.teleport(ANCHOR.x,ANCHOR.y,ANCHOR.z,p.getYRot(),p.getXRot());
                p.setDeltaMovement(Vec3.ZERO);s.previous=ANCHOR;
            }
        }
        if(changed)save(p,next);
        s.speed=travelSpeed>0?travelSpeed:localSpeed;
        if(changed||s.enabled||p.tickCount%5==0)sync(p,s);
    }
    private static double allowedFraction(Vec3 start,Vec3 step,long day){
        double hit=1;
        SolarSystem.Frame earth=SolarSystem.earthFrame(day,0),moon=SolarSystem.moonFrame(day,0);
        hit=Math.min(hit,entry(earth.toLocal(start.subtract(EarthPlanet.CENTER)),earth.toLocal(step),
                EarthPlanet.HALF_EDGE+EarthPlanet.LANDING_MARGIN+100));
        hit=Math.min(hit,entry(moon.toLocal(start.subtract(SolarSystem.moonCenter(day,0))),moon.toLocal(step),SolarSystem.MOON_HALF_EDGE+100000));
        hit=Math.min(hit,entry(start.subtract(SolarSystem.sunCenter(day,0)),step,SolarSystem.SUN_HALF_EDGE+1000000));
        for(PlanetCatalog planet:PlanetCatalog.values()){
            if(planet==PlanetCatalog.EARTH)continue;
            SolarSystem.Frame frame=planet.frame(day,0);
            hit=Math.min(hit,entry(frame.toLocal(start.subtract(planet.center(day,0))),frame.toLocal(step),planet.halfEdge+100000));
        }
        return hit<1?Math.max(0,hit-10/Math.max(1,step.length())):1;
    }
    /** Segment versus expanded cube; permits outward movement when already inside. */
    static double entry(Vec3 start,Vec3 step,double half){
        double[] p={start.x,start.y,start.z},d={step.x,step.y,step.z};
        double before=Math.max(Math.abs(p[0]),Math.max(Math.abs(p[1]),Math.abs(p[2])));
        if(before<=half){
            double after=Math.max(Math.abs(p[0]+d[0]),Math.max(Math.abs(p[1]+d[1]),Math.abs(p[2]+d[2])));
            return after>before&&start.dot(step)>0?1:0;
        }
        double near=0,far=1;
        for(int i=0;i<3;i++){
            if(Math.abs(d[i])<1e-12){if(Math.abs(p[i])>half)return 1;continue;}
            double a=(-half-p[i])/d[i],b=(half-p[i])/d[i];
            near=Math.max(near,Math.min(a,b));far=Math.min(far,Math.max(a,b));
            if(near>far)return 1;
        }
        return near<=1&&far>0?near:1;
    }
    public static double surfaceDistance(String body,Vec3 position,long day,float partial){
        Vec3 relative=position.subtract(SolarSystem.bodyCenter(body,day,partial));
        double half;
        if(body.equals("sun"))half=SolarSystem.SUN_HALF_EDGE;
        else if(body.equals("moon")){half=SolarSystem.MOON_HALF_EDGE;relative=SolarSystem.moonFrame(day,partial).toLocal(relative);}
        else if(body.equals("earth")){half=EarthPlanet.HALF_EDGE;relative=SolarSystem.earthFrame(day,partial).toLocal(relative);}
        else{PlanetCatalog p=PlanetCatalog.valueOf(body.toUpperCase(Locale.ROOT));half=p.halfEdge;relative=p.frame(day,partial).toLocal(relative);}
        return Math.sqrt(Math.pow(Math.max(0,Math.abs(relative.x)-half),2)+Math.pow(Math.max(0,Math.abs(relative.y)-half),2)+Math.pow(Math.max(0,Math.abs(relative.z)-half),2));
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){SESSIONS.remove(event.getEntity().getUUID());}
    @SubscribeEvent public static void stopped(ServerStoppedEvent event){SESSIONS.clear();}
}
