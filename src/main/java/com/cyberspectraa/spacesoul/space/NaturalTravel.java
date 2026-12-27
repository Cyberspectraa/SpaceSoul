package com.cyberspectraa.spacesoul.space;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.*;
import com.cyberspectraa.spacesoul.ship.KestrelEntity;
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
        int cooldown,remaining;
        String destination;
    }
    private static State state(ServerPlayer p){return STATES.computeIfAbsent(p.getUUID(),id->new State());}
    public static boolean busy(ServerPlayer p){State s=STATES.get(p.getUUID());return s!=null&&s.destination!=null;}
    public static boolean landable(String id){return !id.equals("sun")&&(id.equals("earth")||PlanetSurfaces.named(id)!=null);}
    public static double entryRange(String id){return 350000;}
    public static int launchAltitude(Level level){return level.getMaxBuildHeight()+24;}
    private static boolean allowed(ServerPlayer p){return p.isAlive()&&!p.isSpectator()&&(!p.isPassenger()&&SoulCoreFlight.hasCore(p)||p.getVehicle() instanceof KestrelEntity&&SoulCoreFlight.canEnter(p));}
    public static boolean requestLanding(ServerPlayer p,String body){
        if(!SpaceTravel.SPACE.equals(p.level().dimension())||!allowed(p)||!landable(body)||busy(p))return false;
        if(p.getVehicle() instanceof KestrelEntity&&PlanetSurfaces.atmosphereOnly(body))return false;
        if(AstroFlight.surfaceDistance(body,AstroFlight.position(p),p.level().getDayTime(),0)>entryRange(body))return false;
        State s=state(p);if(s.cooldown>0)return false;
        s.dimension=p.level().dimension();s.destination=body;s.remaining=4;
        p.displayClientMessage(Component.literal((PlanetSurfaces.atmosphereOnly(body)?"Entering atmosphere of ":"Descending to ")+body+"..."),true);

        return true;
    }
    public static boolean tick(ServerPlayer p){
        State s=state(p);var dim=p.level().dimension();
        if(s.dimension==null||!s.dimension.equals(dim)){
            s.dimension=dim;s.lastY=p.getY();s.destination=null;s.cooldown=40;
        }
        double climb=p.getY()-s.lastY;s.lastY=p.getY();
        if(s.cooldown>0)s.cooldown--;
        if(s.destination!=null){
            boolean launch=s.destination.equals("space");
            if(!allowed(p)||(launch&&(!p.getAbilities().flying||p.getY()<launchAltitude(p.level())-16))){
                s.destination=null;s.cooldown=40;p.displayClientMessage(Component.literal("Transition cancelled"),true);return false;
            }
            p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            if(!launch)AstroFlight.tick(p);
            if(--s.remaining>0)return true;
            String destination=s.destination;s.destination=null;s.cooldown=60;
            int result=0;
            try{
                result=launch?SpaceTravel.enterNatural(p.createCommandSourceStack()):SpaceTravel.landSelected(p,destination);
            }catch(com.mojang.brigadier.exceptions.CommandSyntaxException ignored){}
            if(result==0)p.displayClientMessage(Component.literal("Transition cancelled"),true);
            s.dimension=p.level().dimension();s.lastY=p.getY();
            return true;
        }
        boolean surface=Level.OVERWORLD.equals(dim)||PlanetSurfaces.of(dim)!=null;
        if(surface&&p.getVehicle() instanceof KestrelEntity ship){
            if(s.cooldown==0&&allowed(p)&&ship.wantsLaunch()&&p.getY()>=launchAltitude(p.level())){
                s.cooldown=60;
                try{SpaceTravel.enterNatural(p.createCommandSourceStack());}catch(com.mojang.brigadier.exceptions.CommandSyntaxException ignored){}
                s.dimension=p.level().dimension();s.lastY=p.getY();return true;
            }
            return false;
        }
        if(surface&&s.cooldown==0&&allowed(p)&&p.getAbilities().flying
                &&p.getY()>=launchAltitude(p.level())&&climb>.035){
            s.destination="space";s.remaining=4;
            p.displayClientMessage(Component.literal("Leaving surface..."),true);
            return true;
        }
        return false;
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){STATES.remove(e.getEntity().getUUID());}
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){STATES.clear();}
}
