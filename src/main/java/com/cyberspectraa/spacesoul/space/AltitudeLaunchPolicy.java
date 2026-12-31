package com.cyberspectraa.spacesoul.space;
/** Altitude alone starts an eligible launch; hysteresis only retains a queued reservation. */
public final class AltitudeLaunchPolicy {
    public static int altitude(int maxBuildHeight){return maxBuildHeight+24;}
    public static boolean reached(double y,int maxBuildHeight){return Double.isFinite(y)&&y>=altitude(maxBuildHeight);}
    public static boolean retained(double y,int maxBuildHeight){return Double.isFinite(y)&&y>=altitude(maxBuildHeight)-16;}
    private AltitudeLaunchPolicy(){}
}
