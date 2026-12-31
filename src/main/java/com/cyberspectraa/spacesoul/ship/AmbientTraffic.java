package com.cyberspectraa.spacesoul.ship;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.AstroFlight;
import com.cyberspectraa.spacesoul.item.SoulEntities;
import com.cyberspectraa.spacesoul.npc.HumanPilot;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Natural, bounded traffic. Real entities persist in vanilla chunks, not per observer.
 * No chunk tickets or forced world generation. Planet-to-planet transit is a later slice. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID)
public final class AmbientTraffic extends SavedData {
    static final int MAX_TOTAL=64,MAX_PER_DIMENSION=4;
    static final int LANDED=0,SPOOL=1,CLIMB=2,TRANSIT=3,DESCEND=4,SPACE_PATROL=5,SHORE=6;
    private final Map<String,UUID> vessels=new HashMap<>();
    private static AmbientTraffic load(CompoundTag tag){
        AmbientTraffic data=new AmbientTraffic();
        for(Tag raw:tag.getList("Vessels",Tag.TAG_COMPOUND)){
            CompoundTag row=(CompoundTag)raw;if(row.hasUUID("Vessel"))data.vessels.put(row.getString("Key"),row.getUUID("Vessel"));
        }
        return data;
    }
    @Override public CompoundTag save(CompoundTag tag){
        ListTag rows=new ListTag();vessels.forEach((k,id)->{CompoundTag row=new CompoundTag();row.putString("Key",k);row.putUUID("Vessel",id);rows.add(row);});
        tag.put("Vessels",rows);return tag;
    }
    private static AmbientTraffic of(MinecraftServer server){
        return server.overworld().getDataStorage().computeIfAbsent(AmbientTraffic::load,AmbientTraffic::new,"spacesoul_ambient_traffic");
    }
    static boolean clear(KestrelEntity ship,ServerLevel level,AABB box){
        if(!FlareDeployment.loaded(level,box)||level.getBlockCollisions(ship,box).iterator().hasNext()||level.containsAnyLiquid(box))return false;
        return level.getEntities(ship,box.inflate(8,2,8),e->e.getBoundingBox().intersects(box)&&!e.isSpectator()&&e.getRootVehicle()!=ship&&(e instanceof LivingEntity||e instanceof KestrelEntity)).isEmpty();
    }
    static boolean pad(KestrelEntity ship,ServerLevel level,Vec3 at){
        AABB box=FlareDeployment.targetPad(ship,at.x,at.y,at.z);
        return FlareDeployment.loaded(level,box)&&FlareDeployment.supports(ship,level,at.x,at.y,at.z)&&clear(ship,level,box);
    }
    static Vec3 ground(ServerLevel level,double x,double z){
        int ix=(int)Math.floor(x),iz=(int)Math.floor(z);
        if(level.getChunkSource().getChunkNow(ix>>4,iz>>4)==null)return null;
        int y=level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,ix,iz);
        if(y<=level.getMinBuildHeight()+1||y+30>=level.getMaxBuildHeight())return null;
        return new Vec3(ix+.5,y,iz+.5);
    }
    /** Roam between persistent waypoints within the physical region, not a circle around a player. */
    static Vec3 spaceWaypoint(KestrelEntity ship,ServerLevel level,String key){
        int marker=key.indexOf("|region:");if(marker<0)return null;
        String[] fields=key.substring(marker+8).split(":");if(fields.length!=2)return null;
        double ax,az;
        try{ax=Long.parseLong(fields[0]);az=Long.parseLong(fields[1]);}catch(NumberFormatException e){return null;}
        Vec3 from=ship.position();
        for(int i=0;i<8;i++){
            double angle=level.random.nextDouble()*Math.PI*2,d=40+level.random.nextDouble()*80;
            Vec3 to=new Vec3(Math.max(ax-430,Math.min(ax+430,from.x+Math.cos(angle)*d)),Math.max(65,Math.min(190,from.y+level.random.nextDouble()*24-12)),Math.max(az-430,Math.min(az+430,from.z+Math.sin(angle)*d)));
            if(to.distanceToSqr(from)<24*24)continue;
            if(clear(ship,level,ship.getBoundingBox().inflate(2,1,2).expandTowards(to.subtract(from))))return to;
        }
        return null;
    }
    record Route(Vec3 pad,double altitude,float heading){}
    static Route next(KestrelEntity ship,ServerLevel level){
        float oldYaw=ship.getYRot();Vec3 at=ship.position();AABB originBounds=ship.getBoundingBox();
        int turn=(int)(level.random.nextInt(4));
        try{
            for(int distance:new int[]{96,128,64,48,32})for(int i=0;i<4;i++){
                float yaw=90*((i+turn)%4);double a=Math.toRadians(yaw);
                Vec3 target=ground(level,at.x-Math.sin(a)*distance,at.z+Math.cos(a)*distance);
                if(target==null)continue;
                ship.setYRot(yaw);ship.setBoundingBox(ship.makeBoundingBox());
                double altitude=Math.max(at.y,target.y)+20;
                if(altitude+8>=level.getMaxBuildHeight()||!pad(ship,level,target))continue;
                AABB landing=FlareDeployment.targetPad(ship,target.x,target.y,target.z).expandTowards(0,altitude-target.y,0);
                AABB overhead=ship.getBoundingBox().move(0,altitude-at.y,0).inflate(.5,0,.5).expandTowards(target.x-at.x,0,target.z-at.z);
                if(clear(ship,level,originBounds.inflate(.12,0,.12).expandTowards(0,altitude-at.y,0))&&clear(ship,level,landing)&&clear(ship,level,overhead))return new Route(target,altitude,yaw);
            }
            return null;
        }finally{ship.setYRot(oldYaw);ship.setBoundingBox(ship.makeBoundingBox());}
    }
    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        MinecraftServer server=e.getServer();if(server.getTickCount()%200!=0)return;
        var players=server.getPlayerList().getPlayers();if(players.isEmpty())return;
        AmbientTraffic data=of(server);if(data.vessels.size()>=MAX_TOTAL)return;
        // One observer considered per interval, independent of the number of clients.
        ServerPlayer p=players.get((server.getTickCount()/200)%players.size());
        ServerLevel level=p.serverLevel();
        if(!p.isAlive()||p.isSpectator()||!KestrelEntity.supported(level)||!level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING))return;
        String dimension=level.dimension().location().toString(),prefix=dimension+"|";
        boolean space=level.dimension().equals(com.cyberspectraa.spacesoul.space.SpaceTravel.SPACE);
        Vec3 anchor=space?AstroFlight.ambientAnchor(p):null;
        if(space&&anchor==null)return;
        long cx=(long)Math.floor(p.getX()/128),cz=(long)Math.floor(p.getZ()/128);
        String key=prefix+(space?"region:"+((long)anchor.x)+":"+((long)anchor.z):cx+":"+cz);
        if(data.vessels.containsKey(key)||data.vessels.keySet().stream().filter(k->k.startsWith(prefix)).count()>=MAX_PER_DIMENSION)return;
        boolean swift=level.random.nextBoolean();
        KestrelEntity ship=(swift?SoulEntities.SWIFT:SoulEntities.NOMAD).get().create(level);
        HumanPilot pilot=SoulEntities.HUMAN_PILOT.get().create(level);
        if(ship==null||pilot==null||!ship.ready())return;
        UUID shipId=UUID.nameUUIDFromBytes((level.getSeed()+"|"+key+"|ship").getBytes(StandardCharsets.UTF_8));
        UUID pilotId=UUID.nameUUIDFromBytes((level.getSeed()+"|"+key+"|pilot").getBytes(StandardCharsets.UTF_8));
        if(level.getEntity(shipId)!=null||level.getEntity(pilotId)!=null)return;
        ship.setUUID(shipId);pilot.setUUID(pilotId);
        Vec3 spawn=null,target=null;float heading=0;
        int turn=level.random.nextInt(4);
        for(int distance:new int[]{40,56,28}){
            for(int i=0;i<4;i++){
                float yaw=90*((i+turn)%4);double a=Math.toRadians(yaw);
                double x=p.getX()-Math.sin(a)*distance,z=p.getZ()+Math.cos(a)*distance;
                if(space){
                    Vec3 at=new Vec3(x,Math.max(anchor.y-70,Math.min(anchor.y+70,p.getY()+8)),z);
                    if(Math.abs(x-anchor.x)>450||Math.abs(z-anchor.z)>450)continue;
                    ship.moveTo(at.x,at.y,at.z,yaw,0);ship.setBoundingBox(ship.makeBoundingBox());
                    if(clear(ship,level,ship.getBoundingBox().inflate(20,8,20))){spawn=at;target=at;heading=yaw;break;}
                }else{
                    if((long)Math.floor(x/128)!=cx||(long)Math.floor(z/128)!=cz)continue;
                    Vec3 pad=ground(level,x,z);if(pad==null||Math.abs(pad.y-p.getY())>90)continue;
                    ship.moveTo(pad.x,pad.y,pad.z,yaw,0);ship.setBoundingBox(ship.makeBoundingBox());
                    if(!pad(ship,level,pad)||!clear(ship,level,FlareDeployment.pad(ship,pad.y).expandTowards(0,20,0)))continue;
                    spawn=pad.add(0,20,0);target=pad;heading=yaw;break;
                }
            }
            if(spawn!=null)break;
        }
        if(spawn==null)return;
        String[] names={"Avery","Morgan","Riley","Robin","Casey","Jamie","Alex","Taylor","Jordan","Sam"};
        String name=names[Math.floorMod(pilotId.hashCode(),names.length)];
        pilot.setCustomName(Component.literal(name));pilot.setCustomNameVisible(false);
        pilot.setNoAi(true);pilot.setPersistenceRequired();pilot.setSilent(true);pilot.rememberShip(shipId);
        ship.moveTo(spawn.x,spawn.y,spawn.z,heading,0);ship.configureAmbient(pilot,key,target,space);
        pilot.moveTo(spawn.x,spawn.y+ship.getPassengersRidingOffset(),spawn.z,heading,0);
        if(!level.addFreshEntity(ship)){return;}
        if(!level.addFreshEntity(pilot)||!pilot.startRiding(ship,true)){pilot.discard();ship.discard();return;}
        data.vessels.put(key,shipId);data.setDirty();
    }
    private AmbientTraffic(){}
}
