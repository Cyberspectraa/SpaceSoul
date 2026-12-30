package com.cyberspectraa.spacesoul.ship;

/** Server-owned local propulsion lifecycle. No persisted launch request or client authority. */
public final class LaunchDynamics {
    public enum Phase { OFF, ARMING, SPOOL, FLIGHT, WARM }
    public record Profile(int coldTicks,double acceleration,double braking,double verticalStep,double yawRate,double tiltRate,double ascentScale,double descent) {}
    public static final Profile SWIFT=new Profile(30,.095,.075,.065,9,5,1,.16);
    public static final Profile NOMAD=new Profile(60,.050,.038,.035,4.5,2.8,.80,.12);
    public static Profile profile(boolean swift){return swift?SWIFT:NOMAD;}
    private static final int WARM_TICKS=80;
    private int spool,warm;
    private boolean flown;
    private Phase phase=Phase.OFF;
    public Phase phase(){return phase;}
    public void reset(){spool=warm=0;flown=false;phase=Phase.OFF;}
    /** Called once per server tick. A held fresh ascent command is always required for ground lift. */
    public boolean tick(Profile p,boolean ground,boolean piloted,boolean request,boolean sealed,boolean ready){
        if(!piloted){reset();return false;}
        if(!ground){spool=0;warm=WARM_TICKS;flown=true;phase=Phase.FLIGHT;return ready;}
        if(flown){flown=false;warm=WARM_TICKS;spool=0;}
        if(warm>0)warm--;
        if(!sealed||!ready){
            spool=0;warm=0;phase=request?Phase.ARMING:Phase.OFF;return false;
        }
        if(!request){
            spool=0;phase=warm>0?Phase.WARM:Phase.OFF;return false;
        }
        if(spool==0&&warm>0)spool=(int)(p.coldTicks()*.70);
        spool=Math.min(p.coldTicks(),spool+1);
        phase=Phase.SPOOL;
        return spool>=p.coldTicks();
    }
    public double groundPower(Profile p){
        if(phase==Phase.WARM)return .18;
        if(phase!=Phase.SPOOL)return 0;
        double t=(double)spool/p.coldTicks();return t*t*(3-2*t);
    }
    /** Target approach is bounded even when reversing; no direct velocity teleport. */
    public static double horizontalStep(Profile p,double angle,boolean braking){
        return braking?p.braking():p.acceleration()*(.50+.50*Math.abs(Math.sin(Math.toRadians(angle))));
    }
    public static double yawStep(Profile p,double error){
        return Math.max(-p.yawRate(),Math.min(p.yawRate(),error*.24));
    }
    public static double vertical(Profile p,double old,double target,double angle,double gravity){
        return KestrelPhysics.vertical(old,KestrelPhysics.approach(old,target,p.verticalStep()),angle,gravity);
    }
    public static double tilt(Profile p,double old,int forward,double gravity,boolean vertical){
        double target=KestrelPhysics.tilt(old,forward,gravity,vertical);
        return KestrelPhysics.approach(old,target,p.tiltRate());
    }
}
