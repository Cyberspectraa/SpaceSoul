package com.cyberspectraa.spacesoul.ship;

import com.cyberspectraa.spacesoul.item.SoulEntities;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import com.cyberspectraa.spacesoul.npc.HumanPilot;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import java.util.*;

/** Explicitly temporary, owner-scoped NPC test craft. No fake player or microphone. */
public final class TestPilot {
    public static final String NAME="NPC-TestPilot",SHIP_TAG="ss_test_ship",PILOT_TAG="ss_test_pilot";
    private static final UUID CONSOLE=new UUID(0,0);
    private static final Map<UUID,UUID> ships=new HashMap<>();
    private static final Set<UUID> retired=new HashSet<>();
    static UUID owner(CommandSourceStack s){return s.getEntity() instanceof ServerPlayer p?p.getUUID():CONSOLE;}
    public static KestrelEntity find(MinecraftServer server,UUID owner){
        UUID id=ships.get(owner);
        if(id==null)return null;
        for(ServerLevel level:server.getAllLevels())if(level.getEntity(id) instanceof KestrelEntity ship&&ship.testPilot()&&!ship.isRemoved())return ship;
        return null;
    }
    static boolean claim(KestrelEntity ship,UUID owner){
        if(retired.contains(ship.getUUID()))return false;
        UUID id=ships.putIfAbsent(owner,ship.getUUID());
        return id==null||id.equals(ship.getUUID());
    }
    public static boolean ownerOnline(MinecraftServer server,UUID owner){return owner.equals(CONSOLE)||server.getPlayerList().getPlayer(owner)!=null;}
    public static void forget(KestrelEntity ship,UUID owner){ships.remove(owner,ship.getUUID());}
    public static boolean available(MinecraftServer server,UUID owner){
        var ship=find(server,owner);
        return ship!=null&&ship.getFirstPassenger() instanceof HumanPilot v&&v.isAlive();
    }
    public static int summon(CommandSourceStack source){
        UUID owner=owner(source);var server=source.getServer();var level=source.getLevel();
        if(!KestrelEntity.supported(level)){source.sendFailure(Component.literal("Use a solid planet or space."));return 0;}
        if(ships.containsKey(owner)){
            if(find(server,owner)!=null){source.sendFailure(Component.literal("Test pilot already exists. Use /nomadcomms remove first."));return 0;}
            source.sendFailure(Component.literal("Test pilot is in an unloaded area. Use /nomadcomms remove before summoning another."));return 0;
        }
        var ship=SoulEntities.NOMAD.get().create(level);
        HumanPilot pilot=SoulEntities.HUMAN_PILOT.get().create(level);
        if(ship==null||pilot==null)return 0;
        Vec3 origin=source.getPosition(),home=null;float yaw=0;
        boolean space=ship.space();
        // Try nearby directions without loading new chunks or overwriting terrain.
        for(int distance:new int[]{18,24,30}){
            for(int[] dir:new int[][]{{1,0},{0,1},{-1,0},{0,-1}}){
                double x=origin.x+dir[0]*distance,z=origin.z+dir[1]*distance;
                if(!level.hasChunkAt(BlockPos.containing(x,origin.y,z)))continue;
                double y=space?origin.y+3:Math.min(level.getMaxBuildHeight()+5,Math.max(origin.y+3,level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(int)Math.floor(x),(int)Math.floor(z))+8));
                ship.moveTo(x,y,z,yaw,0);
                var bounds=ship.getBoundingBox().inflate(4,2,4);boolean loaded=true;
                for(double cx:new double[]{bounds.minX,bounds.maxX})for(double cz:new double[]{bounds.minZ,bounds.maxZ}){
                    var at=BlockPos.containing(cx,y,cz);
                    if(!level.hasChunkAt(at)||!level.getWorldBorder().isWithinBounds(at))loaded=false;
                }
                if(loaded&&(!com.cyberspectraa.spacesoul.space.CompressedSol.is(level)||com.cyberspectraa.spacesoul.space.CompressedSol.clear(ship.position(),ship.position()))&&level.noCollision(ship,bounds)&&level.getEntitiesOfClass(KestrelEntity.class,bounds).isEmpty()){home=ship.position();break;}
            }
            if(home!=null)break;
        }
        if(home==null){source.sendFailure(Component.literal("No clear loaded space for the test pilot. Move to an open area."));return 0;}
        ship.configureTestPilot(owner,home);ship.addTag(SHIP_TAG);
        pilot.setNoAi(true);pilot.setInvulnerable(true);pilot.setSilent(true);pilot.setPersistenceRequired();
        pilot.setCustomName(Component.literal("Nomad Test Pilot"));pilot.setCustomNameVisible(false);pilot.addTag(PILOT_TAG);
        pilot.moveTo(home.x,home.y+ship.getPassengersRidingOffset(),home.z,yaw,0);
        if(!level.addFreshEntity(ship)){source.sendFailure(Component.literal("Test ship could not spawn."));return 0;}
        if(!level.addFreshEntity(pilot)||!pilot.startRiding(ship,true)){pilot.discard();ship.discard();source.sendFailure(Component.literal("Test pilot could not board."));return 0;}
        ships.put(owner,ship.getUUID());
        source.sendSuccess(()->Component.literal("Test pilot spawned nearby. Board your Nomad, press C, enable availability and call "+NAME+"."),false);
        return 1;
    }
    public static int remove(CommandSourceStack source){
        UUID owner=owner(source);var ship=find(source.getServer(),owner);
        if(ship==null){
            UUID id=ships.remove(owner);
            if(id==null){source.sendFailure(Component.literal("No test pilot to remove."));return 0;}
            retired.add(id);
            source.sendSuccess(()->Component.literal("Test pilot retired; it will be removed if its old area loads during this server session."),false);return 1;
        }
        ship.removeTestPilot();source.sendSuccess(()->Component.literal("Test pilot removed."),false);return 1;
    }
    public static void logout(ServerPlayer p){var ship=find(p.getServer(),p.getUUID());if(ship!=null)ship.removeTestPilot();ships.remove(p.getUUID());}
    public static void stop(){ships.clear();retired.clear();}
    private TestPilot(){}
}
