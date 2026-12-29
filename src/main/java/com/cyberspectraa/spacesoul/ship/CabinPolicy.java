package com.cyberspectraa.spacesoul.ship;
/** First cabin slice: one pilot, level hull, HOLD or guided travel only. */
public final class CabinPolicy {
    public static final int LOCKERS=3,SLOTS=18;
    public static boolean canWalk(boolean busy,boolean initialized,boolean enabled,boolean automatic,double pitch,double bank){
        return !busy&&initialized&&(!enabled||automatic)&&Double.isFinite(pitch)&&Double.isFinite(bank)&&Math.abs(pitch)<.05&&Math.abs(bank)<.5;
    }
    public static boolean allowControl(boolean enabled,boolean automatic,boolean toggle){return enabled&&automatic&&toggle;}
    public static boolean within(double x,double y,double z){return Math.abs(x)<1.39&&y>=.88&&y<1.65&&z>-4.40&&z<4.60;}
    public static boolean locker(int i){return i>=0&&i<LOCKERS;}
    private CabinPolicy(){}
}
