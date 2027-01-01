package com.cyberspectraa.spacesoul.space;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.*;
import com.cyberspectraa.spacesoul.ship.KestrelEntity;
import com.cyberspectraa.spacesoul.ship.ShipArrival;
import com.cyberspectraa.spacesoul.ship.ShipTransferPolicy;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;

/** Server-owned launch/entry state. Dimension changes still use Forge teleport transport. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID)
public final class NaturalTravel {
    private static final Map<UUID,State> STATES=new HashMap<>();
    private static final class State {
        ResourceKey<Level> dimension;
        double lastY;
        int cooldown,remaining,launchWait;
        String destination;
        boolean directLaunch;
        UUID expectedShip,lastShip;
        int lastMounted=-1000;
    }
    public static void reset(ServerPlayer p){STATES.remove(p.getUUID());}
    private static State state(ServerPlayer p){return STATES.computeIfAbsent(p.getUUID(),id->new State());}
    public static boolean busy(ServerPlayer p){State s=STATES.get(p.getUUID());return ShipArrival.active(p)||s!=null&&(s.destination!=null||s.launchWait>0);}
    public static boolean landable(String id){return !id.equals("sun")&&(id.equals("earth")||PlanetSurfaces.named(id)!=null);}
    public static double entryRange(String id){return 350000;}
    public static int launchAltitude(Level level){return AltitudeLaunchPolicy.altitude(level.getMaxBuildHeight());}
    private static boolean allowed(ServerPlayer p){return p.isAlive()&&!p.isSpectator()&&(!p.isPassenger()||p.getVehicle() instanceof KestrelEntity)&&SoulCoreFlight.canEnter(p);}
    public static boolean requestPersonalLaunch(ServerPlayer p){
        if(p.isPassenger()||!p.isAlive()||p.isSpectator()||!SoulCoreFlight.canEnter(p)||busy(p))return false;
        State s=state(p);s.dimension=p.level().dimension();s.lastY=p.getY();
        s.launchWait=1;s.expectedShip=null;s.directLaunch=true;
        p.displayClientMessage(Component.literal("Preparing space sector..."),true);return true;
    }
    public static boolean requestLanding(ServerPlayer p,String body){
        if(com.cyberspectraa.spacesoul.ship.CabinTravel.tagged(p)||!SpaceTravel.SPACE.equals(p.level().dimension())||!allowed(p)||!landable(body)||busy(p))return false;
        if(p.getVehicle() instanceof KestrelEntity&&PlanetSurfaces.atmosphereOnly(body))return false;
        if(AstroFlight.surfaceDistance(body,AstroFlight.position(p),p.level().getDayTime(),0)>entryRange(body))return false;
        State s=state(p);if(s.cooldown>0)return false;
        s.dimension=p.level().dimension();s.destination=body;s.remaining=4;s.expectedShip=p.getVehicle() instanceof KestrelEntity ship?ship.getUUID():null;
        p.displayClientMessage(Component.literal((PlanetSurfaces.atmosphereOnly(body)?"Entering atmosphere of ":"Descending to ")+body+"..."),true);

        return true;
    }
    public static boolean tick(ServerPlayer p){
        State s=state(p);var dim=p.level().dimension();
        if(s.dimension==null||!s.dimension.equals(dim)){
            s.dimension=dim;s.lastY=p.getY();s.destination=null;s.cooldown=40;s.expectedShip=null;s.lastShip=null;s.launchWait=0;s.directLaunch=false;
        }
        s.lastY=p.getY();
        if(s.cooldown>0)s.cooldown--;
        if(ShipArrival.active(p))return false;
        UUID currentShip=p.getVehicle() instanceof KestrelEntity mounted?mounted.getUUID():null;
        if(currentShip!=null){s.lastShip=currentShip;s.lastMounted=p.tickCount;}
        if(s.launchWait>0){
            if(!(s.directLaunch?p.isAlive()&&!p.isPassenger()&&SoulCoreFlight.canEnter(p):allowed(p))||!ShipTransferPolicy.matches(s.expectedShip,currentShip)||(!s.directLaunch&&!AltitudeLaunchPolicy.retained(p.getY(),p.level().getMaxBuildHeight()))||++s.launchWait>LaunchChunks.TIMEOUT){
                s.launchWait=0;s.expectedShip=null;s.directLaunch=false;s.cooldown=60;AstroFlight.clear(p);
                p.displayClientMessage(Component.literal("Launch cancelled: destination not ready or seat changed."),true);return true;
            }
            if(!SpaceTravel.launchReady(p))return true;
            if(!s.directLaunch&&!AltitudeLaunchPolicy.reached(p.getY(),p.level().getMaxBuildHeight()))return true;
            UUID expected=s.expectedShip;boolean direct=s.directLaunch;s.launchWait=0;s.directLaunch=false;s.expectedShip=null;s.cooldown=60;
            int result=0;
            try{result=direct?SpaceTravel.enter(p.createCommandSourceStack()):SpaceTravel.enterNatural(p.createCommandSourceStack(),expected);}catch(com.mojang.brigadier.exceptions.CommandSyntaxException ignored){}
            if(result==0){AstroFlight.clear(p);p.displayClientMessage(Component.literal("Launch cancelled; try again."),true);}
            s.dimension=p.level().dimension();s.lastY=p.getY();return true;
        }
        if(s.destination!=null){
            boolean launch=s.destination.equals("space");
            if(!ShipTransferPolicy.matches(s.expectedShip,currentShip)||!allowed(p)||(launch&&p.getY()<launchAltitude(p.level())-16)){
                s.destination=null;s.cooldown=40;p.displayClientMessage(Component.literal("Transition cancelled"),true);return false;
            }
            p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            if(!launch)AstroFlight.tick(p);
            if(--s.remaining>0)return true;
            if(launch&&!SpaceTravel.launchReady(p)){s.destination=null;s.launchWait=1;s.directLaunch=false;return true;}
            String destination=s.destination;UUID expected=s.expectedShip;s.destination=null;s.expectedShip=null;s.cooldown=60;
            int result=0;
            try{
                result=launch?SpaceTravel.enterNatural(p.createCommandSourceStack(),expected):SpaceTravel.landSelected(p,destination);
            }catch(com.mojang.brigadier.exceptions.CommandSyntaxException ignored){}
            if(result==0)p.displayClientMessage(Component.literal("Transition cancelled"),true);
            s.dimension=p.level().dimension();s.lastY=p.getY();
            return true;
        }
        boolean surface=Level.OVERWORLD.equals(dim)||PlanetSurfaces.of(dim)!=null;
        if(surface&&p.getVehicle() instanceof KestrelEntity ship){
            if(s.cooldown==0&&allowed(p)&&ship.ready()&&!ship.deploying()&&ship.getFirstPassenger()==p&&AltitudeLaunchPolicy.reached(p.getY(),p.level().getMaxBuildHeight())){
                s.launchWait=1;s.directLaunch=false;s.expectedShip=ship.getUUID();
                p.displayClientMessage(Component.literal("Preparing space sector..."),true);
                return true;
            }
            return false;
        }
        // A transient dismount at launch height must not become personal flight.
        if(surface&&currentShip==null&&s.lastShip!=null&&p.tickCount-s.lastMounted<=ShipTransferPolicy.CONFIRM_TICKS&&AltitudeLaunchPolicy.retained(p.getY(),p.level().getMaxBuildHeight())){
            var entity=p.serverLevel().getEntity(s.lastShip);
            if(entity instanceof KestrelEntity ship)ShipArrival.remount(p,ship);
            s.cooldown=60;return true;
        }
        if(surface&&s.cooldown==0&&allowed(p)&&!p.isPassenger()&&!com.cyberspectraa.spacesoul.ship.CabinTravel.tagged(p)
                &&AltitudeLaunchPolicy.reached(p.getY(),p.level().getMaxBuildHeight())){
            s.launchWait=1;s.directLaunch=false;s.expectedShip=null;
            p.displayClientMessage(Component.literal("Preparing space sector..."),true);
            return true;
        }
        return false;
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){STATES.remove(e.getEntity().getUUID());}
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){STATES.clear();}
}
