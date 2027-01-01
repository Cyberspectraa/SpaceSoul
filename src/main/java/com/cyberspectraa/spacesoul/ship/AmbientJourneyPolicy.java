package com.cyberspectraa.spacesoul.ship;
import java.util.*;
/** Persistent NPC trips are abstract while no physical astronomical frame is available.
 * Arrival and departure themselves are real, loaded entity motion. */
public final class AmbientJourneyPolicy {
    public static final int SETTLE_TICKS=12;
    public static double atmosphere(int maxHeight){return maxHeight+24.0;}
    public static long travelTicks(UUID vessel,int epoch){
        return 1200L+Math.floorMod(vessel.hashCode()*31L+epoch*733L,2401L);
    }
    public static String destination(UUID vessel,int epoch,String source,List<String> worlds){
        var choices=worlds.stream().filter(w->!w.equals(source)).distinct().sorted().toList();
        return choices.isEmpty()?null:choices.get(Math.floorMod(vessel.hashCode()+epoch,choices.size()));
    }
    public static double descent(boolean swift,double distance){
        if(!Double.isFinite(distance)||distance<=0)return 0;
        double cap=swift?1.8:1.25;
        return Math.min(distance,Math.max(.045,Math.min(cap,distance*.095)));
    }
    public static boolean current(String world,int epoch,String expected,int generation,boolean transit){
        return !transit&&epoch==generation&&Objects.equals(world,expected);
    }
    private AmbientJourneyPolicy(){}
}
