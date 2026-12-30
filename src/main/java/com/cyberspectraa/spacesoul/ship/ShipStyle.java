package com.cyberspectraa.spacesoul.ship;
/** Common presentation tuning, not a physics or speed limit. */
public final class ShipStyle {
    public static final int SCREEN=0x10170e,SCAN=0x182016,ACCENT=0xadc98d,TEXT=0x91b87a,HOT=0xc1db9f;
    public static double streaks(double speed,boolean space){
        if(!Double.isFinite(speed))return 0;
        double t=Math.max(0,Math.min(1,(speed-(space?1e6:24))/(space?29e6:36)));
        return t*t*(3-2*t);
    }
    private ShipStyle(){}
}
