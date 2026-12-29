package com.cyberspectraa.spacesoul.ship;
/** Common presentation tuning, not a physics or speed limit. */
public final class ShipStyle {
    public static final int SCREEN=0x102d35,SCAN=0x0b222a,ACCENT=0xe9bd77,TEXT=0xa9f1fa,HOT=0x9cf2df;
    public static double streaks(double speed,boolean space){
        if(!Double.isFinite(speed))return 0;
        double t=Math.max(0,Math.min(1,(speed-(space?1e6:24))/(space?29e6:36)));
        return t*t*(3-2*t);
    }
    private ShipStyle(){}
}
