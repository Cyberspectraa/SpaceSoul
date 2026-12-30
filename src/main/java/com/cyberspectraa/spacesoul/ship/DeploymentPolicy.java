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
    private DeploymentPolicy(){}
}
