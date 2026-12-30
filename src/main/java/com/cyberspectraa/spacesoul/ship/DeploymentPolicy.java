package com.cyberspectraa.spacesoul.ship;
/** Pure approach policy; metres and server ticks. No teleport or forced chunk generation. */
public final class DeploymentPolicy {
    public static final int BLOCKED_LIMIT=100;
    public static final double MAX_RANGE=64, MIN_APPROACH=18, MAX_APPROACH=48;
    public static double approachHeight(double pad,double ceiling){return Math.min(MAX_APPROACH,ceiling-pad-8);}
    public static double descent(boolean swift,double remaining){
        if(!Double.isFinite(remaining)||remaining<=0)return 0;
        return Math.min(remaining,Math.max(.045,Math.min(swift?.58:.40,remaining*.095)));
    }
    public static double power(double remaining){return remaining<5?.66:.49;}
    public static final int APPROACH=1,ALIGN=2,LAND=3;
    public static double approachAltitude(boolean swift,double available){return Math.min(available,swift?26:34);}
    public static double inbound(boolean swift,double remaining,double previous){
        if(!Double.isFinite(remaining)||remaining<=0)return 0;
        double a=swift?.085:.048, cap=swift?1.65:1.10;
        return Math.min(remaining,Math.min(Math.max(.045,Math.sqrt(2*a*remaining)*.75),Math.min(cap,Math.max(0,previous)+a)));
    }
    public static int alignTicks(boolean swift){return swift?12:24;}
    private DeploymentPolicy(){}
}
