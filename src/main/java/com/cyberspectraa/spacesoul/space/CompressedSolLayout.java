package com.cyberspectraa.spacesoul.space;
import java.util.*;
/** Experimental game-scale layout. Coordinates are actual Minecraft blocks,
 * not astronomical offsets. Static positions deliberately isolate the first flight test. */
public final class CompressedSolLayout {
    public static final String SYSTEM="sol";
    public static final double LIMIT=24576,MIN_Y=-384,MAX_Y=896,SAFETY=16,ENTRY=42,APPROACH=24,DEPARTURE=48;
    public record Point(double x,double y,double z){
        public Point add(Point b){return new Point(x+b.x,y+b.y,z+b.z);}
        public Point subtract(Point b){return new Point(x-b.x,y-b.y,z-b.z);}
        public Point scale(double s){return new Point(x*s,y*s,z*s);}
        public double length(){return Math.sqrt(x*x+y*y+z*z);}
        public boolean finite(){return Double.isFinite(x)&&Double.isFinite(y)&&Double.isFinite(z);}
    }
    public record Body(String id,String parent,Point center,double half){}
    private static Body b(String id,String parent,double x,double z,double half){return new Body(id,parent,new Point(x,256,z),half);}
    public static final List<Body> BODIES=List.of(
        b("sun","",0,0,384),b("mercury","sun",1800,300,48),b("venus","sun",3200,-1100,112),
        b("earth","sun",4600,1600,128),b("moon","earth",5200,1600,44),
        b("mars","sun",-5700,1400,80),b("phobos","mars",-5320,1400,16),b("deimos","mars",-5700,1960,12),
        b("jupiter","sun",8200,-5800,300),b("io","jupiter",9500,-5800,46),
        b("europa","jupiter",8200,-7300,42),b("ganymede","jupiter",6600,-5800,60),b("callisto","jupiter",8200,-3900,54),
        b("saturn","sun",-11100,-6500,260),b("titan","saturn",-9800,-6500,62),b("enceladus","saturn",-11100,-8000,22),
        b("uranus","sun",14500,8500,180),b("neptune","sun",-17500,9700,176),
        b("triton","neptune",-16300,9700,38),b("pluto","sun",21000,-10500,32));
    public static Body body(String id){return BODIES.stream().filter(b->b.id.equals(id)).findFirst().orElse(null);}
    public static double gap(Body b,Point p){
        Point q=p.subtract(b.center);double h=b.half;
        return Math.sqrt(sq(Math.max(0,Math.abs(q.x)-h))+sq(Math.max(0,Math.abs(q.y)-h))+sq(Math.max(0,Math.abs(q.z)-h)));
    }
    private static double sq(double x){return x*x;}
    public static boolean inside(Point p,double margin){
        return p.finite()&&Math.abs(p.x)<=LIMIT-margin&&Math.abs(p.z)<=LIMIT-margin&&p.y>=MIN_Y+margin&&p.y<=MAX_Y-margin;
    }
    /** Segment vs expanded axis-aligned cube. Touching the safety shell is blocked. */
    public static boolean intersects(Body b,Point from,Point to,double padding){
        Point p=from.subtract(b.center),d=to.subtract(from);double h=b.half+padding;
        double[] a={p.x,p.y,p.z},v={d.x,d.y,d.z};double near=0,far=1;
        for(int i=0;i<3;i++){
            if(Math.abs(v[i])<1e-10){if(Math.abs(a[i])>h)return false;continue;}
            double u=(-h-a[i])/v[i],w=(h-a[i])/v[i];near=Math.max(near,Math.min(u,w));far=Math.min(far,Math.max(u,w));if(near>far)return false;
        }
        return true;
    }
    public static boolean clear(Point from,Point to){
        if(!inside(from,SAFETY)||!inside(to,SAFETY))return false;
        for(Body b:BODIES)if(intersects(b,from,to,SAFETY))return false;
        return true;
    }
    /** Minecraft yaw zero faces +Z; right therefore points toward -X. */
    public static Point deepArrival(int lane){int n=Math.floorMod(lane,64);return new Point((n%8-3.5)*48,256,(n/8-3.5)*48);}
    public static boolean deepClear(Point from,Point to){return inside(from,32)&&inside(to,32);}
    public static Point right(double yawDegrees){
        double yaw=Math.toRadians(yawDegrees);
        return new Point(-Math.cos(yaw),0,-Math.sin(yaw));
    }
    public static Body blockingBody(Point from,Point to){
        Body best=null;double nearest=Double.POSITIVE_INFINITY;
        for(Body body:BODIES)if(intersects(body,from,to,SAFETY)){
            double gap=gap(body,from);
            if(gap<nearest){nearest=gap;best=body;}
        }
        return best;
    }
    public static boolean entryIntent(Body body,Point at,Point look,int forward,int side,int vertical){
        if(body==null||body.id.equals("sun")||forward!=1||side!=0||vertical!=0||gap(body,at)>ENTRY)return false;
        Point toward=body.center.subtract(at);
        double length=toward.length()*look.length();
        return length>1e-6&&(toward.x*look.x+toward.y*look.y+toward.z*look.z)/length>=.65;
    }
    public static Point lookAhead(Point at,Point step){
        double length=Math.hypot(step.x,step.z);
        if(length<1e-6)return at;
        double distance=Math.min(48,Math.max(24,length*10));
        return at.add(new Point(step.x*distance/length,0,step.z*distance/length));
    }
    public static Point approach(Body b,Point from){
        Point d=from.subtract(b.center);
        double max=Math.max(Math.abs(d.x),Math.max(Math.abs(d.y),Math.abs(d.z)));
        if(max<1)return b.center.add(new Point(b.half+APPROACH,0,0));
        return b.center.add(d.scale((b.half+APPROACH)/max));
    }
    public static Point arrival(Body b,int lane){
        double angle=Math.floorMod(lane,32)*Math.PI*2/32;
        double x=Math.cos(angle),z=Math.sin(angle),scale=(b.half+DEPARTURE)/Math.max(Math.abs(x),Math.abs(z));
        return b.center.add(new Point(x*scale,0,z*scale));
    }
    /** A fixed high/low corridor avoids crossing any solid body; no chunk relocation. */
    public static List<Point> route(Body target,Point start){
        Point goal=approach(target,start);
        if(clear(start,goal))return List.of(goal);
        List<Point> best=List.of();double shortest=Double.POSITIVE_INFINITY;
        for(double y:new double[]{800,-300}){
            Point a=new Point(start.x,y,start.z),b=new Point(goal.x,y,goal.z);
            if(!clear(start,a)||!clear(a,b)||!clear(b,goal))continue;
            double length=a.subtract(start).length()+b.subtract(a).length()+goal.subtract(b).length();
            if(length<shortest){shortest=length;best=List.of(a,b,goal);}
        }
        return best;
    }
    public static double speed(boolean swift,boolean cruise,int level){
        double n=Math.max(1,Math.min(5,level))/5.0;
        return (cruise?(swift?100:70):(swift?36:23))*n/20;
    }
    private CompressedSolLayout(){}
}
