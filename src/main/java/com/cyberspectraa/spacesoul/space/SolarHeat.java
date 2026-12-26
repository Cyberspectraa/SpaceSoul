package com.cyberspectraa.spacesoul.space;
/** Inverse-square inspired irradiance, with playable thresholds in compressed system distances. */
public final class SolarHeat {
    public static final double SAFE_GAP=6000000000.0;
    public static final double GUIDED_GAP=SAFE_GAP+300000000;
    private static final double RADIUS=695700000;
    public static double intensity(double gap){
        double r=RADIUS+Math.max(0,gap);
        double baseline=RADIUS/(RADIUS+SAFE_GAP);baseline*=baseline;
        double flux=RADIUS/r;flux*=flux;
        return Math.max(0,Math.min(1,(flux-baseline)/(1-baseline)));
    }
    public static float damage(double gap,boolean shield){
        double heat=intensity(gap),threshold=shield?.24:.015;
        return (float)(Math.max(0,(heat-threshold)/(1-threshold))*(shield?4:8));
    }
    public static double cruiseLimit(double gap){return Math.max(20000000,Math.max(0,gap)*1.25);}
    private SolarHeat(){}
}
