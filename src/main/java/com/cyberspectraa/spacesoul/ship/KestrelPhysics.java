package com.cyberspectraa.spacesoul.ship;

/** Fixed-layout VTOL test policy. Acceleration is in blocks/tick squared. */
public final class KestrelPhysics {
    public static final int FORWARD=1,BACK=2,LEFT=4,RIGHT=8,UP=16,DOWN=32;
    public static final double MASS=24,THRUST=4.8,MAX_ACCEL=THRUST/MASS;
    public static boolean valid(int mask){return mask>=0&&mask<=63;}
    public static int axis(int mask,int plus,int minus){return ((mask&plus)!=0?1:0)-((mask&minus)!=0?1:0);}
    public static double gravity(double g){return .08*Math.max(0,g);}
    public static double liftMargin(double g){return g<=0?Double.POSITIVE_INFINITY:MAX_ACCEL/gravity(g);}
    public static boolean ready(double g){return Double.isFinite(g)&&g>=0&&liftMargin(g)>=1.2;}
    public static double approach(double v,double desired,double step){return v+Math.max(-step,Math.min(step,desired-v));}
    public static double tilt(double current,int forward,double g,boolean vertical){
        double allowed=Math.toDegrees(Math.acos(Math.min(1,gravity(g)*1.2/MAX_ACCEL)));
        double target=vertical?0:Math.max(-allowed,Math.min(allowed,forward*60.0));
        return approach(current,target,6);
    }
    public static double vertical(double current,double target,double angle,double g){
        double lift=MAX_ACCEL*Math.cos(Math.toRadians(angle));
        return Math.max(-.8,Math.min(1.5,current+Math.max(-gravity(g)-.035,Math.min(lift-gravity(g),target-current))));
    }
    public static final int MIN_SPEED=1,MAX_SPEED=5,DEFAULT_SPEED=3;
    public static boolean validSpeed(int speed){return speed>=MIN_SPEED&&speed<=MAX_SPEED;}
    public static double localLimit(int speed){return new double[]{.35,.75,1.35,2.2,3.2}[Math.max(1,Math.min(5,speed))-1];}
    public static double cruiseLimit(int speed){return new double[]{1e6,3e7,2997924580.0,8993773740.0,29979245800.0}[Math.max(1,Math.min(5,speed))-1];}
    public static double ascent(int speed){return new double[]{.30,.55,.85,1.15,1.50}[Math.max(1,Math.min(5,speed))-1];}
    public static double bank(double old,int strafe,double turn,boolean parked){return approach(old,parked?0:Math.max(-18,Math.min(18,-strafe*13-turn*.65)),2.5);}
    public static double horizontalStep(double angle){return .025+.055*Math.abs(Math.sin(Math.toRadians(angle)));}
    private KestrelPhysics(){}
}
