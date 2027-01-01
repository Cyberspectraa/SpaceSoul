package com.cyberspectraa.spacesoul.flight;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.space.*;
import com.cyberspectraa.spacesoul.ship.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;

/** Native entity movement in a shared test dimension. No private anchors, rebase,
 * coordinate shifts or cross-frame proxies. Only controls are session-local. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID)
public final class CompressedSolFlight {
    private static final class State{
        boolean cruise,guide,enter;int target,lastInput=-1000,mask,settled,chunkWait,entryTicks,nextEntryTick,lastNotice=-1000;
        String entryBody;
        UUID vessel;Vec3 velocity=Vec3.ZERO,goal;
        final Deque<Vec3> waypoints=new ArrayDeque<>();
    }
    private static final Map<UUID,State> states=new HashMap<>();
    private static State state(ServerPlayer p){return states.computeIfAbsent(p.getUUID(),id->new State());}
    private static KestrelEntity ship(ServerPlayer p){return p.getVehicle() instanceof KestrelEntity k&&k.modern()&&k.getFirstPassenger()==p?k:null;}
    private static boolean allowed(ServerPlayer p){return CompressedSol.physical(p.level())&&p.isAlive()&&!p.isSpectator()&&SoulCoreFlight.canEnter(p)&&!ShipArrival.active(p);}
    public static boolean navigationBusy(ServerPlayer p){State s=states.get(p.getUUID());return s!=null&&(s.cruise||s.guide);}
    public static void forget(ServerPlayer p){states.remove(p.getUUID());}
    public static void stop(ServerPlayer p){State s=state(p);s.cruise=false;s.guide=false;s.enter=false;s.mask=0;s.velocity=Vec3.ZERO;s.settled=0;s.waypoints.clear();s.goal=null;s.chunkWait=0;s.entryTicks=0;s.entryBody=null;}
    public static boolean localVisual(ServerPlayer p){return CompressedSol.physical(p.level());}
    public static boolean canWalk(ServerPlayer p,KestrelEntity k){
        State s=state(p);return ship(p)==k&&allowed(p)&&k.localSpaceInput(p)==0&&!s.cruise&&!s.guide&&
            CabinPolicy.stationary(k.actualSpeed(),s.velocity.length(),k.getDeltaMovement().length(),s.settled)&&CabinPolicy.canWalk(false,true,false,false,k.hullPitch(),k.cabinBank());
    }
    public static void target(ServerPlayer p,String id){int n=AstroFlight.BODIES.indexOf(id);if(n>=0){stop(p);state(p).target=n;}}
    public static void input(ServerPlayer p,TravelIntent intent){
        if(!allowed(p)||CabinTravel.tagged(p))return;
        State s=state(p);int index=AstroFlight.BODIES.indexOf(intent.destination());
        if(DeepSpace.is(p.level())&&intent.kind()!=TravelIntent.Kind.TOGGLE&&intent.kind()!=TravelIntent.Kind.MOVE)return;
        switch(intent.kind()){
            case TOGGLE->{boolean on=!s.cruise;stop(p);s.cruise=on;p.displayClientMessage(Component.literal(on?"Shared cruise enabled.":"Local flight / braking."),true);}
            case MOVE->{if(AdaptiveCruise.valid(intent.value())&&s.cruise&&!s.guide){s.mask=intent.value();s.lastInput=p.tickCount;}}
            case TARGET->{if(index>=0)target(p,intent.destination());}
            case ENTER->{if(index>=0&&CompressedSolLayout.body(intent.destination())!=null&&NaturalTravel.landable(intent.destination())&&CompressedSol.gap(intent.destination(),p.position())<=CompressedSolLayout.ENTRY)attemptEntry(p,s,ship(p),intent.destination());}
            case GUIDE,GUIDE_ENTER->{
                if(index<0||ship(p)==null||CompressedSolLayout.body(intent.destination())==null)return;
                stop(p);s.target=index;
                var body=CompressedSolLayout.body(intent.destination());Vec3 start=p.position();
                var route=CompressedSolLayout.route(body,CompressedSol.point(start));
                if(route.isEmpty()){p.displayClientMessage(Component.literal("No clear guide route. Fly around the body first."),true);return;}
                for(var point:route)s.waypoints.add(CompressedSol.vec(point));
                s.goal=s.waypoints.removeFirst();s.cruise=true;s.guide=true;s.enter=intent.kind()==TravelIntent.Kind.GUIDE_ENTER&&NaturalTravel.landable(body.id());
            }
            default->{}
        }
    }
    private static boolean loaded(ServerPlayer p,AABB box){
        var level=p.serverLevel();
        for(int x=((int)Math.floor(box.minX))>>4;x<=((int)Math.floor(box.maxX))>>4;x++)
            for(int z=((int)Math.floor(box.minZ))>>4;z<=((int)Math.floor(box.maxZ))>>4;z++)
                if(level.getChunkSource().getChunkNow(x,z)==null)return false;
        return true;
    }
    private static boolean unobstructed(ServerPlayer p,KestrelEntity k,AABB box){
        var level=p.serverLevel();
        return level.getWorldBorder().isWithinBounds(box)&&!level.getBlockCollisions(k,box).iterator().hasNext()&&
            level.getEntities(k,box.inflate(8,2,8),e->!e.isSpectator()&&e!=p&&e.getRootVehicle()!=k&&e.getBoundingBox().intersects(box)&&(e instanceof net.minecraft.world.entity.LivingEntity||e instanceof KestrelEntity)).isEmpty();
    }
    private static boolean safe(ServerPlayer p,KestrelEntity k,AABB box){return loaded(p,box)&&unobstructed(p,k,box);}
    private static void notice(ServerPlayer p,State s,String text){
        if(p.tickCount-s.lastNotice>=40){s.lastNotice=p.tickCount;p.displayClientMessage(Component.literal(text),true);}
    }
    private static void attemptEntry(ServerPlayer p,State s,KestrelEntity k,String body){
        if(p.tickCount<s.nextEntryTick)return;
        if(k!=null&&PlanetSurfaces.atmosphereOnly(body)){notice(p,s,"This ship is not rated for giant atmosphere entry.");return;}
        stop(p);s.nextEntryTick=p.tickCount+60;
        if(k!=null){k.setDeltaMovement(Vec3.ZERO);k.cosmicSpeed(0);k.localSpaceVisual(0,0,0,0);}
        sync(p,s,0);
        p.displayClientMessage(Component.literal("Entering "+body+"..."),true);
        SpaceTravel.landSelected(p,body);
    }
    private static void resetApproach(State s){s.entryTicks=0;s.entryBody=null;}
    public static void tick(ServerPlayer p){
        State s=state(p);KestrelEntity k=ship(p);
        if(!allowed(p)||k==null){
            stop(p);KestrelEntity cabin=CabinTravel.ship(p);
            if(cabin!=null){cabin.setDeltaMovement(Vec3.ZERO);cabin.cosmicSpeed(0);cabin.localSpaceVisual(0,0,0,0);}
            sync(p,s,0);return;
        }
        if(!k.getUUID().equals(s.vessel)){stop(p);s.vessel=k.getUUID();}
        Vec3 start=k.seatPosition();
        int mask=s.cruise?(p.tickCount-s.lastInput<=8?s.mask:0):k.localSpaceInput(p);
        int forward=AdaptiveCruise.axis(mask,AdaptiveCruise.FORWARD,AdaptiveCruise.BACK),
            side=AdaptiveCruise.axis(mask,AdaptiveCruise.RIGHT,AdaptiveCruise.LEFT),vertical=AdaptiveCruise.axis(mask,AdaptiveCruise.UP,AdaptiveCruise.DOWN);
        Vec3 right=CompressedSol.vec(CompressedSolLayout.right(p.getYRot()));
        Vec3 direction=p.getLookAngle().scale(forward).add(right.scale(side)).add(0,vertical,0);
        double cap=CompressedSolLayout.speed(k.swift(),s.cruise,k.speedLevel());
        if(s.guide){
            direction=s.goal.subtract(start);double distance=direction.length();
            if(distance<.45){
                if(!s.waypoints.isEmpty()){
                    s.goal=s.waypoints.removeFirst();s.velocity=Vec3.ZERO;sync(p,s,0);return;
                }
                boolean enter=s.enter;String id=AstroFlight.BODIES.get(s.target);stop(p);k.cosmicSpeed(0);k.localSpaceVisual(0,0,0,0);sync(p,s,0);
                if(enter)attemptEntry(p,s,k,id);return;
            }
            cap=Math.min(cap,Math.max(.08,Math.min(distance*.13,Math.sqrt(2*(k.swift()?.20:.13)*distance))));forward=1;
        }
        Vec3 desired=direction.lengthSqr()<1e-8?Vec3.ZERO:direction.normalize().scale(cap);
        Vec3 diff=desired.subtract(s.velocity);double acceleration=k.swift()?.20:.13;
        if(diff.length()>acceleration)diff=diff.normalize().scale(acceleration);
        Vec3 step=s.velocity.add(diff);
        if(s.guide&&step.length()>=s.goal.distanceTo(start))step=s.goal.subtract(start);
        k.levelHull();
        if(Math.abs(k.hullPitch())>.01){s.velocity=Vec3.ZERO;s.settled=0;sync(p,s,0);return;}
        if(direction.horizontalDistanceSqr()>.01&&safe(p,k,k.getBoundingBox().inflate(3))){
            Vec3 old=k.position();float oldYaw=k.getYRot();
            k.guideHeading(direction);
            if(!safe(p,k,k.getBoundingBox().inflate(.12))){k.moveTo(old.x,old.y,old.z,oldYaw,0);k.positionRider(p);}
        }
        start=k.seatPosition();
        boolean moving=step.lengthSqr()>1e-8;
        Vec3 next=start.add(step);
        AABB sweep=k.getBoundingBox().expandTowards(step).inflate(.12);
        if(!moving){
            s.velocity=Vec3.ZERO;s.chunkWait=0;resetApproach(s);
        }else if(!(DeepSpace.is(p.level())?DeepSpace.clear(start,next):CompressedSol.clear(start,next))){
            s.velocity=Vec3.ZERO;s.chunkWait=0;
            var body=DeepSpace.is(p.level())?null:CompressedSolLayout.blockingBody(CompressedSol.point(start),CompressedSol.point(next));
            if(s.guide){stop(p);notice(p,s,"Guide stopped: celestial safety boundary.");}
            else if(body!=null&&NaturalTravel.landable(body.id())&&!PlanetSurfaces.atmosphereOnly(body.id())){
                if(!safe(p,k,sweep)){
                    resetApproach(s);
                    if(!loaded(p,sweep)){LaunchChunks.ready(p,p.serverLevel(),next);notice(p,s,"Preparing approach chunks...");}
                    else notice(p,s,"Approach obstructed by nearby traffic or blocks.");
                }else if(p.tickCount>=s.nextEntryTick&&CompressedSolLayout.entryIntent(body,CompressedSol.point(start),CompressedSol.point(p.getLookAngle()),forward,side,vertical)){
                    if(!body.id().equals(s.entryBody)){s.entryBody=body.id();s.entryTicks=0;}
                    s.target=AstroFlight.BODIES.indexOf(body.id());
                    if(++s.entryTicks>=12){attemptEntry(p,s,k,body.id());return;}
                    if(s.entryTicks==1)p.displayClientMessage(Component.literal("Hold forward to enter "+body.id()+", or use B > Land."),true);
                }else{resetApproach(s);notice(p,s,"Planet approach boundary. Use B > Land or face the planet and hold forward.");}
            }else{resetApproach(s);notice(p,s,body!=null?"Celestial safety boundary. This ship cannot enter "+body.id()+".":"Reached the system flight boundary.");}
        }else if(!loaded(p,sweep)){
            resetApproach(s);s.velocity=Vec3.ZERO;
            LaunchChunks.ready(p,p.serverLevel(),next);
            if(++s.chunkWait>=LaunchChunks.TIMEOUT&&s.guide){stop(p);p.displayClientMessage(Component.literal("Guide cancelled: chunks did not load. Retry the route."),true);}
            else notice(p,s,s.guide?"Guide holding for chunks; will resume automatically.":"Preparing flight chunks...");
        }else if(!unobstructed(p,k,sweep)){
            resetApproach(s);s.velocity=Vec3.ZERO;s.chunkWait=0;
            if(s.guide){stop(p);p.displayClientMessage(Component.literal("Guide stopped: traffic or block obstruction."),true);}
            else notice(p,s,"Flight obstructed by nearby traffic or blocks.");
        }else{
            s.chunkWait=0;resetApproach(s);
            Vec3 before=k.position();k.move(MoverType.SELF,step);k.positionRider(p);s.velocity=k.position().subtract(before);
            // Request a bounded neighbourhood ahead, not a whole route. Reuse the
            // server-wide non-blocking ticket budget and expiration policy.
            if(p.tickCount%5==0){
                Vec3 ahead=CompressedSol.vec(CompressedSolLayout.lookAhead(CompressedSol.point(next),CompressedSol.point(step)));
                if(ahead.distanceToSqr(next)>1&&(DeepSpace.is(p.level())?DeepSpace.clear(next,ahead):CompressedSol.clear(next,ahead)))LaunchChunks.ready(p,p.serverLevel(),ahead);
            }
        }
        k.setDeltaMovement(Vec3.ZERO);double speed=s.velocity.length()*20;k.cosmicSpeed(speed);k.localSpaceVisual(forward,vertical,side,s.velocity.length());
        if(!s.cruise&&!s.guide&&mask==0&&CabinPolicy.stationary(speed,s.velocity.length(),k.getDeltaMovement().length(),CabinPolicy.SETTLE_TICKS)&&CabinPolicy.canWalk(false,true,false,false,k.hullPitch(),k.cabinBank()))s.settled=Math.min(CabinPolicy.SETTLE_TICKS,s.settled+1);else s.settled=0;
        sync(p,s,speed);
    }
    private static void sync(ServerPlayer p,State s,double speed){AstroNetwork.sync(p,Vec3.ZERO,s.cruise,2,s.target,speed,allowed(p),s.guide,p.level().getDayTime(),false);}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){states.remove(e.getEntity().getUUID());}
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){states.clear();}
    private CompressedSolFlight(){}
}
