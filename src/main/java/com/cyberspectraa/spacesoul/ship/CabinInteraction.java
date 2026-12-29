package com.cyberspectraa.spacesoul.ship;

/** Server-independent cabin access and ray selection. All bounds in local metres.
 * One closest target wins, so a click cannot open a farther fixture through a nearer one.
 * Initial geometry derived from the approved Nomad_Textured source. */
public final class CabinInteraction {
    public enum Target { NONE, SEAT, LOCKER_1, LOCKER_2, LOCKER_3, BUNK, LIFE_SUPPORT;
        public int locker(){return ordinal()>=LOCKER_1.ordinal()&&ordinal()<=LOCKER_3.ordinal()?ordinal()-LOCKER_1.ordinal():-1;}
    }
    public static final double REACH=2.5, MENU_REACH=3;
    public record Point(double x,double y,double z){
        boolean finite(){return Double.isFinite(x)&&Double.isFinite(y)&&Double.isFinite(z);}
    }
    public record Box(double x,double y,double z,double X,double Y,double Z){
        double hit(Point a,Point d,double reach){
            double lo=0,hi=reach;
            double[] origin={a.x,a.y,a.z},dir={d.x,d.y,d.z},min={x,y,z},max={X,Y,Z};
            for(int i=0;i<3;i++){
                if(Math.abs(dir[i])<1e-10){if(origin[i]<min[i]||origin[i]>max[i])return Double.POSITIVE_INFINITY;continue;}
                double t=(min[i]-origin[i])/dir[i],u=(max[i]-origin[i])/dir[i];
                lo=Math.max(lo,Math.min(t,u));hi=Math.min(hi,Math.max(t,u));
                if(lo>hi)return Double.POSITIVE_INFINITY;
            }
            return lo;
        }
        double distanceSquared(Point p){
            double a=Math.max(0,Math.max(x-p.x,p.x-X)),b=Math.max(0,Math.max(y-p.y,p.y-Y)),c=Math.max(0,Math.max(z-p.z,p.z-Z));
            return a*a+b*b+c*c;
        }
    }
    private record Fixture(Target target,Box box){}
    private static Box units(double x,double y,double z,double X,double Y,double Z){return new Box(x/16,y/16,z/16,X/16,Y/16,Z/16);}
    private static final Box[] LOCKERS={
        units(-24.28,15.36,-9.30,-11.04,31.42,10.35),
        units(-24.28,15.36,16.14,-11.04,31.42,35.79),
        units(-24.28,15.36,41.58,-11.04,31.42,61.23)
    };
    private static final Fixture[] FIXTURES={
        new Fixture(Target.SEAT,units(-8.48,15.36,-50.56,8.48,41.76,-35.2)),
        new Fixture(Target.LOCKER_1,LOCKERS[0]),new Fixture(Target.LOCKER_2,LOCKERS[1]),new Fixture(Target.LOCKER_3,LOCKERS[2]),
        new Fixture(Target.BUNK,units(10.4,15.36,2.56,24.16,28.1,36.8)),
        new Fixture(Target.LIFE_SUPPORT,units(10.86,15.36,41.76,24.16,38.08,63.04))
    };
    public static boolean accessible(boolean available,boolean owner,boolean alive,boolean sameWorld,boolean unmounted,boolean inside,boolean space,boolean landed,boolean cabinMember,boolean cabinActive){
        return available&&owner&&alive&&sameWorld&&unmounted&&inside&&(space?cabinMember&&cabinActive:landed);
    }
    public static Target select(Point eye,Point direction){
        if(!eye.finite()||!direction.finite())return Target.NONE;
        double n=Math.hypot(Math.hypot(direction.x,direction.y),direction.z);
        if(n<1e-9||!Double.isFinite(n))return Target.NONE;
        Point d=new Point(direction.x/n,direction.y/n,direction.z/n);
        double closest=Double.POSITIVE_INFINITY;Target result=Target.NONE;
        for(Fixture f:FIXTURES){double distance=f.box.hit(eye,d,REACH);if(distance<closest){closest=distance;result=f.target;}}
        return result;
    }
    public static boolean nearLocker(int i,Point eye){
        return i>=0&&i<LOCKERS.length&&eye.finite()&&LOCKERS[i].distanceSquared(eye)<=MENU_REACH*MENU_REACH;
    }
    private CabinInteraction(){}
}
