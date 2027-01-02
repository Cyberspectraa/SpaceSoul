package com.cyberspectraa.spacesoul.flight;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.space.*;
import com.cyberspectraa.spacesoul.ship.CabinTravel;
import com.cyberspectraa.spacesoul.ship.CabinPolicy;
import com.cyberspectraa.spacesoul.ship.KestrelEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;

/** Server-owned travel in metres, independent of vanilla chunk coordinates. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID)
public final class AstroFlight {
    public static final List<String> BODIES=List.of("earth","moon","sun","mercury","venus","mars","jupiter","saturn","uranus","neptune","phobos","deimos","io","europa","ganymede","callisto","titan","enceladus","triton","pluto");
    public static final double[] SPEEDS={10000,100000,1000000,10000000,299792458,2997924580.0,29979245800.0};
    public static final int DEFAULT_GEAR=2;
    private static final String BELT_CELL="spacesoul_belt_cell",BELT_EXIT="spacesoul_belt_exit";
    private static final String SITE="spacesoul_asteroid_site";
    private static final String OFFSET="spacesoul_astro_offset";
    private static final String ORBIT_BODY="spacesoul_orbit_body",ORBIT_DAY="spacesoul_orbit_day";
    private static final int COORDINATE_VERSION=2;
    private static final double LIMIT=1e14;
    private static final Vec3 ANCHOR=new Vec3(.5,128,.5);
    private static final Map<UUID,Session> SESSIONS=new HashMap<>();
    private static final Map<UUID,Session> SHIP_SESSIONS=new HashMap<>();
    private static final class Session {
        boolean enabled,thrust,automatic,enterOnArrival;
        int gear=DEFAULT_GEAR,target=0,lastInput=-10000,lastControl=-10000,controls;
        Vec3 previous,anchor,pendingFrame;
        SharedSpaceStore.Region shared;
        Vec3 localVelocity=Vec3.ZERO;
        int sharedRetry,sharedWait,settledTicks;
        int frameWait;
        MinorBodies site;
        boolean suppressBelt;
        int beltCell=-1,guideBelt=-1;
        String parked;
        long parkedDay;
        double speed,frameTravel;
        int lastFrameProbe=-1000;
        Vec3 velocity=Vec3.ZERO;
        boolean initialized;
        Vec3 guideStart;
        int guideTicks,guideDuration;
        Vec3 guideDirection,guideWaypoint;
    }
    private AstroFlight(){}
    private static boolean space(ServerPlayer p){return SpaceTravel.SPACE.equals(p.level().dimension());}
    private static boolean shipPilot(ServerPlayer p){return p.getVehicle() instanceof com.cyberspectraa.spacesoul.ship.KestrelEntity ship&&ship.getFirstPassenger()==p;}
    private static KestrelEntity navigationShip(ServerPlayer p){
        if(shipPilot(p))return (KestrelEntity)p.getVehicle();
        return CabinTravel.ship(p);
    }
    private static Vec3 navigationLocal(ServerPlayer p){
        KestrelEntity ship=navigationShip(p);return ship==null?p.position():ship.seatPosition();
    }
    public static boolean canWalk(ServerPlayer p,KestrelEntity ship){
        if(CompressedSol.physical(p.level()))return CompressedSolFlight.canWalk(p,ship);
        Session s=SESSIONS.get(p.getUUID());
        return s!=null&&shipPilot(p)&&s.shared!=null&&s.pendingFrame==null&&ship.localSpaceInput(p)==0&&CabinPolicy.stationary(s.speed,s.localVelocity.length(),ship.getDeltaMovement().length(),s.settledTicks)&&CabinPolicy.canWalk(NaturalTravel.busy(p),s.initialized,s.enabled,s.automatic,ship.hullPitch(),ship.cabinBank());
    }
    /** Dismount brakes local motion atomically. Preserve an already running guided route. */
    public static void settleCabin(ServerPlayer p,KestrelEntity ship){
        if(CompressedSol.physical(p.level())){CompressedSolFlight.stop(p);ship.setDeltaMovement(Vec3.ZERO);ship.cosmicSpeed(0);p.setDeltaMovement(Vec3.ZERO);return;}
        Session s=SESSIONS.get(p.getUUID());
        if(s==null)return;
        s.localVelocity=Vec3.ZERO;s.controls=0;s.thrust=false;
        if(!s.automatic){s.velocity=Vec3.ZERO;s.speed=0;ship.cosmicSpeed(0);}
        s.previous=ship.seatPosition();
        ship.setDeltaMovement(Vec3.ZERO);p.setDeltaMovement(Vec3.ZERO);p.fallDistance=0;
    }
    public static boolean navigationBusy(ServerPlayer p){
        if(CompressedSol.physical(p.level()))return CompressedSolFlight.navigationBusy(p);
        Session s=SESSIONS.get(p.getUUID());return s!=null&&(s.enabled||s.automatic||s.pendingFrame!=null);
    }
    public static void stopCabinRoute(ServerPlayer p){
        if(CompressedSol.physical(p.level())){CompressedSolFlight.stop(p);return;}
        Session s=SESSIONS.get(p.getUUID());
        if(s!=null){s.enabled=false;s.automatic=false;s.thrust=false;s.enterOnArrival=false;s.controls=0;s.velocity=Vec3.ZERO;s.pendingFrame=null;s.frameWait=0;s.speed=0;s.localVelocity=Vec3.ZERO;}
    }
    /** Hold and guided travel must never use the player's head yaw to steer the hull. */
    public static boolean manualShipSteering(ServerPlayer p){
        Session s=SESSIONS.get(p.getUUID());
        return s!=null&&com.cyberspectraa.spacesoul.ship.NomadHelm.manual(s.enabled,s.automatic,s.thrust,AdaptiveCruise.moving(s.controls),p.tickCount-s.lastInput<=8);
    }
    public static Vec3 ambientAnchor(ServerPlayer p){
        Session s=SESSIONS.get(p.getUUID());return space(p)&&s!=null&&s.initialized&&s.shared!=null&&!s.enabled&&!NaturalTravel.busy(p)?s.shared.anchor():null;
    }
    public static boolean sharedLocalMode(ServerPlayer p){if(CompressedSol.physical(p.level()))return true;Session s=SESSIONS.get(p.getUUID());return s!=null&&s.shared!=null&&!s.enabled&&shipPilot(p);}
    /** Actual manual or guided propulsion request, not the ship's current speed. */
    public static boolean shipPowered(ServerPlayer p){
        Session s=SESSIONS.get(p.getUUID());
        return s!=null&&s.enabled&&(s.automatic||s.thrust&&AdaptiveCruise.moving(s.controls)&&p.tickCount-s.lastInput<=8);
    }
    private static boolean eligible(ServerPlayer p){return space(p)&&p.isAlive()&&!p.isSpectator()&&(!p.isPassenger()&&!CabinTravel.tagged(p)&&SoulCoreFlight.canEnter(p)||navigationShip(p)!=null&&SoulCoreFlight.canEnter(p));}
    private static boolean relocate(ServerPlayer p,Vec3 at){
        if(!LaunchChunks.ready(p,p.serverLevel(),at)||!safeAt(p,at))return false;
        KestrelEntity ship=navigationShip(p);
        if(ship!=null){
            Vec3 delta=at.subtract(ship.seatPosition()),walker=p.position().add(delta);
            Vec3 pos=ship.position().add(delta);
            // Prepare the destination before moving the ridden entity across chunk sections.
            var level=p.serverLevel();
            var block=net.minecraft.core.BlockPos.containing(at);
            level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.POST_TELEPORT,new net.minecraft.world.level.ChunkPos(block),1,p.getId());
            var bounds=ship.getBoundingBox().move(pos.subtract(ship.position()));
            for(double x:new double[]{bounds.minX,bounds.maxX})for(double z:new double[]{bounds.minZ,bounds.maxZ}){
                var corner=net.minecraft.core.BlockPos.containing(x,pos.y,z);
                if(level.getChunkSource().getChunkNow(corner.getX()>>4,corner.getZ()>>4)==null)return false;
            }
            ship.moveTo(pos.x,pos.y,pos.z,ship.getYRot(),0);
            if(shipPilot(p)){ship.positionRider(p);p.connection.teleport(p.getX(),p.getY(),p.getZ(),p.getYRot(),p.getXRot());}
            else p.connection.teleport(walker.x,walker.y,walker.z,p.getYRot(),p.getXRot());
        }else p.connection.teleport(at.x,at.y,at.z,p.getYRot(),p.getXRot());
        return true;
    }
    public record TrafficSample(UUID id,boolean swift,String registration,int paint,Vec3 absolute,Vec3 offset,float yaw,float pitch,float bank,float tilt){}
    public static TrafficSample trafficSample(ServerPlayer p){
        Session s=SESSIONS.get(p.getUUID());KestrelEntity k=navigationShip(p);
        if(!space(p)||s==null||!s.initialized||k==null||!k.modern()||k.isRemoved()||!p.isAlive()||NaturalTravel.busy(p))return null;
        Vec3 o=offset(p),a=k.position().add(o);
        if(!valid(a))return null;
        return new TrafficSample(k.getUUID(),k.swift(),k.registration(),k.paintScheme(),a,o,k.getYRot(),k.hullPitch(),(float)k.cabinBank(),k.trafficTilt());
    }
    private static boolean safeBox(ServerPlayer p,net.minecraft.world.entity.Entity root,net.minecraft.world.phys.AABB box){
        var level=p.serverLevel();
        for(int x=((int)Math.floor(box.minX))>>4;x<=((int)Math.floor(box.maxX))>>4;x++)
            for(int z=((int)Math.floor(box.minZ))>>4;z<=((int)Math.floor(box.maxZ))>>4;z++)
                if(level.getChunkSource().getChunkNow(x,z)==null)return false;
        return level.getWorldBorder().isWithinBounds(box)&&level.noCollision(root,box)&&level.getEntities(root,box,e->!e.isSpectator()&&e!=p&&e.getRootVehicle()!=root&&(e instanceof net.minecraft.world.entity.LivingEntity||e instanceof KestrelEntity)).isEmpty();
    }
    private static boolean safeAt(ServerPlayer p,Vec3 at){
        KestrelEntity ship=navigationShip(p);
        var root=ship==null?p:ship;
        return safeBox(p,root,root.getBoundingBox().move(at.subtract(navigationLocal(p))).inflate(.12));
    }
    private static SharedSpacePolicy.Key regionKey(String body,Vec3 absolute,long day){
        String base=body==null?"":body;
        Vec3 ref=base.isEmpty()?Vec3.ZERO:SolarSystem.bodyCenter(base,day,0);
        Vec3 relative=absolute.subtract(ref);
        return SharedSpacePolicy.key(base,relative.x,relative.y,relative.z);
    }
    private static void attachShared(ServerPlayer p,Session s,SharedSpaceStore.Region region){
        s.shared=region;s.initialized=true;s.previous=navigationLocal(p);s.localVelocity=Vec3.ZERO;s.speed=0;s.sharedWait=0;s.settledTicks=0;
        SharedSpaceStore.remember(p,region);
        setOrbit(p,s,region.key().body().isEmpty()?null:region.key().body(),p.level().getDayTime());
        save(p,region.offset(p.level().getDayTime()));sync(p,s,true);
    }
    /** Join the real local chunks for an astronomical region. Preserve position
     * except for a small safe separation on an overlapping arrival. */
    private static boolean joinShared(ServerPlayer p,Session s,SharedSpaceStore.Region region,Vec3 absolute,boolean separate){
        long day=p.level().getDayTime();Vec3 at=absolute.subtract(region.offset(day));
        if(!LaunchChunks.commitAllowed(p.getServer())||!LaunchChunks.ready(p,p.serverLevel(),at))return false;
        if(!safeAt(p,at)){
            if(!separate)return false;
            Vec3 chosen=null;
            for(Vec3 delta:List.of(new Vec3(24,0,0),new Vec3(-24,0,0),new Vec3(0,0,24),new Vec3(0,0,-24),new Vec3(0,24,0))){
                Vec3 candidate=at.add(delta);
                Vec3 d=candidate.subtract(region.anchor());if(!SharedSpacePolicy.inGuard(d.x,d.y,d.z))continue;
                if(!LaunchChunks.ready(p,p.serverLevel(),candidate))return false;
                if(safeAt(p,candidate)){chosen=candidate;break;}
            }
            if(chosen==null)return false;at=chosen;
        }
        boolean first=s.shared==null;
        if(!relocate(p,at))return false;
        LaunchChunks.committed(p.getServer());attachShared(p,s,region);p.setDeltaMovement(Vec3.ZERO);
        if(first)p.displayClientMessage(Component.literal("Shared space ready. Local flight with cruise off."),true);
        if(at.add(region.offset(day)).distanceTo(absolute)>1)
            p.displayClientMessage(Component.literal("Arrival separated from nearby traffic."),true);
        return true;
    }
    private static boolean tryShared(ServerPlayer p,Session s,Vec3 absolute,boolean separate){
        if(!valid(absolute)||NaturalTravel.busy(p)||!eligible(p))return false;
        var key=regionKey(s.parked,absolute,p.level().getDayTime());
        // Prefer a nearby occupied region if it already covers this coordinate.
        // This avoids splitting a close encounter just because a grid seam lies between ships.
        long day=p.level().getDayTime();SharedSpaceStore.Region nearby=null;double best=128*128;
        for(ServerPlayer peer:p.getServer().getPlayerList().getPlayers()){
            if(peer==p||peer.level()!=p.level())continue;
            Session other=SESSIONS.get(peer.getUUID());
            if(other==null||other.shared==null||other.enabled||!other.shared.key().body().equals(key.body()))continue;
            Vec3 at=absolute.subtract(other.shared.offset(day)),d=at.subtract(other.shared.anchor());
            double distance=absolute.distanceToSqr(navigationLocal(peer).add(other.shared.offset(day)));
            if(distance<best&&SharedSpacePolicy.inGuard(d.x,d.y,d.z)){best=distance;nearby=other.shared;}
        }
        if(nearby!=null)return joinShared(p,s,nearby,absolute,separate);
        var region=SharedSpaceStore.get(p,key,true);
        return region!=null&&joinShared(p,s,region,absolute,separate);
    }
    private static boolean leaveShared(ServerPlayer p,Session s){
        Vec3 absolute=navigationLocal(p).add(s.shared.offset(p.level().getDayTime()));
        Vec3 at=anchor(p,s);
        if(!LaunchChunks.commitAllowed(p.getServer())||!LaunchChunks.ready(p,p.serverLevel(),at))return false;
        if(!safeAt(p,at)){
            Vec3 fresh=SpaceFrameStore.reserve(p);
            if(fresh==null)return false;
            s.anchor=fresh;SpaceFrameStore.adopt(p,fresh);return false;
        }
        if(!relocate(p,at))return false;
        LaunchChunks.committed(p.getServer());s.shared=null;s.sharedWait=0;SharedSpaceStore.remember(p,null);
        save(p,absolute.subtract(navigationLocal(p)));if(s.parked!=null)setOrbit(p,s,s.parked,p.level().getDayTime());s.previous=navigationLocal(p);s.localVelocity=Vec3.ZERO;p.setDeltaMovement(Vec3.ZERO);sync(p,s,true);
        return true;
    }
    private static void tickShared(ServerPlayer p,Session s){
        long day=p.level().getDayTime();Vec3 local=navigationLocal(p);
        save(p,s.shared.offset(day));
        if(s.enabled){
            s.settledTicks=0;s.localVelocity=Vec3.ZERO;
            // Long-range cruise remains a private transit representation for now.
            // Leave the shared chunks BEFORE modifying the astronomical offset.
            if(!leaveShared(p,s)){
                if(++s.sharedWait>LaunchChunks.TIMEOUT){s.enabled=false;s.automatic=false;s.thrust=false;s.controls=0;s.velocity=Vec3.ZERO;s.sharedWait=0;p.displayClientMessage(Component.literal("Cruise departure unavailable; remaining in shared space."),true);}
                s.speed=0;sync(p,s);
            }
            return;
        }
        s.sharedWait=0;
        if(CabinTravel.tagged(p)){
            // Do not hand off a shared chunk region under a walking cabin.
            // It follows the region's existing reference translation until re-seating.
            s.localVelocity=Vec3.ZERO;s.velocity=Vec3.ZERO;s.speed=0;s.previous=local;
            KestrelEntity held=navigationShip(p);
            if(held!=null){held.setDeltaMovement(Vec3.ZERO);held.localSpaceVisual(0,0,0,0);held.cosmicSpeed(0);}
            sync(p,s);return;
        }
        Vec3 absolute=local.add(offset(p));updateOrbit(p,s,absolute,day);
        var target=regionKey(s.parked,absolute,day);
        Vec3 relativeLocal=local.subtract(s.shared.anchor());
        boolean outside=!SharedSpacePolicy.inGuard(relativeLocal.x,relativeLocal.y,relativeLocal.z);
        if(!target.equals(s.shared.key())&&(outside||!target.body().equals(s.shared.key().body()))){
            s.settledTicks=0;if(tryShared(p,s,absolute,false))return;
            s.speed=0;s.localVelocity=Vec3.ZERO;var vessel=navigationShip(p);if(vessel!=null)vessel.localSpaceVisual(0,0,0,0);sync(p,s);return;
        }
        if(s.parked!=null)setOrbit(p,s,s.parked,day);
        KestrelEntity ship=navigationShip(p);
        if(shipPilot(p)&&eligible(p)&&ship!=null&&ship.modern()&&!NaturalTravel.busy(p)){
            int mask=ship.localSpaceInput(p);
            int forward=AdaptiveCruise.axis(mask,AdaptiveCruise.FORWARD,AdaptiveCruise.BACK);
            int strafe=AdaptiveCruise.axis(mask,AdaptiveCruise.RIGHT,AdaptiveCruise.LEFT);
            int vertical=AdaptiveCruise.axis(mask,AdaptiveCruise.UP,AdaptiveCruise.DOWN);
            double yaw=Math.toRadians(p.getYRot());
            Vec3 direction=p.getLookAngle().scale(forward).add(new Vec3(Math.cos(yaw),0,Math.sin(yaw)).scale(strafe)).add(0,vertical,0);
            Vec3 wanted=direction.lengthSqr()<1e-8?Vec3.ZERO:direction.normalize().scale(SharedSpacePolicy.speed(ship.swift(),ship.speedLevel()));
            Vec3 diff=wanted.subtract(s.localVelocity);double accel=SharedSpacePolicy.acceleration(ship.swift());
            if(diff.length()>accel)diff=diff.normalize().scale(accel);
            Vec3 step=s.localVelocity.add(diff);
            // Keep the previous upright hull approximation until the 3D attitude update.
            ship.levelHull();
            if(Math.abs(ship.hullPitch())>.01){s.settledTicks=0;s.localVelocity=Vec3.ZERO;ship.localSpaceVisual(0,0,0,0);s.speed=0;sync(p,s);return;}
            if(direction.horizontalDistanceSqr()>.001&&safeBox(p,ship,ship.getBoundingBox().inflate(3))){
                Vec3 old=ship.position();float oldYaw=ship.getYRot();
                ship.guideHeading(p.getLookAngle());
                if(!safeBox(p,ship,ship.getBoundingBox().inflate(.12))){ship.moveTo(old.x,old.y,old.z,oldYaw,0);ship.positionRider(p);}
            }
            var sweep=ship.getBoundingBox().expandTowards(step).inflate(.12);
            if(step.lengthSqr()>1e-8&&allowedFraction(absolute,step,day)>=1&&safeBox(p,ship,sweep)){
                Vec3 before=ship.position();ship.move(net.minecraft.world.entity.MoverType.SELF,step);ship.positionRider(p);
                s.localVelocity=ship.position().subtract(before);
            }else s.localVelocity=Vec3.ZERO;
            ship.localSpaceVisual(forward,vertical,strafe,s.localVelocity.length());
        }else s.localVelocity=Vec3.ZERO;
        Vec3 now=navigationLocal(p);s.speed=s.previous==null?0:Math.min(100000,now.distanceTo(s.previous)*20);s.previous=now;
        if(shipPilot(p)&&ship!=null&&!NaturalTravel.busy(p)&&ship.localSpaceInput(p)==0&&CabinPolicy.stationary(s.speed,s.localVelocity.length(),ship.getDeltaMovement().length(),CabinPolicy.SETTLE_TICKS)&&CabinPolicy.canWalk(false,true,false,false,ship.hullPitch(),ship.cabinBank()))s.settledTicks=Math.min(CabinPolicy.SETTLE_TICKS,s.settledTicks+1);else s.settledTicks=0;
        sync(p,s);
    }
    /** Explicit operator-only test/rendezvous command; not an ordinary travel exploit. */
    public static int rendezvous(ServerPlayer p,ServerPlayer peer){
        if(p==peer||!eligible(p)||!eligible(peer)||NaturalTravel.busy(p)||NaturalTravel.busy(peer)||CabinTravel.tagged(p)||CabinTravel.tagged(peer))return 0;
        Session s=session(p),other=session(peer);
        if(!s.initialized||!other.initialized||s.enabled||other.enabled||other.shared==null||s.pendingFrame!=null||other.pendingFrame!=null)return 0;
        Vec3 absolute=navigationLocal(peer).add(other.shared.offset(p.level().getDayTime()));
        if(!joinShared(p,s,other.shared,absolute,true)){p.displayClientMessage(Component.literal("No clear loaded rendezvous position; wait and retry."),true);return 0;}
        p.displayClientMessage(Component.literal("Rendezvous complete."),true);return 1;
    }
    private static Session session(ServerPlayer p){
        Session current=SESSIONS.computeIfAbsent(p.getUUID(),id->new Session());
        KestrelEntity ship=navigationShip(p);
        if(ship==null||!ship.nomad())return current;
        Session route=SHIP_SESSIONS.computeIfAbsent(ship.getUUID(),id->current);
        SESSIONS.put(p.getUUID(),route);return route;
    }
    private static void removeSession(UUID id){
        Session route=SESSIONS.remove(id);
        if(route!=null)SHIP_SESSIONS.values().removeIf(s->s==route);
    }

    // Private local sectors are never reused for unrelated astronomical positions.
    private static Vec3 anchor(ServerPlayer p,Session s){
        if(s.anchor!=null)return s.anchor;
        s.anchor=SpaceFrameStore.current(p);
        if(s.anchor==null)throw new IllegalStateException("SpaceSoul private frames exhausted");
        return s.anchor;
    }
    public static Vec3 entryAnchor(ServerPlayer p){return anchor(p,session(p));}
    /** Reserve before moving a player; exhaustion is a normal cancelled launch. */
    public static Vec3 reserveEntryAnchor(ServerPlayer p){
        Session s=session(p);if(s.anchor==null)s.anchor=SpaceFrameStore.current(p);return s.anchor;
    }
    private static boolean nearbyContacts(ServerPlayer p){
        var root=p.getRootVehicle();var ship=navigationShip(p);
        return !p.level().getEntities(p,p.getBoundingBox().inflate(SpaceFramePolicy.CONTACT_RANGE),
                e->!e.isRemoved()&&!e.isSpectator()&&e.getRootVehicle()!=root&&e!=ship&&e.getRootVehicle()!=ship).isEmpty();
    }
    public static Vec3 offset(ServerPlayer p){
        if(CompressedSol.physical(p.level()))return Vec3.ZERO;
        Session active=SESSIONS.get(p.getUUID());if(space(p)&&active!=null&&active.shared!=null)return active.shared.offset(p.level().getDayTime());
        CompoundTag t=p.getPersistentData().getCompound(OFFSET);
        Vec3 v=new Vec3(t.getDouble("x"),t.getDouble("y"),t.getDouble("z"));
        return t.getInt("version")==COORDINATE_VERSION&&valid(v)?v:Vec3.ZERO;
    }
    private static boolean valid(Vec3 v){
        return Double.isFinite(v.x)&&Double.isFinite(v.y)&&Double.isFinite(v.z)
                &&Math.max(Math.abs(v.x),Math.max(Math.abs(v.y),Math.abs(v.z)))<=LIMIT;
    }
    private static void save(ServerPlayer p,Vec3 v){
        CompoundTag t=new CompoundTag();t.putDouble("x",v.x);t.putDouble("y",v.y);t.putDouble("z",v.z);t.putInt("version",COORDINATE_VERSION);
        p.getPersistentData().put(OFFSET,t);
    }
    public static Vec3 position(ServerPlayer p){return p.position().add(offset(p));}
    public static void clear(ServerPlayer p){
        CompressedSolFlight.forget(p);
        SpaceFrameStore.clear(p);SharedSpaceStore.remember(p,null);
        p.getPersistentData().remove(OFFSET);p.getPersistentData().remove(ORBIT_BODY);p.getPersistentData().remove(ORBIT_DAY);p.getPersistentData().remove(SITE);p.getPersistentData().remove(BELT_CELL);p.getPersistentData().remove(BELT_EXIT);p.getPersistentData().remove("spacesoul_region_address");removeSession(p.getUUID());
        AstroNetwork.sync(p,Vec3.ZERO,false,DEFAULT_GEAR,0,0,false,false,p.level().getDayTime(),true);
    }
    public static void place(ServerPlayer p,Vec3 position){
        Vec3 next=position.subtract(p.position());if(!valid(next))return;
        save(p,next);p.getPersistentData().putString("spacesoul_region_address",RegionAddress.sol("free_space").key());Session s=session(p);s.shared=null;SharedSpaceStore.remember(p,null);s.previous=p.position();s.initialized=shipPilot(p)||p.position().distanceToSqr(anchor(p,s))<.01;sync(p,s,true);
    }
    public static void holdNear(ServerPlayer p,String body){
        if(!space(p)||!BODIES.contains(body))return;
        Session s=session(p);setOrbit(p,s,body,p.level().getDayTime());
    }
    private static void setOrbit(ServerPlayer p,Session s,String body,long day){
        s.parked=body;s.parkedDay=day;
        if(body==null){p.getPersistentData().remove(ORBIT_BODY);p.getPersistentData().remove(ORBIT_DAY);}
        else{p.getPersistentData().putString(ORBIT_BODY,body);p.getPersistentData().putLong(ORBIT_DAY,day);}
    }
    private static Vec3 carry(String body,Vec3 absolute,long fromDay,long toDay){
        if(fromDay==toDay)return absolute;
        // Translate with the body, do not rotate the independent ships around it.
        return absolute.add(SolarSystem.bodyCenter(body,toDay,0).subtract(SolarSystem.bodyCenter(body,fromDay,0)));
    }
    private static String nearbyOrbit(Vec3 absolute,long day){
        String best=null;double closest=Double.POSITIVE_INFINITY;
        for(String body:BODIES){
            if(!NaturalTravel.landable(body))continue; // Sun remains independent, traversable plasma.
            double gap=surfaceDistance(body,absolute,day,0);
            if(gap<closest&&OrbitAssist.canCapture(gap,SolarSystem.half(body))){best=body;closest=gap;}
        }
        return best;
    }
    private static void updateOrbit(ServerPlayer p,Session s,Vec3 absolute,long day){
        if(s.automatic||!p.isAlive()||p.isSpectator()||p.isPassenger()&&!shipPilot(p))return;
        if(s.parked!=null){
            if(s.parked.equals("sun"))return; // explicit safe guided parking only
            if(!OrbitAssist.shouldRelease(surfaceDistance(s.parked,absolute,day,0),SolarSystem.half(s.parked)))return;
            setOrbit(p,s,null,day);
        }
        String nearby=nearbyOrbit(absolute,day);
        if(nearby!=null)setOrbit(p,s,nearby,day);
    }
    private static SolarSystem.Frame bodyFrame(String body,long day){return SolarSystem.frame(body,day,0);}
    public static void target(ServerPlayer p,String body){
        if(CompressedSol.physical(p.level())){CompressedSolFlight.target(p,body);return;}
        int i=BODIES.indexOf(body);
        if(space(p)&&i>=0&&!CabinTravel.tagged(p)){Session s=session(p);s.target=i;if(s.automatic){s.enabled=false;s.thrust=false;s.controls=0;s.automatic=false;s.velocity=Vec3.ZERO;}sync(p,s);}
    }
    private static void sync(ServerPlayer p,Session s){sync(p,s,false);}
    private static void sync(ServerPlayer p,Session s,boolean snap){
        KestrelEntity ship=navigationShip(p);if(ship!=null)ship.cosmicSpeed(s.speed);
        AstroNetwork.sync(p,offset(p),s.enabled,s.gear,s.target,s.speed,eligible(p),s.automatic,p.level().getDayTime(),snap,s.parked==null?"":s.parked);
    }
    private static void startGuide(ServerPlayer p,Session s){
        detachSite(p,s);if(s.site!=null)return;
        s.enterOnArrival=false;s.enabled=true;s.automatic=true;s.thrust=false;s.controls=0;setOrbit(p,s,null,p.level().getDayTime());s.speed=0;s.velocity=Vec3.ZERO;
        SoulCoreFlight.arriveInSpace(p);
        s.guideStart=position(p);s.guideTicks=0;
        String body=BODIES.get(s.target);
        s.guideDirection=s.guideStart.subtract(SolarSystem.bodyCenter(body,p.level().getDayTime(),0)).normalize();
        if(s.guideDirection.lengthSqr()<.001)s.guideDirection=new Vec3(0,0,1);
        long day=p.level().getDayTime();
        s.guideBelt=body.equals("minor_belt")?AsteroidBelt.cell(s.guideStart,day,0):-1;
        Vec3 destination=guideDestination(s,day);
        s.guideWaypoint=null;
        if(allowedFraction(s.guideStart,destination.subtract(s.guideStart),day)<1){
            s.guideWaypoint=detour(s.guideStart,destination,day);
            if(s.guideWaypoint==null){
                s.enabled=false;s.automatic=false;
                p.displayClientMessage(Component.literal("No safe direct or single-waypoint route. Maneuver away from the obstruction first."),true);return;
            }
        }
        s.guideDuration=duration(s.guideStart.distanceTo(s.guideWaypoint==null?destination:s.guideWaypoint));
    }
    /** Join the shared physical asteroid chunk frame, preserving the orbital coordinate system. */
    private static void dockSite(ServerPlayer p,Session s,MinorBodies body){dockSite(p,s,body,body==MinorBodies.BELT?AsteroidBelt.cell(position(p),p.level().getDayTime(),0):-1);}
    private static void dockSite(ServerPlayer p,Session s,MinorBodies body,int cell){
        s.beltCell=body==MinorBodies.BELT?cell:-1;
        if(body==MinorBodies.BELT)AsteroidSites.prepareBelt(p.serverLevel(),cell);else AsteroidSites.prepare(p.serverLevel(),body);
        Vec3 center=siteAnchor(s,body);
        s.site=body;setOrbit(p,s,null,p.level().getDayTime());s.anchor=null;s.initialized=true;
        p.getPersistentData().putString(SITE,body.id());
        p.getPersistentData().putString("spacesoul_region_address",(body==MinorBodies.BELT?RegionAddress.belt(cell):RegionAddress.sol(body.id())).key());
        if(s.beltCell>=0)p.getPersistentData().putInt(BELT_CELL,s.beltCell);else p.getPersistentData().remove(BELT_CELL);
        p.getPersistentData().remove(BELT_EXIT);s.suppressBelt=false;
        s.enabled=false;s.automatic=false;s.thrust=false;s.controls=0;s.velocity=Vec3.ZERO;s.enterOnArrival=false;
        s.target=BODIES.indexOf(body.id());
        Vec3 spawn=center.add(0,body==MinorBodies.BELT?0:body.half+8,0);
        // A previously built structure may occupy the old arrival point.
        for(int dy=0;dy<48;dy++){
            var pos=net.minecraft.core.BlockPos.containing(spawn.add(0,dy,0));
            if(p.level().getBlockState(pos).isAir()&&p.level().getBlockState(pos.above()).isAir()){spawn=spawn.add(0,dy,0);break;}
        }
        SoulCoreFlight.arriveInSpace(p);
        save(p,siteCenter(s,body,p.level().getDayTime()).subtract(center));
        p.connection.teleport(spawn.x,spawn.y,spawn.z,p.getYRot(),p.getXRot());
        p.setDeltaMovement(Vec3.ZERO);s.previous=spawn;s.speed=0;
        sync(p,s,true);
    }
    private static void detachSite(ServerPlayer p,Session s){
        if(s.site==null)return;
        Vec3 absolute=position(p),anchor=anchor(p,s);
        if(!relocate(p,anchor))return;
        if(s.site==MinorBodies.BELT){s.suppressBelt=true;p.getPersistentData().putBoolean(BELT_EXIT,true);}
        s.site=null;setOrbit(p,s,null,p.level().getDayTime());s.beltCell=-1;p.getPersistentData().putString("spacesoul_region_address",RegionAddress.sol("free_space").key());p.getPersistentData().remove(SITE);p.getPersistentData().remove(BELT_CELL);
        save(p,absolute.subtract(p.position()));
        p.setDeltaMovement(Vec3.ZERO);s.previous=p.position();
        sync(p,s,true);
    }
    private static Vec3 siteAnchor(Session s,MinorBodies body){return body==MinorBodies.BELT?AsteroidSites.beltAnchor(s.beltCell):AsteroidSites.anchor(body);}
    private static Vec3 siteCenter(Session s,MinorBodies body,long day){return body==MinorBodies.BELT?AsteroidBelt.center(s.beltCell,day,0):body.center(day,0);}
    private static Vec3 guideDestination(Session s,long day){return s.guideBelt>=0?AsteroidBelt.center(s.guideBelt,day,0):approach(BODIES.get(s.target),s.guideDirection,day);}
    private static int duration(double distance){
        double seconds=Math.max(Math.max(4,Math.min(20,4+distance/2.5e10)),1.875*distance/SPEEDS[SPEEDS.length-1]+.5);
        return (int)Math.ceil(20*seconds);
    }
    /** Bounded single-waypoint search. Every actual step still uses swept collision checks. */
    private static Vec3 detour(Vec3 start,Vec3 end,long day){
        Vec3 route=end.subtract(start);
        if(route.lengthSqr()<1)return null;
        Vec3 forward=route.normalize();
        Vec3 reference=Math.abs(forward.y)>.9?new Vec3(1,0,0):new Vec3(0,1,0);
        Vec3 right=forward.cross(reference).normalize(),up=right.cross(forward).normalize();
        double hit=allowedFraction(start,route,day);
        Vec3 obstruction=start.add(route.scale(hit));
        Vec3 best=null;double length=Double.POSITIVE_INFINITY;
        for(double distance=500000;distance<=4e9;distance*=4){
            for(int i=0;i<8;i++){
                double angle=i*Math.PI/4;
                Vec3 candidate=obstruction.add(right.scale(Math.cos(angle)*distance)).add(up.scale(Math.sin(angle)*distance));
                double total=start.distanceTo(candidate)+candidate.distanceTo(end);
                if(total>=length||!valid(candidate))continue;
                if(allowedFraction(start,candidate.subtract(start),day)<1||allowedFraction(candidate,end.subtract(candidate),day)<1)continue;
                best=candidate;length=total;
            }
            if(best!=null)break;
        }
        return best;
    }
    public static void input(ServerPlayer p,TravelIntent intent){
        if(CompressedSol.physical(p.level())){CompressedSolFlight.input(p,intent);return;}
        if(!space(p)||!p.isAlive()||NaturalTravel.busy(p))return;
        Session s=session(p);var kind=intent.kind();
        if(CabinTravel.tagged(p)){
            if(CabinPolicy.allowControl(s.enabled,s.automatic,kind==TravelIntent.Kind.TOGGLE)){stopCabinRoute(p);sync(p,s,true);p.displayClientMessage(Component.literal("Guide cancelled. Cabin remains in HOLD."),true);}
            else if(kind!=TravelIntent.Kind.MOVE)p.displayClientMessage(Component.literal("Return to the pilot seat to change the route or land."),true);
            return;
        }
        if(kind==TravelIntent.Kind.MOVE){
            int mask=intent.value();
            if(!AdaptiveCruise.valid(mask))return;
            if(!eligible(p)||!s.enabled||s.automatic){s.thrust=false;s.controls=0;return;}
            s.controls=mask;s.thrust=AdaptiveCruise.moving(mask);s.lastInput=p.tickCount;
            if(!s.thrust)s.velocity=Vec3.ZERO;
            return;
        }
        if(kind==TravelIntent.Kind.THRUST_OFF||kind==TravelIntent.Kind.THRUST_ON)return;
        if(p.tickCount-s.lastControl<3&&kind!=TravelIntent.Kind.TOGGLE)return;
        int target=BODIES.indexOf(intent.destination());
        if(kind==TravelIntent.Kind.TARGET){
            if(target<0)return;
            s.pendingFrame=null;s.frameWait=0;s.lastControl=p.tickCount;target(p,intent.destination());return;
        }
        if(!eligible(p))return;
        switch(kind){
            case TOGGLE -> {
                if(!s.enabled){detachSite(p,s);if(s.site!=null)return;}
                if(s.pendingFrame!=null){s.pendingFrame=null;s.frameWait=0;}
                s.enabled=!s.enabled;s.thrust=false;s.controls=0;s.automatic=false;s.enterOnArrival=false;
                if(s.enabled&&"sun".equals(s.parked))setOrbit(p,s,null,p.level().getDayTime());
                s.speed=0;s.velocity=Vec3.ZERO;
                if(s.enabled)SoulCoreFlight.arriveInSpace(p);
                p.displayClientMessage(Component.literal(s.enabled?(shipPilot(p)?"Manual cruise. W/S thrust, mouse steering toggle in flight console.":"Cruise enabled. WASD, jump/sneak, sprint boost."):"Cruise disabled."),true);
            }
            case SET_GEAR -> {return;} // Manual gears retired; adaptive cruise owns speed.
            case GUIDE,GUIDE_ENTER,ENTER -> {
                if(target<0)return;
                String id=intent.destination();
                if(kind!=TravelIntent.Kind.GUIDE&&!NaturalTravel.landable(id))return;
                s.pendingFrame=null;s.frameWait=0;s.target=target;
                if(kind!=TravelIntent.Kind.GUIDE&&surfaceDistance(id,position(p),p.level().getDayTime(),0)<=NaturalTravel.entryRange(id)
                        &&NaturalTravel.requestLanding(p,id)){
                    s.enabled=false;s.automatic=false;s.thrust=false;s.controls=0;s.velocity=Vec3.ZERO;holdNear(p,id);
                }else if(kind!=TravelIntent.Kind.ENTER){
                    startGuide(p,s);s.enterOnArrival=kind==TravelIntent.Kind.GUIDE_ENTER&&s.automatic;
                    if(s.automatic)p.displayClientMessage(Component.literal("Guided flight to "+id+(s.guideWaypoint==null?" started.":" via a safety waypoint.")),true);
                }else return;
            }
            default -> {return;}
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
        if(!s.initialized){
            var storedRegion=SharedSpaceStore.restore(p);
            if(storedRegion!=null){
                Vec3 delta=navigationLocal(p).subtract(storedRegion.anchor());
                if(SharedSpacePolicy.inGuard(delta.x,delta.y,delta.z)){attachShared(p,s,storedRegion);return;}
                SharedSpaceStore.remember(p,null);
            }
            MinorBodies saved=MinorBodies.named(p.getPersistentData().getString(SITE));
            s.suppressBelt=p.getPersistentData().getBoolean(BELT_EXIT);
            if(saved==MinorBodies.BELT){s.beltCell=p.getPersistentData().contains(BELT_CELL)?p.getPersistentData().getInt(BELT_CELL):BeltLayout.LEGACY;if(s.beltCell<0||s.beltCell>=BeltLayout.COUNT)s.beltCell=BeltLayout.LEGACY;}
            if(saved!=null&&saved.mineable()&&p.position().distanceTo(siteAnchor(s,saved))<512){
                s.site=saved;s.initialized=true;s.target=0;
                detachSite(p,s);p.displayClientMessage(Component.literal("Legacy asteroid site retired. Your old blocks remain saved."),false);return;
            }else{p.getPersistentData().remove(SITE);p.getPersistentData().remove(BELT_CELL);}
        }
        if(s.site!=null){
            Vec3 center=siteAnchor(s,s.site);
            save(p,siteCenter(s,s.site,p.level().getDayTime()).subtract(center));
            // All legacy asteroid destinations are retired; retry when the private frame is ready.
            detachSite(p,s);if(s.site==null)return;
            s.speed=s.previous==null?0:p.position().distanceTo(s.previous)*20;s.previous=p.position();
            sync(p,s);return;
        }
        if(s.shared!=null){tickShared(p,s);return;}
        Vec3 anchor=anchor(p,s);
        if(!s.initialized){
            if(navigationLocal(p).distanceToSqr(anchor)>.01&&!LaunchChunks.ready(p,p.serverLevel(),anchor))return;
            p.getPersistentData().putString("spacesoul_region_address",RegionAddress.sol("free_space").key());
            CompoundTag stored=p.getPersistentData().getCompound(OFFSET);
            if(p.getPersistentData().contains(OFFSET)&&stored.getInt("version")!=COORDINATE_VERSION){
                save(p,ANCHOR.subtract(p.position()));
                p.displayClientMessage(Component.literal("Solar System scale updated; returned to the Earth observation point."),false);
            }
            Vec3 absolute=navigationLocal(p).add(offset(p));
            String savedOrbit=p.getPersistentData().getString(ORBIT_BODY);
            long day=p.level().getDayTime();
            if(BODIES.contains(savedOrbit)&&p.getPersistentData().contains(ORBIT_DAY)&&stored.getInt("version")==COORDINATE_VERSION){
                long previousDay=p.getPersistentData().getLong(ORBIT_DAY);
                Vec3 carried=carry(savedOrbit,absolute,previousDay,day);
                boolean inRange=savedOrbit.equals("sun")||!OrbitAssist.shouldRelease(surfaceDistance(savedOrbit,carried,day,0),SolarSystem.half(savedOrbit));
                if(valid(carried)&&inRange&&!p.isSpectator()){absolute=carried;setOrbit(p,s,savedOrbit,day);}
                else setOrbit(p,s,null,day);
            }else setOrbit(p,s,null,day);
            if(navigationLocal(p).distanceToSqr(anchor)>.01&&!relocate(p,anchor))return;
            s.initialized=true;save(p,absolute.subtract(navigationLocal(p)));
            p.setDeltaMovement(Vec3.ZERO);s.previous=navigationLocal(p);
            sync(p,s,true);
            return;
        }
        if(s.pendingFrame!=null){
            if(!eligible(p)||++s.frameWait>LaunchChunks.TIMEOUT){
                s.pendingFrame=null;s.frameWait=0;s.enabled=false;s.automatic=false;s.thrust=false;s.controls=0;s.velocity=Vec3.ZERO;s.speed=0;
                p.displayClientMessage(Component.literal("Space sector preparation cancelled; holding position."),true);sync(p,s);return;
            }
            if(!LaunchChunks.commitAllowed(p.getServer())||!LaunchChunks.ready(p,p.serverLevel(),s.pendingFrame)){
                s.speed=0;sync(p,s);return;
            }
            Vec3 absolute=navigationLocal(p).add(offset(p)),fresh=s.pendingFrame;
            if(!relocate(p,fresh)){s.speed=0;sync(p,s);return;}
            LaunchChunks.committed(p.getServer());SpaceFrameStore.adopt(p,fresh);
            s.pendingFrame=null;s.frameWait=0;s.anchor=fresh;s.previous=navigationLocal(p);
            save(p,absolute.subtract(navigationLocal(p)));p.setDeltaMovement(Vec3.ZERO);
            s.speed=0;sync(p,s,true);return;
        }
        Vec3 local=navigationLocal(p);
        double localSpeed=s.previous==null?0:Math.min(100000,local.distanceTo(s.previous)*20);
        s.previous=local;
        if(!eligible(p)){s.enabled=false;s.thrust=false;s.controls=0;s.automatic=false;s.velocity=Vec3.ZERO;}
        if(!p.isAlive()||p.isSpectator()||p.isPassenger()&&!shipPilot(p))setOrbit(p,s,null,p.level().getDayTime());
        if(p.tickCount-s.lastInput>8){s.thrust=false;s.controls=0;s.velocity=Vec3.ZERO;}
        Vec3 next=offset(p);boolean changed=false,rebased=false;
        double travelSpeed=0;
        long orbitDay=p.level().getDayTime();
        if(s.parked!=null&&!s.automatic){
            Vec3 candidate=carry(s.parked,local.add(next),s.parkedDay,orbitDay).subtract(local);
            if(valid(candidate)){next=candidate;changed=true;setOrbit(p,s,s.parked,orbitDay);}
            else setOrbit(p,s,null,orbitDay);
        }
        updateOrbit(p,s,local.add(next),orbitDay);
        if(p.getVehicle() instanceof com.cyberspectraa.spacesoul.ship.KestrelEntity ship&&ship.modern()){
            if(com.cyberspectraa.spacesoul.ship.NomadHelm.mouseActive(s.enabled,s.automatic,ship.mouseSteering(),p.tickCount-s.lastInput<=8))ship.steerMouse(p);
            else ship.levelHull();
        }
        if(s.enabled){
            Vec3 start=local.add(next);
            Vec3 step;boolean arriving=false,waypointReached=false;
            if(s.automatic){
                double t=Math.min(1,++s.guideTicks/(double)s.guideDuration);
                double ease=t*t*t*(10+t*(-15+6*t));
                Vec3 destination=s.guideWaypoint!=null?s.guideWaypoint:guideDestination(s,p.level().getDayTime());
                step=s.guideStart.lerp(destination,ease).subtract(start);
                waypointReached=t>=1&&s.guideWaypoint!=null;
                arriving=t>=1&&s.guideWaypoint==null;
            }else{
                step=manualStep(p,s,start,p.level().getDayTime());
            }
            double fraction=step.lengthSqr()<.01?1:allowedFraction(start,step,p.level().getDayTime());
            Vec3 advance=step.scale(fraction);
            if(s.automatic&&advance.lengthSqr()>1&&p.getVehicle() instanceof com.cyberspectraa.spacesoul.ship.KestrelEntity ship){
                ship.guideHeading(advance);
                // guideHeading preserves the pilot's world position; only the hull rotates.
            }
            long day=p.level().getDayTime();
            Vec3 candidate=next.add(advance);
            if(valid(candidate)){next=candidate;changed=changed||advance.lengthSqr()>0;travelSpeed=advance.length()*20;s.frameTravel=SpaceFramePolicy.accumulate(s.frameTravel,advance.length());}
            else fraction=0;
            if(fraction<1){
                boolean manual=!s.automatic&&s.thrust;
                s.enabled=false;s.thrust=false;s.controls=0;s.automatic=false;s.velocity=Vec3.ZERO;
                if(changed)save(p,next);
                Vec3 here=local.add(next);
                String body=manual?entryBody(here,step,p.level().getDayTime()):null;
                if(body!=null){
                    s.target=BODIES.indexOf(body);holdNear(p,body);
                    if(!NaturalTravel.requestLanding(p,body))
                        p.displayClientMessage(Component.literal("Holding near "+body+". Open the atlas to enter."),true);
                }else p.displayClientMessage(Component.literal("Travel stopped at a celestial safety boundary; steer around the obstruction."),true);
            }else if(waypointReached){
                s.guideStart=local.add(next);s.guideWaypoint=null;s.guideTicks=0;
                s.guideDuration=duration(s.guideStart.distanceTo(guideDestination(s,p.level().getDayTime())));
            }else if(arriving){
                s.enabled=false;s.thrust=false;s.controls=0;s.automatic=false;s.velocity=Vec3.ZERO;setOrbit(p,s,BODIES.get(s.target),p.level().getDayTime());
                if(changed)save(p,next);
                boolean entering=s.enterOnArrival&&!CabinTravel.tagged(p)&&NaturalTravel.requestLanding(p,s.parked);
                s.enterOnArrival=false;
                if(!entering&&CabinTravel.tagged(p))p.displayClientMessage(Component.literal("Arrived in HOLD. Return to the pilot seat to land."),true);
                else if(!entering)p.displayClientMessage(Component.literal(s.parked.equals("sun")?"Holding near the Sun. Enable cosmic flight and fly into the plasma.":"Holding near "+s.parked+". Open the atlas to enter or resume travel."),true);
            }
        }
        updateOrbit(p,s,local.add(next),p.level().getDayTime());
        // Accepted powered travel is different from being carried in a planet's orbital
        // frame. Once nearby independent entities have been left behind, change the
        // private Minecraft sector instead of dragging them along with our offset.
        if(!NaturalTravel.busy(p)&&SpaceFramePolicy.probe(s.frameTravel,travelSpeed,p.tickCount-s.lastFrameProbe)){
            s.lastFrameProbe=p.tickCount;s.frameTravel=0;
            if(nearbyContacts(p)){
                Vec3 fresh=SpaceFrameStore.reserve(p);
                if(fresh!=null){
                    s.pendingFrame=fresh;s.frameWait=0;
                    LaunchChunks.ready(p,p.serverLevel(),fresh);
                    p.displayClientMessage(Component.literal("Preparing next space sector..."),true);
                }else{
                    s.enabled=false;s.automatic=false;s.thrust=false;s.controls=0;s.velocity=Vec3.ZERO;
                    p.displayClientMessage(Component.literal("Private space frames exhausted; travel stopped. Return to a planet."),true);
                }
            }
        }
        // Rebase local motion without changing astronomical position.
        if(s.pendingFrame==null&&!rebased&&Math.max(Math.abs(local.x-anchor.x),Math.max(Math.abs(local.y-anchor.y),Math.abs(local.z-anchor.z)))>8192){
            Vec3 shifted=next.add(local.subtract(anchor));
            if(valid(shifted)&&relocate(p,anchor)){
                next=new Vec3(SpaceFramePolicy.rebase(next.x,local.x,navigationLocal(p).x),SpaceFramePolicy.rebase(next.y,local.y,navigationLocal(p).y),SpaceFramePolicy.rebase(next.z,local.z,navigationLocal(p).z));
                changed=true;rebased=true;p.setDeltaMovement(Vec3.ZERO);s.previous=navigationLocal(p);
            }
        }
        if(changed)save(p,next);
        s.speed=travelSpeed>0?travelSpeed:localSpeed;
        if(!s.enabled&&s.pendingFrame==null&&!NaturalTravel.busy(p)&&eligible(p)&&s.speed<5&&p.tickCount>=s.sharedRetry){
            s.sharedRetry=p.tickCount+5;
            if(tryShared(p,s,navigationLocal(p).add(next),true))return;
        }
        // Stream every tick, including idle and parked, for a consistent render clock.
        sync(p,s,rebased);
    }
    private static Vec3 manualStep(ServerPlayer p,Session s,Vec3 start,long day){
        if(!s.thrust||!AdaptiveCruise.moving(s.controls)){s.velocity=Vec3.ZERO;return Vec3.ZERO;}
        int mask=s.controls;
        var vessel=p.getVehicle() instanceof com.cyberspectraa.spacesoul.ship.KestrelEntity k?k:null;
        boolean mouse=vessel!=null&&vessel.mouseSteering();
        Vec3 look=mouse?Vec3.directionFromRotation(vessel.hullPitch(),vessel.getYRot()):p.getLookAngle().normalize();
        double yaw=Math.toRadians(mouse?vessel.getYRot():p.getYRot());
        Vec3 direction=look.scale(AdaptiveCruise.axis(mask,AdaptiveCruise.FORWARD,AdaptiveCruise.BACK))
            .add(new Vec3(Math.cos(yaw),0,Math.sin(yaw)).scale(AdaptiveCruise.axis(mask,AdaptiveCruise.LEFT,AdaptiveCruise.RIGHT)))
            .add(0,AdaptiveCruise.axis(mask,AdaptiveCruise.UP,AdaptiveCruise.DOWN),0).normalize();
        if(direction.lengthSqr()<1e-10){s.velocity=Vec3.ZERO;return Vec3.ZERO;}
        double maximum=shipPilot(p)?vessel.cruiseLimit(vessel.speedLevel()):AdaptiveCruise.maximum(mask);
        if(!mouse&&(mask&AdaptiveCruise.ASSIST)!=0&&AdaptiveCruise.forwardOnly(mask)){
            String target=BODIES.get(s.target);
            Vec3 toward=SolarSystem.bodyCenter(target,day,0).subtract(start);
            double weight=AdaptiveCruise.assistWeight(look.dot(toward.normalize()));
            if(weight>0){
                double gap=surfaceDistance(target,start,day,0);
                double speed=approachSpeed(start,direction,day,maximum);
                double ticks=AdaptiveCruise.leadTicks(gap,speed);
                Vec3 predicted=target.equals(s.parked)?toward:SolarSystem.bodyCenter(target,day+(long)ticks,(float)(ticks-(long)ticks)).subtract(start);
                if(predicted.lengthSqr()>1)direction=direction.lerp(predicted.normalize(),weight).normalize();
            }
        }
        double cap=approachSpeed(start,direction,day,maximum);
        if(s.parked!=null&&!s.parked.equals("sun"))
            cap=Math.min(cap,AdaptiveCruise.orbitLimit(surfaceDistance(s.parked,start,day,0)));
        double previous=s.velocity.length()*20;
        Vec3 heading=direction;
        if(previous>0){
            double alignment=s.velocity.normalize().dot(direction);
            if(alignment<.35)previous=0;
            else heading=s.velocity.normalize().lerp(direction,.60).normalize();
        }
        cap=Math.min(cap,approachSpeed(start,heading,day,maximum));
        double speed=AdaptiveCruise.accelerate(previous,cap);
        if(vessel!=null&&vessel.swift()&&speed>previous)speed=Math.min(cap,previous+(speed-previous)*1.4);
        s.velocity=heading.scale(speed/20);
        return s.velocity;
    }
    private static double approachSpeed(Vec3 position,Vec3 direction,long day,double requested){
        double clearance=Double.POSITIVE_INFINITY;
        for(String body:BODIES){
            if(!NaturalTravel.landable(body))continue;
            Vec3 toward=SolarSystem.bodyCenter(body,day,0).subtract(position);
            if(direction.dot(toward.normalize())<.25)continue;
            clearance=Math.min(clearance,Math.max(0,surfaceDistance(body,position,day,0)-100000));
        }
        double limit=CruiseControl.limit(requested,clearance);
        Vec3 solar=position.subtract(SolarSystem.sunCenter(day,0));
        double gap=CloseBodyGeometry.gap(solar.x,solar.y,solar.z,SolarSystem.SUN_HALF_EDGE);
        if(direction.dot(solar.normalize())<0||gap<=0)limit=Math.min(limit,SolarHeat.cruiseLimit(gap));
        return limit;
    }
    private static String entryBody(Vec3 position,Vec3 step,long day){
        String best=null;double distance=Double.POSITIVE_INFINITY;
        Vec3 direction=step.normalize();
        for(String id:BODIES){
            if(!NaturalTravel.landable(id))continue;
            double d=surfaceDistance(id,position,day,0);
            if(d>NaturalTravel.entryRange(id)||d>distance||direction.dot(SolarSystem.bodyCenter(id,day,0).subtract(position).normalize())<.25)continue;
            best=id;distance=d;
        }
        return best;
    }
    private static Vec3 approach(String body,Vec3 dir,long day){
        Vec3 center=SolarSystem.bodyCenter(body,day,0);
        if(dir.lengthSqr()<.0001)dir=new Vec3(0,0,1);
        double half=SolarSystem.half(body);Vec3 local=SolarSystem.frame(body,day,0).toLocal(dir);
        double max=Math.max(Math.abs(local.x),Math.max(Math.abs(local.y),Math.abs(local.z)));
        var minor=MinorBodies.named(body);
        double margin=minor!=null?(minor==MinorBodies.BELT?1000:minor.mineable()?60:350):body.equals("sun")?SolarHeat.GUIDED_GAP:165000;
        return center.add(dir.scale((half+margin)/Math.max(.1,max)));
    }
    private static double allowedFraction(Vec3 start,Vec3 step,long day){
        double hit=1;
        SolarSystem.Frame earth=SolarSystem.earthFrame(day,0),moon=SolarSystem.moonFrame(day,0);
        hit=Math.min(hit,entry(earth.toLocal(start.subtract(EarthPlanet.CENTER)),earth.toLocal(step),
                EarthPlanet.HALF_EDGE+EarthPlanet.LANDING_MARGIN+100));
        hit=Math.min(hit,entry(moon.toLocal(start.subtract(SolarSystem.moonCenter(day,0))),moon.toLocal(step),SolarSystem.MOON_HALF_EDGE+100000));
        // The Sun is traversable plasma, not a solid collision or dimension-entry boundary.
        for(PlanetCatalog planet:PlanetCatalog.values()){
            if(planet==PlanetCatalog.EARTH)continue;
            SolarSystem.Frame frame=planet.frame(day,0);
            hit=Math.min(hit,entry(frame.toLocal(start.subtract(planet.center(day,0))),frame.toLocal(step),planet.halfEdge+100000));
        }
        for(ExtendedBodies body:ExtendedBodies.values()){
            var frame=body.frame(day,0);
            hit=Math.min(hit,entry(frame.toLocal(start.subtract(body.center(day,0))),frame.toLocal(step),body.halfEdge+100000));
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
        if(body.equals("minor_belt"))return AsteroidBelt.distance(position,day,partial);
        Vec3 relative=position.subtract(SolarSystem.bodyCenter(body,day,partial));
        double half=SolarSystem.half(body);
        relative=SolarSystem.frame(body,day,partial).toLocal(relative);
        return Math.sqrt(Math.pow(Math.max(0,Math.abs(relative.x)-half),2)+Math.pow(Math.max(0,Math.abs(relative.y)-half),2)+Math.pow(Math.max(0,Math.abs(relative.z)-half),2));
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){removeSession(event.getEntity().getUUID());}
    @SubscribeEvent public static void stopped(ServerStoppedEvent event){SESSIONS.clear();SHIP_SESSIONS.clear();}
}
