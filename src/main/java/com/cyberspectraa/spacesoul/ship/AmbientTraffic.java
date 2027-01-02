package com.cyberspectraa.spacesoul.ship;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.AstroFlight;
import com.cyberspectraa.spacesoul.space.*;
import com.cyberspectraa.spacesoul.space.CompressedSolLayout.Point;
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
 * No chunk tickets or forced world generation. Unobserved interplanetary travel uses saved journeys. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID)
public final class AmbientTraffic extends SavedData {
    static final int MAX_TOTAL=64,MAX_PER_DIMENSION=4;
    static final int LANDED=0,SPOOL=1,CLIMB=2,TRANSIT=3,DESCEND=4,SPACE_PATROL=5,SHORE=6,DEPART=7;
    private final Map<String,UUID> vessels=new HashMap<>();
    private final Map<UUID,CompoundTag> journeys=new HashMap<>();
    private int resumeCursor;
    private static final int SOL_SEEDS=4;
    private static final String SOL=CompressedSol.DIMENSION.location().toString();
    private static AmbientTraffic load(CompoundTag tag){
        AmbientTraffic data=new AmbientTraffic();
        for(Tag raw:tag.getList("Vessels",Tag.TAG_COMPOUND)){
            CompoundTag row=(CompoundTag)raw;if(row.hasUUID("Vessel"))data.vessels.put(row.getString("Key"),row.getUUID("Vessel"));
        }
        for(Tag raw:tag.getList("Journeys",Tag.TAG_COMPOUND)){
            CompoundTag row=(CompoundTag)raw;if(row.hasUUID("Vessel")&&data.journeys.size()<MAX_TOTAL)data.journeys.put(row.getUUID("Vessel"),row);
        }
        return data;
    }
    @Override public CompoundTag save(CompoundTag tag){
        ListTag rows=new ListTag();vessels.forEach((k,id)->{CompoundTag row=new CompoundTag();row.putString("Key",k);row.putUUID("Vessel",id);rows.add(row);});
        tag.put("Vessels",rows);ListTag routes=new ListTag();for(var row:journeys.values())routes.add(row.copy());tag.put("Journeys",routes);return tag;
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
    record Arrival(Vec3 start,Vec3 pad,float heading){}
    /** No pop-in at the observer's feet: enter from above the atmosphere and
     * choose a distant loaded pad, with a clear horizontal ingress corridor. */
    private static Arrival arrival(KestrelEntity ship,ServerLevel level,ServerPlayer observer){
        double sky=AmbientJourneyPolicy.atmosphere(level.getMaxBuildHeight());
        int turn=level.random.nextInt(4);
        for(int distance:new int[]{160,128,112,96})for(int i=0;i<4;i++){
            float yaw=90*((turn+i)%4);double a=Math.toRadians(yaw);
            Vec3 pad=ground(level,observer.getX()-Math.sin(a)*distance,observer.getZ()+Math.cos(a)*distance);
            if(pad==null||Math.abs(pad.y-observer.getY())>110)continue;
            ship.moveTo(pad.x,pad.y,pad.z,yaw,0);ship.setOnGround(false);ship.setBoundingBox(ship.makeBoundingBox());
            if(!pad(ship,level,pad)||!clear(ship,level,FlareDeployment.targetPad(ship,pad.x,pad.y,pad.z).expandTowards(0,sky-pad.y,0)))continue;
            for(int approach:new int[]{72,48,32}){
                Vec3 start=new Vec3(pad.x+Math.sin(a)*approach,sky,pad.z-Math.cos(a)*approach);
                if(start.subtract(observer.position()).horizontalDistanceSqr()<80*80)continue;
                ship.moveTo(start.x,start.y,start.z,yaw,0);ship.setBoundingBox(ship.makeBoundingBox());
                if(clear(ship,level,ship.getBoundingBox().inflate(.5,0,.5).expandTowards(pad.x-start.x,0,pad.z-start.z)))return new Arrival(start,pad,yaw);
            }
        }
        return null;
    }
    static boolean departureClear(KestrelEntity ship,ServerLevel level){
        double dy=AmbientJourneyPolicy.atmosphere(level.getMaxBuildHeight())-ship.getY();
        return dy>=0&&clear(ship,level,FlareDeployment.targetPad(ship,ship.getX(),ship.getY(),ship.getZ()).expandTowards(0,dy,0));
    }
    /** Transfer the existing identities to a durable offscreen journey, never a fresh NPC. */
    static boolean depart(KestrelEntity ship,HumanPilot pilot,ServerLevel source){
        if(ship.getFirstPassenger()!=pilot||!pilot.remembers(ship.getUUID())||ship.getY()+.05<AmbientJourneyPolicy.atmosphere(source.getMaxBuildHeight()))return false;
        var server=source.getServer();AmbientTraffic data=of(server);
        int epoch=ship.ambientEpoch()+1;String current=source.dimension().location().toString();
        List<String> worlds=new ArrayList<>();
        for(ServerLevel world:server.getAllLevels())if(KestrelEntity.supported(world)&&!com.cyberspectraa.spacesoul.space.CompressedSol.vacuum(world))worlds.add(world.dimension().location().toString());
        String destination=AmbientJourneyPolicy.destination(ship.getUUID(),epoch,current,worlds);if(destination==null)return false;
        String origin=body(source);
        var startBody=CompressedSolLayout.body(origin);
        var target=world(server,destination);
        if(startBody==null||target==null)return false;
        List<Point> path=SolJourneyPolicy.route(body(target),CompressedSolLayout.arrival(startBody,ship.getUUID().hashCode()+epoch));
        if(path.isEmpty())return false;
        CompoundTag row=new CompoundTag(),hull=ship.saveWithoutId(new CompoundTag()),person=pilot.saveWithoutId(new CompoundTag());
        hull.remove("Passengers");hull.putInt("AmbientEpoch",epoch);person.putInt("JourneyEpoch",epoch);
        row.putUUID("Vessel",ship.getUUID());row.putUUID("PilotId",pilot.getUUID());row.putBoolean("Swift",ship.swift());
        row.putInt("Epoch",epoch);row.put("Ship",hull);row.put("Pilot",person);
        beginSol(row,destination,path,server.overworld().getGameTime());
        data.journeys.put(ship.getUUID(),row);data.setDirty();
        pilot.stopRiding();pilot.discard();ship.discard();return true;
    }
    /** Reject stale chunk copies after a completed journey; no second population. */
    @SubscribeEvent public static void join(net.minecraftforge.event.entity.EntityJoinLevelEvent event){
        if(!(event.getLevel() instanceof ServerLevel level))return;
        UUID id;int epoch;
        if(event.getEntity() instanceof KestrelEntity ship&&ship.ambient()){id=ship.getUUID();epoch=ship.ambientEpoch();}
        else if(event.getEntity() instanceof HumanPilot pilot&&pilot.rememberedShip()!=null){id=pilot.rememberedShip();epoch=pilot.journeyEpoch();}
        else return;
        CompoundTag row=of(level.getServer()).journeys.get(id);
        if(row!=null&&!AmbientJourneyPolicy.current(level.dimension().location().toString(),epoch,row.getString("World"),row.getInt("Epoch"),row.getBoolean("Transit")))event.setCanceled(true);
    }
    private boolean resume(MinecraftServer server){
        long now=server.overworld().getGameTime();
        List<CompoundTag> pending=new ArrayList<>(journeys.values());
        for(int i=0;i<pending.size();i++){
            CompoundTag row=pending.get(Math.floorMod(resumeCursor+i,pending.size()));
            if(row.getBoolean("SolRoute")||!row.getBoolean("Transit")||now<row.getLong("ArriveAt"))continue;
            ServerLevel target=null;
            for(ServerLevel level:server.getAllLevels())if(level.dimension().location().toString().equals(row.getString("World"))){target=level;break;}
            if(target==null||target.players().isEmpty())continue;
            boolean duplicate=false;
            for(ServerLevel level:server.getAllLevels())if(level.getEntity(row.getUUID("Vessel"))!=null||level.getEntity(row.getUUID("PilotId"))!=null){duplicate=true;break;}
            if(duplicate)continue;
            KestrelEntity ship=(row.getBoolean("Swift")?SoulEntities.SWIFT:SoulEntities.NOMAD).get().create(target);
            HumanPilot pilot=SoulEntities.HUMAN_PILOT.get().create(target);
            if(ship==null||pilot==null)continue;
            ship.load(row.getCompound("Ship").copy());pilot.load(row.getCompound("Pilot").copy());
            ServerPlayer observer=target.players().get(target.random.nextInt(target.players().size()));
            if(!observer.isAlive()||observer.isSpectator())continue;
            resumeCursor=Math.floorMod(resumeCursor+i+1,pending.size());
            Arrival approach=arrival(ship,target,observer);if(approach==null)return false;
            ship.prepareAmbientArrival(approach);
            pilot.setNoAi(true);pilot.getNavigation().stop();pilot.setDeltaMovement(Vec3.ZERO);
            pilot.moveTo(ship.getX(),ship.getY()+ship.getPassengersRidingOffset(),ship.getZ(),ship.getYRot(),0);
            row.putBoolean("Transit",false);setDirty();
            if(target.addFreshEntity(ship)&&target.addFreshEntity(pilot)&&pilot.startRiding(ship,true))return true;
            pilot.discard();ship.discard();row.putBoolean("Transit",true);setDirty();
            return false;
        }
        return false;
    }
    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        MinecraftServer server=e.getServer();
        if(server.getTickCount()%10!=0)return;
        var players=server.getPlayerList().getPlayers();if(players.isEmpty())return;
        AmbientTraffic data=of(server);data.tickSol(server);
        if(server.getTickCount()%200!=0)return;
        if(data.resume(server)||data.vessels.size()>=MAX_TOTAL)return;
        // One observer considered per interval, independent of the number of clients.
        ServerPlayer p=players.get((server.getTickCount()/200)%players.size());
        ServerLevel level=p.serverLevel();
        if(CompressedSol.is(level)){if(p.isAlive()&&!p.isSpectator()&&level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING))data.seedSol(server,level);return;}
        if(DeepSpace.is(level))return;
        if(!p.isAlive()||p.isSpectator()||!KestrelEntity.supported(level)||!level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING))return;
        String dimension=level.dimension().location().toString(),prefix=dimension+"|";
        boolean space=level.dimension().equals(com.cyberspectraa.spacesoul.space.SpaceTravel.SPACE);
        Vec3 anchor=space?AstroFlight.ambientAnchor(p):null;
        if(space&&anchor==null)return;
        long cx=(long)Math.floor(p.getX()/512),cz=(long)Math.floor(p.getZ()/512);
        String key=prefix+(space?"region:"+((long)anchor.x)+":"+((long)anchor.z):cx+":"+cz);
        if(data.vessels.containsKey(key)||data.vessels.keySet().stream().filter(k->k.startsWith(prefix)).count()>=MAX_PER_DIMENSION)return;
        if(!space&&!level.getEntitiesOfClass(KestrelEntity.class,p.getBoundingBox().inflate(192,400,192),KestrelEntity::ambient).isEmpty())return;
        boolean swift=level.random.nextBoolean();
        KestrelEntity ship=(swift?SoulEntities.SWIFT:SoulEntities.NOMAD).get().create(level);
        HumanPilot pilot=SoulEntities.HUMAN_PILOT.get().create(level);
        if(ship==null||pilot==null||!ship.ready())return;
        UUID shipId=UUID.nameUUIDFromBytes((level.getSeed()+"|"+key+"|ship").getBytes(StandardCharsets.UTF_8));
        UUID pilotId=UUID.nameUUIDFromBytes((level.getSeed()+"|"+key+"|pilot").getBytes(StandardCharsets.UTF_8));
        if(level.getEntity(shipId)!=null||level.getEntity(pilotId)!=null)return;
        ship.setUUID(shipId);pilot.setUUID(pilotId);
        Vec3 spawn=null,target=null;float heading=0;
        if(!space){
            Arrival route=arrival(ship,level,p);
            if(route!=null){spawn=route.start();target=route.pad();heading=route.heading();}
        }else{
            int turn=level.random.nextInt(4);
            for(int distance:new int[]{56,40,28}){
                for(int i=0;i<4;i++){
                    float yaw=90*((i+turn)%4);double a=Math.toRadians(yaw);
                    double x=p.getX()-Math.sin(a)*distance,z=p.getZ()+Math.cos(a)*distance;
                    Vec3 at=new Vec3(x,Math.max(anchor.y-70,Math.min(anchor.y+70,p.getY()+8)),z);
                    if(Math.abs(x-anchor.x)>450||Math.abs(z-anchor.z)>450)continue;
                    ship.moveTo(at.x,at.y,at.z,yaw,0);ship.setBoundingBox(ship.makeBoundingBox());
                    if(clear(ship,level,ship.getBoundingBox().inflate(20,8,20))){spawn=at;target=at;heading=yaw;break;}
                }
                if(spawn!=null)break;
            }
        }
        if(spawn==null)return;
        String[] names={"Avery","Morgan","Riley","Robin","Casey","Jamie","Alex","Taylor","Jordan","Sam"};
        String name=names[Math.floorMod(pilotId.hashCode(),names.length)];
        pilot.setCustomName(Component.literal(name));pilot.setCustomNameVisible(false);
        pilot.setNoAi(true);pilot.setPersistenceRequired();pilot.setSilent(true);pilot.rememberShip(shipId);
        ship.moveTo(spawn.x,spawn.y,spawn.z,heading,0);ship.configureAmbient(pilot,key,target,space);if(!space)ship.prepareAmbientArrival(new Arrival(spawn,target,heading));
        pilot.moveTo(spawn.x,spawn.y+ship.getPassengersRidingOffset(),spawn.z,heading,0);
        if(!level.addFreshEntity(ship)){return;}
        if(!level.addFreshEntity(pilot)||!pilot.startRiding(ship,true)){pilot.discard();ship.discard();return;}
        data.vessels.put(key,shipId);data.setDirty();
    }
    private static ServerLevel world(MinecraftServer server,String id){
        for(ServerLevel level:server.getAllLevels())if(level.dimension().location().toString().equals(id))return level;
        return null;
    }
    private static String body(ServerLevel level){
        if(level==null)return "";
        if(level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD))return "earth";
        var surface=PlanetSurfaces.of(level.dimension());return surface==null?"":surface.id;
    }
    private static List<Point> path(CompoundTag row){
        List<Point> points=new ArrayList<>();
        for(Tag raw:row.getList("Path",Tag.TAG_COMPOUND)){
            CompoundTag point=(CompoundTag)raw;
            points.add(new Point(point.getDouble("X"),point.getDouble("Y"),point.getDouble("Z")));
            if(points.size()>4)return List.of();
        }
        return points;
    }
    private static void beginSol(CompoundTag row,String destination,List<Point> points,long now){
        ListTag list=new ListTag();
        for(Point point:points){CompoundTag tag=new CompoundTag();tag.putDouble("X",point.x());tag.putDouble("Y",point.y());tag.putDouble("Z",point.z());list.add(tag);}
        row.put("Path",list);row.putDouble("Progress",0);row.putLong("UpdatedAt",now);
        row.putString("Destination",destination);row.putString("World",SOL);row.putBoolean("SolRoute",true);row.putBoolean("Transit",true);
        row.remove("Unloaded");row.remove("ArriveAt");row.remove("MissingSince");row.remove("SolVisited");
    }
    private static double nearby(ServerLevel level,Vec3 at){
        double best=Double.POSITIVE_INFINITY;
        for(ServerPlayer p:level.players())if(p.isAlive()&&!p.isSpectator())best=Math.min(best,p.position().distanceToSqr(at));
        return best;
    }
    private static void snapshot(CompoundTag row,KestrelEntity ship,HumanPilot pilot){
        int epoch=row.getInt("Epoch");
        CompoundTag hull=ship.saveWithoutId(new CompoundTag()),person=pilot.saveWithoutId(new CompoundTag());
        hull.remove("Passengers");hull.putInt("AmbientEpoch",epoch);person.putInt("JourneyEpoch",epoch);
        row.put("Ship",hull);row.put("Pilot",person);
    }
    /** Retire one live representation before its next chunk is unloaded. */
    private void suspend(CompoundTag row,KestrelEntity ship,HumanPilot pilot,long now){
        row.putInt("Epoch",row.getInt("Epoch")+1);snapshot(row,ship,pilot);
        row.putBoolean("Transit",true);row.putLong("UpdatedAt",now);row.remove("Unloaded");setDirty();
        pilot.stopRiding();pilot.discard();ship.discard();
    }
    private void complete(CompoundTag row,long now){
        row.putBoolean("SolRoute",false);row.putBoolean("Transit",true);
        row.putString("World",row.getString("Destination"));row.putLong("ArriveAt",now);
        row.remove("Path");row.remove("Progress");row.remove("Unloaded");row.remove("MissingSince");row.putBoolean("SolVisited",true);setDirty();
    }
    /** Loaded route entity is authoritative while present; no observer controls its destination. */
    static boolean flySol(KestrelEntity ship,HumanPilot pilot,ServerLevel level){
        AmbientTraffic data=of(level.getServer());
        CompoundTag row=data.journeys.get(ship.getUUID());
        if(row==null||!row.getBoolean("SolRoute")||row.getBoolean("Transit")||row.getInt("Epoch")!=ship.ambientEpoch())return false;
        List<Point> points=path(row);
        if(!SolJourneyPolicy.valid(points)){ship.setDeltaMovement(Vec3.ZERO);return true;}
        long now=level.getServer().overworld().getGameTime();
        double progress=SolJourneyPolicy.cleanProgress(points,row.getDouble("Progress"));
        // A saved route checkpoint can be a little older than the chunk position.
        // Align the next segment to the actual ship, and refuse a non-local sweep.
        double next=SolJourneyPolicy.advance(points,progress,SolJourneyPolicy.speed(ship.swift()));
        Vec3 to=CompressedSol.vec(SolJourneyPolicy.at(points,next)),from=ship.position();
        if(SolJourneyPolicy.finished(points,progress)){
            data.suspend(row,ship,pilot,now);data.complete(row,now);return true;
        }
        Vec3 delta=to.subtract(from);
        if(!SolJourneyPolicy.near(nearby(level,from))||!level.isPositionEntityTicking(BlockPos.containing(to))||!FlareDeployment.loaded(level,ship.getBoundingBox().inflate(1).expandTowards(delta))){
            data.suspend(row,ship,pilot,now);return true;
        }
        if(delta.length()>SolJourneyPolicy.speed(ship.swift())+.1||!CompressedSol.clear(from,to)){
            ship.setDeltaMovement(Vec3.ZERO);
            // Do not teleport a live hull to a stale checkpoint.
            List<Point> repair=SolJourneyPolicy.route(body(world(level.getServer(),row.getString("Destination"))),CompressedSol.point(from));
            if(!repair.isEmpty()){
                beginSol(row,row.getString("Destination"),repair,now);row.putBoolean("Transit",false);snapshot(row,ship,pilot);data.setDirty();
            }
            return true;
        }
        if(ship.stepSol(level,delta)){
            row.putDouble("Progress",next);row.putLong("UpdatedAt",now);
            if(ship.tickCount%20==0||SolJourneyPolicy.finished(points,next)){snapshot(row,ship,pilot);data.setDirty();}
        }
        return true;
    }
    /** If vanilla unloads a route before the boundary tick, retain the last
     * saved checkpoint. Epoch rollover rejects old chunk copies on return. */
    @SubscribeEvent public static void unloaded(net.minecraftforge.event.entity.EntityLeaveLevelEvent e){
        if(!(e.getLevel() instanceof ServerLevel level)||!(e.getEntity() instanceof KestrelEntity ship)||!ship.ambient())return;
        var data=of(level.getServer());var row=data.journeys.get(ship.getUUID());
        if(row==null||!row.getBoolean("SolRoute")||row.getBoolean("Transit")||row.getInt("Epoch")!=ship.ambientEpoch())return;
        if(ship.getRemovalReason()==Entity.RemovalReason.UNLOADED_TO_CHUNK){row.putBoolean("Unloaded",true);data.setDirty();}
        else if(ship.getRemovalReason()==Entity.RemovalReason.KILLED||ship.getRemovalReason()==Entity.RemovalReason.DISCARDED){row.putBoolean("SolRoute",false);data.setDirty();}
    }
    @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST) public static void pilotDeath(net.minecraftforge.event.entity.living.LivingDeathEvent e){
        if(e.isCanceled()||!(e.getEntity() instanceof HumanPilot pilot)||!(pilot.level() instanceof ServerLevel level)||pilot.rememberedShip()==null)return;
        var data=of(level.getServer());var row=data.journeys.get(pilot.rememberedShip());
        if(row!=null&&row.getBoolean("SolRoute")&&row.getInt("Epoch")==pilot.journeyEpoch()&&!row.getBoolean("Transit")){
            row.putBoolean("SolRoute",false);data.setDirty();
        }
    }
    private void tickSol(MinecraftServer server){
        ServerLevel sol=server.getLevel(CompressedSol.DIMENSION);if(sol==null)return;
        long now=server.overworld().getGameTime();
        boolean spawned=false;
        for(CompoundTag row:journeys.values()){
            if(!row.getBoolean("SolRoute")){
                // An unobserved destination gets a simulated layover, not a
                // force-loaded landing. A real surface arrival remains preferred.
                if(row.getBoolean("Transit")&&row.getBoolean("SolVisited")){
                    ServerLevel visited=world(server,row.getString("World"));
                    if(visited!=null&&visited.players().stream().noneMatch(p->p.isAlive()&&!p.isSpectator())&&
                        now-row.getLong("ArriveAt")>=SolJourneyPolicy.layover(row.getUUID("Vessel"),row.getInt("Epoch"))){
                        continueFromVisit(server,row,visited,now);
                    }
                }
                continue;
            }
            List<Point> points=path(row);if(!SolJourneyPolicy.valid(points))continue;
            UUID id=row.getUUID("Vessel"),pid=row.getUUID("PilotId");
            if(!row.getBoolean("Transit")){
                Entity hull=sol.getEntity(id),person=sol.getEntity(pid);
                if(hull instanceof KestrelEntity ship&&person instanceof HumanPilot pilot&&ship.getFirstPassenger()==pilot&&pilot.isAlive()&&ship.ambientEpoch()==row.getInt("Epoch")){
                    row.remove("MissingSince");row.remove("Unloaded");
                    if(!SolJourneyPolicy.near(nearby(sol,ship.position()))||!sol.isPositionEntityTicking(ship.blockPosition())){
                        suspend(row,ship,pilot,now);
                    }
                    continue;
                }
                if(hull!=null||person!=null)continue; // never replace half a live pair
                boolean elsewhere=false;
                for(ServerLevel level:server.getAllLevels())if(level!=sol&&(level.getEntity(id)!=null||level.getEntity(pid)!=null)){elsewhere=true;break;}
                if(elsewhere)continue;
                if(!row.contains("MissingSince")){row.putLong("MissingSince",now);setDirty();}
                // Give vanilla time to restore saved entities before retiring the old epoch.
                if(!row.getBoolean("Unloaded")&&now-row.getLong("MissingSince")<200)continue;
                row.putInt("Epoch",row.getInt("Epoch")+1);
                row.getCompound("Ship").putInt("AmbientEpoch",row.getInt("Epoch"));row.getCompound("Pilot").putInt("JourneyEpoch",row.getInt("Epoch"));
                row.putBoolean("Transit",true);row.remove("Unloaded");row.remove("MissingSince");row.putLong("UpdatedAt",now);setDirty();
            }
            double progress=SolJourneyPolicy.offscreen(points,row.getDouble("Progress"),now-row.getLong("UpdatedAt"),row.getBoolean("Swift"));
            row.putDouble("Progress",progress);row.putLong("UpdatedAt",now);setDirty();
            if(SolJourneyPolicy.finished(points,progress)){complete(row,now);continue;}
            Vec3 at=CompressedSol.vec(SolJourneyPolicy.at(points,progress));
            if(spawned||!SolJourneyPolicy.materialize(nearby(sol,at)))continue;
            if(!sol.isPositionEntityTicking(BlockPos.containing(at))||sol.getChunkSource().getChunkNow(((int)Math.floor(at.x))>>4,((int)Math.floor(at.z))>>4)==null)continue;
            boolean duplicate=false;
            for(ServerLevel level:server.getAllLevels())if(level.getEntity(id)!=null||level.getEntity(pid)!=null){duplicate=true;break;}
            if(duplicate)continue;
            KestrelEntity ship=(row.getBoolean("Swift")?SoulEntities.SWIFT:SoulEntities.NOMAD).get().create(sol);
            HumanPilot pilot=SoulEntities.HUMAN_PILOT.get().create(sol);if(ship==null||pilot==null)continue;
            ship.load(row.getCompound("Ship").copy());pilot.load(row.getCompound("Pilot").copy());
            Vec3 toward=CompressedSol.vec(SolJourneyPolicy.at(points,SolJourneyPolicy.advance(points,progress,1))).subtract(at);
            float yaw=toward.horizontalDistanceSqr()>.00001?(float)Math.toDegrees(Math.atan2(-toward.x,toward.z)):ship.getYRot();
            ship.prepareSol(at,yaw);
            if(!clear(ship,sol,ship.getBoundingBox().inflate(2,1,2)))continue;
            Vec3 ahead=CompressedSol.vec(SolJourneyPolicy.at(points,SolJourneyPolicy.advance(points,progress,SolJourneyPolicy.speed(ship.swift())*4)));
            if(!sol.isPositionEntityTicking(BlockPos.containing(ahead))||!FlareDeployment.loaded(sol,ship.getBoundingBox().inflate(1).expandTowards(ahead.subtract(at))))continue;
            pilot.setNoAi(true);pilot.getNavigation().stop();pilot.setDeltaMovement(Vec3.ZERO);
            pilot.moveTo(at.x,at.y+ship.getPassengersRidingOffset(),at.z,yaw,0);
            row.putBoolean("Transit",false);row.remove("Unloaded");setDirty();
            if(sol.addFreshEntity(ship)&&sol.addFreshEntity(pilot)&&pilot.startRiding(ship,true)){spawned=true;snapshot(row,ship,pilot);continue;}
            row.putBoolean("Transit",true);pilot.discard();ship.discard();setDirty();
        }
    }
    private void continueFromVisit(MinecraftServer server,CompoundTag row,ServerLevel visited,long now){
        for(ServerLevel level:server.getAllLevels())if(level.getEntity(row.getUUID("Vessel"))!=null||level.getEntity(row.getUUID("PilotId"))!=null)return;
        var origin=CompressedSolLayout.body(body(visited));if(origin==null)return;
        List<String> choices=new ArrayList<>();
        for(ServerLevel level:server.getAllLevels())if(KestrelEntity.supported(level)&&!CompressedSol.vacuum(level)&&CompressedSolLayout.body(body(level))!=null)choices.add(level.dimension().location().toString());
        int epoch=row.getInt("Epoch")+1;
        String destination=AmbientJourneyPolicy.destination(row.getUUID("Vessel"),epoch,visited.dimension().location().toString(),choices);
        if(destination==null)return;
        List<Point> points=SolJourneyPolicy.route(body(world(server,destination)),CompressedSolLayout.arrival(origin,row.getUUID("Vessel").hashCode()+epoch));
        if(points.isEmpty())return;
        row.putInt("Epoch",epoch);row.getCompound("Ship").putInt("AmbientEpoch",epoch);row.getCompound("Pilot").putInt("JourneyEpoch",epoch);
        beginSol(row,destination,points,now);setDirty();
    }
    /** Four independent initial survey routes, not a ship spawned at the observer. */
    private void seedSol(MinecraftServer server,ServerLevel sol){
        String[] origins={"earth","mars","europa","titan"};
        for(int i=0;i<SOL_SEEDS;i++){
            String key=SOL+"|survey:"+i;if(vessels.containsKey(key))continue;
            UUID id=UUID.nameUUIDFromBytes((sol.getSeed()+"|"+key+"|ship").getBytes(StandardCharsets.UTF_8));
            UUID pid=UUID.nameUUIDFromBytes((sol.getSeed()+"|"+key+"|pilot").getBytes(StandardCharsets.UTF_8));
            boolean swift=i%2==0;var ship=(swift?SoulEntities.SWIFT:SoulEntities.NOMAD).get().create(sol);
            var pilot=SoulEntities.HUMAN_PILOT.get().create(sol);if(ship==null||pilot==null||!ship.ready())return;
            ship.setUUID(id);pilot.setUUID(pid);pilot.rememberShip(id);pilot.setPersistenceRequired();pilot.setSilent(true);pilot.setNoAi(true);
            pilot.setCustomName(Component.literal(new String[]{"Avery","Morgan","Riley","Casey"}[i]));pilot.setCustomNameVisible(false);
            var origin=CompressedSolLayout.body(origins[i]);Point start=CompressedSolLayout.arrival(origin,id.hashCode());
            // Initial survey lanes span several systems; later
            // surface departures choose independently from all solid worlds.
            String destId=new String[]{"mars","earth","titan","moon"}[i];
            ServerLevel dest=server.getLevel(PlanetSurfaces.named(destId).dimension);if(dest==null)return;
            List<Point> points=SolJourneyPolicy.route(destId,start);if(points.isEmpty())return;
            Vec3 at=CompressedSol.vec(start);ship.moveTo(at.x,at.y,at.z,0,0);ship.configureAmbient(pilot,key,at,true);ship.prepareSol(at,0);
            pilot.moveTo(at.x,at.y+ship.getPassengersRidingOffset(),at.z,0,0);
            CompoundTag row=new CompoundTag();row.putUUID("Vessel",id);row.putUUID("PilotId",pid);row.putBoolean("Swift",swift);row.putInt("Epoch",0);
            snapshot(row,ship,pilot);beginSol(row,dest.dimension().location().toString(),points,server.overworld().getGameTime());
            journeys.put(id,row);vessels.put(key,id);setDirty();return;
        }
    }
    static int status(net.minecraft.commands.CommandSourceStack source){
        var server=source.getServer();var data=of(server);long now=server.overworld().getGameTime();
        long sol=data.journeys.values().stream().filter(row->row.getBoolean("SolRoute")).count();
        long transit=data.journeys.values().stream().filter(row->row.getBoolean("Transit")).count();
        source.sendSuccess(()->Component.literal("Natural traffic: "+data.vessels.size()+" persistent vessel identities; "+sol+" Sol routes; "+transit+" offscreen journeys."),false);
        int shown=0;
        for(var row:data.journeys.values().stream().sorted(Comparator.comparing(t->t.getUUID("Vessel").toString())).toList()){
            if(!row.getBoolean("Transit")&&!row.getBoolean("SolRoute"))continue;
            if(shown++>=12){source.sendSuccess(()->Component.literal("Further journeys omitted."),false);break;}
            String ship=row.getBoolean("Swift")?"Swift":"Nomad",id=row.getUUID("Vessel").toString().substring(0,8);
            String line;
            if(row.getBoolean("SolRoute")){
                List<Point> points=path(row);
                if(!SolJourneyPolicy.valid(points))continue;
                double progress=SolJourneyPolicy.cleanProgress(points,row.getDouble("Progress"));
                Point at=SolJourneyPolicy.at(points,progress);
                long seconds=Math.max(0,(long)Math.ceil((SolJourneyPolicy.length(points)-progress)/SolJourneyPolicy.speed(row.getBoolean("Swift"))/20));
                line=String.format(Locale.ROOT,"%s %s -> %s / %s / %.0f %.0f %.0f / %ds at cruise",ship,id,row.getString("Destination"),row.getBoolean("Transit")?"offscreen":"loaded",at.x(),at.y(),at.z(),seconds);
            }else{
                long seconds=Math.max(0,(row.getLong("ArriveAt")-now+19)/20);
                line=ship+" "+id+" -> "+row.getString("World")+(seconds>0?" / "+seconds+"s transit":" / awaiting safe loaded surface arrival");
            }
            final String message=line;source.sendSuccess(()->Component.literal(message),false);
        }
        return (int)Math.min(MAX_TOTAL,sol+transit);
    }
    private AmbientTraffic(){}
}
