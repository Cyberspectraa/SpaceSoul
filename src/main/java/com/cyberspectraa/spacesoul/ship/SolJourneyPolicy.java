package com.cyberspectraa.spacesoul.ship;
import com.cyberspectraa.spacesoul.space.CompressedSolLayout;
import com.cyberspectraa.spacesoul.space.CompressedSolLayout.Point;
import java.util.*;
/** A saved path in the shared physical system, independent of observers. */
public final class SolJourneyPolicy {
    public static List<Point> route(String destination,Point start){
        var body=CompressedSolLayout.body(destination);
        if(body==null||!start.finite())return List.of();
        var tail=CompressedSolLayout.route(body,start);
        if(tail.isEmpty())return List.of();
        var path=new ArrayList<Point>();path.add(start);
        for(Point point:tail)if(point.subtract(path.get(path.size()-1)).length()>.00001)path.add(point);
        return valid(path)?List.copyOf(path):List.of();
    }
    public static boolean valid(List<Point> path){
        if(path.size()<2||path.size()>4)return false;
        for(int i=1;i<path.size();i++)if(!CompressedSolLayout.clear(path.get(i-1),path.get(i))||path.get(i).subtract(path.get(i-1)).length()<.00001)return false;
        return true;
    }
    public static double length(List<Point> path){
        double d=0;for(int i=1;i<path.size();i++)d+=path.get(i).subtract(path.get(i-1)).length();return d;
    }
    public static double cleanProgress(List<Point> path,double distance){return Double.isFinite(distance)?Math.min(length(path),Math.max(0,distance)):0;}
    public static Point at(List<Point> path,double distance){
        double d=cleanProgress(path,distance);
        for(int i=1;i<path.size();i++){
            Point a=path.get(i-1),delta=path.get(i).subtract(a);double n=delta.length();
            if(d<=n)return a.add(delta.scale(d/n));d-=n;
        }return path.get(path.size()-1);
    }
    /** Never cut across a corner during a physical swept movement. */
    public static double advance(List<Point> path,double distance,double metres){
        distance=cleanProgress(path,distance);
        double total=0;for(int i=1;i<path.size();i++){
            total+=path.get(i).subtract(path.get(i-1)).length();
            if(total>distance+1e-7)return Math.min(total,distance+Math.max(0,metres));
        }return total;
    }
    public static double speed(boolean swift){return swift?3.2:2.2;}
    public static double offscreen(List<Point> path,double distance,long ticks,boolean swift){
        return Math.min(length(path),cleanProgress(path,distance)+Math.max(0,Math.min(200,ticks))*speed(swift));
    }
    public static long layover(UUID vessel,int epoch){return 1200L+Math.floorMod(vessel.hashCode()*17L+epoch*401L,1201L);}
    public static boolean near(double squared){return Double.isFinite(squared)&&squared<=128*128;}
    public static boolean materialize(double squared){return near(squared)&&squared>=28*28;}
    public static boolean finished(List<Point> path,double progress){return progress>=length(path)-1e-6;}
    private SolJourneyPolicy(){}
}
