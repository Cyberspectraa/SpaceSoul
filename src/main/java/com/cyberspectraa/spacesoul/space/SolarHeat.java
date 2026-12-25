package com.cyberspectraa.spacesoul.space;
/** Gameplay-scaled thermal exposure around the traversable solar cube. */
public final class SolarHeat {
    public static final double SAFE_GAP=2000000;
    public static double intensity(double gap){
        if(gap>=SAFE_GAP)return 0;
        return Math.max(0,Math.min(1,1-gap/SAFE_GAP));
    }
    public static float damage(double gap,boolean shield){return (float)(intensity(gap)*(shield?3:6));}
    private SolarHeat(){}
}
