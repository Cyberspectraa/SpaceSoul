package com.cyberspectraa.spacesoul.flight;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import java.util.*;

/** Non-blocking chunk preparation on the server thread. Tickets expire on
 * cancellation/disconnect; request and commit budgets are per server, not per pilot. */
public final class LaunchChunks {
    private static final TicketType<Integer> PREPARE=TicketType.create("spacesoul_prepare",Comparator.<Integer>naturalOrder(),100);
    private record Request(ResourceKey<Level> dimension,long chunk,int tick){}
    private static final class State {
        int lastCommit=-1000,lastRequest=-1000;
        final Map<UUID,Request> requests=new HashMap<>();
    }
    private static final WeakHashMap<MinecraftServer,State> states=new WeakHashMap<>();
    private static State state(MinecraftServer server){return states.computeIfAbsent(server,k->new State());}
    public static final int TIMEOUT=LaunchQueuePolicy.TIMEOUT;
    public static boolean ready(ServerPlayer pilot,ServerLevel level,Vec3 at){
        ChunkPos center=new ChunkPos(BlockPos.containing(at));
        var chunks=level.getChunkSource();
        boolean ready=true;
        // Spacecraft hull and seat occupy at most this 3x3 neighbourhood.
        for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)
            if(chunks.getChunkNow(center.x+dx,center.z+dz)==null)ready=false;
        if(ready)return true;
        var server=level.getServer();var state=state(server);int now=server.getTickCount();
        state.requests.entrySet().removeIf(e->(long)now-e.getValue().tick()>200);
        var previous=state.requests.get(pilot.getUUID());
        boolean same=previous!=null&&previous.dimension().equals(level.dimension())&&previous.chunk()==center.toLong();
        if(LaunchQueuePolicy.request(now,state.lastRequest,previous==null?-1000:previous.tick(),same)){
            chunks.addRegionTicket(PREPARE,center,2,pilot.getId());
            state.requests.put(pilot.getUUID(),new Request(level.dimension(),center.toLong(),now));state.lastRequest=now;
        }
        return false;
    }
    public static boolean commitAllowed(MinecraftServer server){return LaunchQueuePolicy.commit(server.getTickCount(),state(server).lastCommit);}
    public static void committed(MinecraftServer server){state(server).lastCommit=server.getTickCount();}
    private LaunchChunks(){}
}
