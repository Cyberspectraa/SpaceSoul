package com.cyberspectraa.spacesoul.flight;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import java.util.Comparator;
import java.util.WeakHashMap;

/** Request destination chunks without blocking the server on generation.
 * Short-lived tickets expire automatically after cancellation or disconnect.
 * All methods run on the server thread. */
public final class LaunchChunks {
    private static final TicketType<Integer> PREPARE=TicketType.create("spacesoul_prepare",Comparator.<Integer>naturalOrder(),100);
    private static final WeakHashMap<MinecraftServer,Integer> lastCommit=new WeakHashMap<>();
    public static final int TIMEOUT=240,COMMIT_INTERVAL=10;
    public static boolean ready(ServerPlayer pilot,ServerLevel level,Vec3 at){
        ChunkPos center=new ChunkPos(BlockPos.containing(at));
        var chunks=level.getChunkSource();
        if(pilot.tickCount%5==0)chunks.addRegionTicket(PREPARE,center,2,pilot.getId());
        // Spacecraft hull and seat occupy at most this 3x3 neighbourhood.
        for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)
            if(chunks.getChunkNow(center.x+dx,center.z+dz)==null)return false;
        return true;
    }
    public static boolean commitAllowed(MinecraftServer server){
        return server.getTickCount()-lastCommit.getOrDefault(server,-1000)>=COMMIT_INTERVAL;
    }
    public static void committed(MinecraftServer server){lastCommit.put(server,server.getTickCount());}
    private LaunchChunks(){}
}
