package com.cyberspectraa.spacesoul.ship;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.*;
import com.cyberspectraa.spacesoul.space.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import java.util.*;

/** One durable binding per owner; last-known chunk is only a lookup hint,
 * never authority to recreate a vessel or teleport to an empty location. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID)
public final class NomadBunks extends SavedData {
    private record Binding(UUID vessel,String dimension,Vec3 position){}
    private final Map<UUID,Binding> bindings=new HashMap<>();
    private record Pending(Level level,Vec3 fallback,int expires){}
    private static final Map<UUID,Pending> PENDING=new HashMap<>();
    private static NomadBunks of(MinecraftServer server){return server.overworld().getDataStorage().computeIfAbsent(NomadBunks::load,NomadBunks::new,"spacesoul_bunks");}
    private static NomadBunks load(CompoundTag tag){
        var d=new NomadBunks();
        for(Tag raw:tag.getList("Bindings",Tag.TAG_COMPOUND)){
            CompoundTag row=(CompoundTag)raw;
            Vec3 at=new Vec3(row.getDouble("X"),row.getDouble("Y"),row.getDouble("Z"));
            if(row.hasUUID("Owner")&&row.hasUUID("Ship")&&Double.isFinite(at.lengthSqr())&&Math.abs(at.x)<30000000&&Math.abs(at.z)<30000000)
                d.bindings.put(row.getUUID("Owner"),new Binding(row.getUUID("Ship"),row.getString("Dimension"),at));
        }return d;
    }
    @Override public CompoundTag save(CompoundTag tag){
        ListTag rows=new ListTag();
        for(var e:bindings.entrySet()){
            Binding b=e.getValue();CompoundTag row=new CompoundTag();row.putUUID("Owner",e.getKey());row.putUUID("Ship",b.vessel());
            row.putString("Dimension",b.dimension());row.putDouble("X",b.position().x);row.putDouble("Y",b.position().y);row.putDouble("Z",b.position().z);rows.add(row);
        }tag.put("Bindings",rows);return tag;
    }
    static boolean stationary(KestrelEntity ship){
        return ship.nomad()&&!ship.isRemoved()&&!ship.deploying()&&!ship.testPilot()&&!ship.ambient()&&!ship.isVehicle()
            &&BunkSpawnPolicy.settled(ship.actualSpeed(),ship.getDeltaMovement().length(),ship.hullPitch(),ship.cabinBank())
            &&(ship.space()?CompressedSol.physical(ship.level())&&ship.rampState()<=.01:ship.parked()||ship.onGround());
    }
    static boolean bind(ServerPlayer p,KestrelEntity ship){
        if(!stationary(ship)||!ship.ownedBy(p))return false;
        var data=of(p.getServer());data.bindings.put(p.getUUID(),new Binding(ship.getUUID(),ship.level().dimension().location().toString(),ship.position()));data.setDirty();
        p.displayClientMessage(Component.literal("Respawn bound to "+ship.registration()+". Normal bed remains your fallback."),false);return true;
    }
    static void track(KestrelEntity ship,UUID owner){
        if(owner==null||!(ship.level() instanceof ServerLevel level))return;
        var d=of(level.getServer());var old=d.bindings.get(owner);
        if(old==null||!old.vessel().equals(ship.getUUID()))return;
        String world=level.dimension().location().toString();
        if(!old.dimension().equals(world)||old.position().distanceToSqr(ship.position())>.01){
            d.bindings.put(owner,new Binding(old.vessel(),world,ship.position()));d.setDirty();
        }
    }
    public static int clear(ServerPlayer p){var d=of(p.getServer());if(d.bindings.remove(p.getUUID())!=null)d.setDirty();PENDING.remove(p.getUUID());p.sendSystemMessage(Component.literal("Ship respawn binding cleared."));return 1;}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void vanillaSpawn(PlayerSetSpawnEvent e){
        if(!e.isCanceled()&&e.getNewSpawn()!=null&&e.getEntity() instanceof ServerPlayer p&&p.getServer().getPlayerList().getPlayer(p.getUUID())==p&&(!e.getNewSpawn().equals(p.getRespawnPosition())||!e.getSpawnLevel().equals(p.getRespawnDimension()))){var d=of(p.getServer());if(d.bindings.remove(p.getUUID())!=null)d.setDirty();PENDING.remove(p.getUUID());}
    }
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){
        if(e.isEndConquered()||!(e.getEntity() instanceof ServerPlayer p)||!of(p.getServer()).bindings.containsKey(p.getUUID()))return;
        PENDING.put(p.getUUID(),new Pending(p.level(),p.position(),p.getServer().getTickCount()+200));
    }
    private static void fallback(ServerPlayer p,String reason){PENDING.remove(p.getUUID());p.sendSystemMessage(Component.literal("Nomad respawn unavailable ("+reason+"). Using normal spawn."));}
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){
        if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p))return;
        Pending pending=PENDING.get(p.getUUID());if(pending==null)return;
        if(p.getServer().getTickCount()>pending.expires()){fallback(p,"ship not loaded in time");return;}
        if(!p.isAlive()||p.isPassenger()||p.level()!=pending.level()||!BunkSpawnPolicy.waiting(p.position().distanceToSqr(pending.fallback()),p.getServer().getTickCount(),pending.expires())){fallback(p,"player moved");return;}
        Binding binding=of(p.getServer()).bindings.get(p.getUUID());if(binding==null){PENDING.remove(p.getUUID());return;}
        KestrelEntity ship=null;ServerLevel target=null;
        for(ServerLevel level:p.getServer().getAllLevels()){
            if(level.dimension().location().toString().equals(binding.dimension()))target=level;
            if(level.getEntity(binding.vessel()) instanceof KestrelEntity k){ship=k;target=level;break;}
        }
        if(target==null){fallback(p,"world unavailable");return;}
        if(ship==null){if(LaunchChunks.ready(p,target,binding.position()))fallback(p,"ship missing");return;}
        if(!ship.ownedBy(p)||NomadInterior.occupiedByOther(ship,p)){fallback(p,"ship unavailable or occupied");return;}
        if(!stationary(ship))return; // allow the unpiloted hull to finish braking, bounded by pending expiry
        Vec3 at=CabinTravel.aisle(ship);AABB box=p.getBoundingBox().move(at.subtract(p.position()));
        if(!LaunchChunks.ready(p,target,at))return;
        if(!target.getWorldBorder().isWithinBounds(box)||target.getBlockCollisions(p,box).iterator().hasNext()||target.containsAnyLiquid(box)
            ||NomadInterior.boxes(ship).stream().anyMatch(box::intersects)
            ||!target.getEntities(p,box,x->x instanceof net.minecraft.world.entity.LivingEntity&&!x.isSpectator()).isEmpty()){fallback(p,"blocked cabin");return;}
        if(!LaunchChunks.commitAllowed(p.getServer()))return;
        PENDING.remove(p.getUUID());CabinTravel.finish(p,CabinTravel.ship(p));AstroFlight.clear(p);
        p.teleportTo(target,at.x,at.y,at.z,ship.getYRot(),0);
        if(p.level()==target){
            if(ship.space())CabinTravel.restoreBunk(p,ship);
            // A valid bunk is the spawn even when the player's equipment was lost.
            // Exposure is handled normally, not by relocating the ship.
            p.setDeltaMovement(Vec3.ZERO);p.fallDistance=0;LaunchChunks.committed(p.getServer());
            p.sendSystemMessage(Component.literal("Respawned aboard "+ship.registration()+"."));
        }
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){PENDING.remove(e.getEntity().getUUID());}
    @SubscribeEvent public static void stop(net.minecraftforge.event.server.ServerStoppedEvent e){PENDING.clear();}
}
