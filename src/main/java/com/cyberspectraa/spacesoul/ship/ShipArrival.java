package com.cyberspectraa.spacesoul.ship;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.space.SpaceTravel;
import com.cyberspectraa.spacesoul.flight.SoulCoreFlight;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;

/** A server-owned mount confirmation for dimension changes. A passenger packet
 * sent before a client's new chunk/entity is present can be ignored by vanilla.
 * Repeat it at bounded intervals; if the server seat was actually lost, repair
 * only the exact recorded ship, never the closest vehicle. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID)
public final class ShipArrival {
    private record Arrival(UUID ship,ResourceKey<Level> dimension,Vec3 position,int started){}
    private static final Map<UUID,Arrival> pending=new HashMap<>();
    public static void begin(ServerPlayer p,KestrelEntity ship){
        pending.put(p.getUUID(),new Arrival(ship.getUUID(),p.level().dimension(),p.position(),p.getServer().getTickCount()));
    }
    public static void cancel(ServerPlayer p){pending.remove(p.getUUID());}
    public static boolean active(ServerPlayer p){return pending.containsKey(p.getUUID());}
    public static boolean remount(ServerPlayer p,KestrelEntity ship){
        if(p.getVehicle()==ship&&ship.getFirstPassenger()==p)return true;
        if(!ShipTransferPolicy.recover(p.isAlive(),p.level()==ship.level(),ship.getPassengers().isEmpty(),!p.isPassenger(),p.distanceToSqr(ship)))return false;
        if(!p.startRiding(ship,true)||p.getVehicle()!=ship||ship.getFirstPassenger()!=p)return false;
        ship.positionRider(p);p.setDeltaMovement(Vec3.ZERO);p.fallDistance=0;
        SoulCoreFlight.stopForTravel(p);
        // Send to the pilot directly, even if the initial entity tracker update
        // had no opportunity to include them.
        p.connection.send(new ClientboundSetPassengersPacket(ship));
        return true;
    }
    /** Return true only while the expected seat is missing: skip independent flight. */
    public static boolean tick(ServerPlayer p){
        Arrival a=pending.get(p.getUUID());if(a==null)return false;
        if(!p.isAlive()||p.isSpectator()||!p.level().dimension().equals(a.dimension())){
            pending.remove(p.getUUID());return false;
        }
        int age=p.getServer().getTickCount()-a.started();
        var entity=p.serverLevel().getEntity(a.ship());
        // A normal grounded dismount after arrival is not a lost airborne seat.
        if(age>5&&entity instanceof KestrelEntity landed&&!landed.space()&&landed.onGround()&&p.getVehicle()!=landed){pending.remove(p.getUUID());return false;}
        if(entity instanceof KestrelEntity ship&&!ship.isRemoved()&&remount(p,ship)){
            if(ShipTransferPolicy.resend(age))p.connection.send(new ClientboundSetPassengersPacket(ship));
            if(age>=ShipTransferPolicy.CONFIRM_TICKS)pending.remove(p.getUUID());
            return false;
        }
        if(p.isPassenger()){
            // An unrelated mount (e.g. an admin action) must not be overridden.
            pending.remove(p.getUUID());return false;
        }
        if(!ShipTransferPolicy.expired(age)){
            p.setDeltaMovement(Vec3.ZERO);p.fallDistance=0;
            if(age==1||age==15||age==30||age==45){
                p.displayClientMessage(Component.literal("Synchronizing your spacecraft seat..."),true);
                p.connection.teleport(a.position().x,a.position().y,a.position().z,p.getYRot(),p.getXRot());
            }
            return true;
        }
        pending.remove(p.getUUID());
        // A genuinely missing/occupied ship is not cloned: that would risk duplication.
        p.sendSystemMessage(Component.literal("Could not recover the expected spacecraft "+a.ship()+". Remaining in the current dimension."));
        SpaceTravel.recoverMissingShip(p);
        return true;
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){pending.remove(e.getEntity().getUUID());}
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){pending.clear();}
    private ShipArrival(){}
}
