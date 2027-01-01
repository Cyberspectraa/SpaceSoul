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
        boolean cruise,guide,enter;int target,lastInput=-1000,mask,settled;
        UUID vessel;Vec3 velocity=Vec3.ZERO,goal;
        final Deque<Vec3> waypoints=new ArrayDeque<>();
    }
    private static final Map<UUID,State> states=new HashMap<>();
    private static State state(ServerPlayer p){return states.computeIfAbsent(p.getUUID(),id->new State());}
    private static KestrelEntity ship(ServerPlayer p){return p.getVehicle() instanceof KestrelEntity k&&k.modern()&&k.getFirstPassenger()==p?k:null;}
    private static boolean allowed(ServerPlayer p){return CompressedSol.is(p.level())&&p.isAlive()&&!p.isSpectator()&&SoulCoreFlight.canEnter(p)&&!ShipArrival.active(p);}
    public static void forget(ServerPlayer p){states.remove(p.getUUID());}
    public static void stop(ServerPlayer p){State s=state(p);s.cruise=false;s.guide=false;s.enter=false;s.mask=0;s.velocity=Vec3.ZERO;s.settled=0;s.waypoints.clear();s.goal=null;}
    public static boolean localVisual(ServerPlayer p){return CompressedSol.is(p.level());}
    public static boolean canWalk(ServerPlayer p,KestrelEntity k){
        State s=state(p);return ship(p)==k&&allowed(p)&&k.localSpaceInput(p)==0&&!s.cruise&&!s.guide&&
            CabinPolicy.stationary(k.actualSpeed(),s.velocity.length(),k.getDeltaMovement().length(),s.settled)&&CabinPolicy.canWalk(false,true,false,false,k.hullPitch(),k.cabinBank());
    }
    public static void target(ServerPlayer p,String id){int n=AstroFlight.BODIES.indexOf(id);if(n>=0){stop(p);state(p).target=n;}}
    public static void input(ServerPlayer p,TravelIntent intent){
        if(!allowed(p)||CabinTravel.tagged(p))return;
        State s=state(p);int index=AstroFlight.BODIES.indexOf(intent.destination());
        switch(intent.kind()){
            case TOGGLE->{boolean on=!s.cruise;stop(p);s.cruise=on;p.displayClientMessage(Component.literal(on?"Shared cruise enabled.":"Local flight / braking."),true);}
            case MOVE->{if(AdaptiveCruise.valid(intent.value())&&s.cruise&&!s.guide){s.mask=intent.value();s.lastInput=p.tickCount;}}
            case TARGET->{if(index>=0)target(p,intent.destination());}
            case ENTER->{if(index>=0&&NaturalTravel.landable(intent.destination())&&CompressedSol.gap(intent.destination(),p.position())<=CompressedSolLayout.ENTRY)SpaceTravel.landSelected(p,intent.destination());}
            case GUIDE,GUIDE_ENTER->{
                if(index<0||ship(p)==null)return;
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
    private static boolean safe(ServerPlayer p,KestrelEntity k,AABB box){
        var level=p.serverLevel();
        for(int x=((int)Math.floor(box.minX))>>4;x<=((int)Math.floor(box.maxX))>>4;x++)
            for(int z=((int)Math.floor(box.minZ))>>4;z<=((int)Math.floor(box.maxZ))>>4;z++)
                if(level.getChunkSource().getChunkNow(x,z)==null)return false;
        return level.getWorldBorder().isWithinBounds(box)&&!level.getBlockCollisions(k,box).iterator().hasNext()&&
            level.getEntities(k,box.inflate(8,2,8),e->!e.isSpectator()&&e!=p&&e.getRootVehicle()!=k&&e.getBoundingBox().intersects(box)&&(e instanceof net.minecraft.world.entity.LivingEntity||e instanceof KestrelEntity)).isEmpty();
    }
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
        double yaw=Math.toRadians(p.getYRot());
        Vec3 direction=p.getLookAngle().scale(forward).add(new Vec3(Math.cos(yaw),0,Math.sin(yaw)).scale(side)).add(0,vertical,0);
        double cap=CompressedSolLayout.speed(k.swift(),s.cruise,k.speedLevel());
        if(s.guide){
            direction=s.goal.subtract(start);double distance=direction.length();
            if(distance<.45){
                if(!s.waypoints.isEmpty()){
                    s.goal=s.waypoints.removeFirst();s.velocity=Vec3.ZERO;sync(p,s,0);return;
                }
                boolean enter=s.enter;String id=AstroFlight.BODIES.get(s.target);stop(p);k.cosmicSpeed(0);k.localSpaceVisual(0,0,0,0);sync(p,s,0);
                if(enter)SpaceTravel.landSelected(p,id);return;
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
        if(step.lengthSqr()>1e-8&&CompressedSol.clear(start,start.add(step))&&safe(p,k,k.getBoundingBox().expandTowards(step).inflate(.12))){
            Vec3 before=k.position();k.move(MoverType.SELF,step);k.positionRider(p);s.velocity=k.position().subtract(before);
        }else{
            if(s.guide&&step.lengthSqr()>1e-8){stop(p);p.displayClientMessage(Component.literal("Guide paused: obstruction or unloaded chunks."),true);}
            s.velocity=Vec3.ZERO;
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
