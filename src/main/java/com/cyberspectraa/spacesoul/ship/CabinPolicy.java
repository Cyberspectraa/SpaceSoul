package com.cyberspectraa.spacesoul.ship;
/** First cabin slice: one pilot, level stationary hull in shared HOLD. Legacy guided walkers may still cancel their route. */
public final class CabinPolicy {
    public static final int LOCKERS=2,SLOTS=27,SETTLE_TICKS=12;
    public static boolean canWalk(boolean busy,boolean initialized,boolean enabled,boolean automatic,double pitch,double bank){
        return !busy&&initialized&&!enabled&&!automatic&&Double.isFinite(pitch)&&Double.isFinite(bank)&&Math.abs(pitch)<.05&&Math.abs(bank)<.5;
    }
    public static boolean stationary(double speed,double localMotion,double hullMotion,int ticks){
        return Double.isFinite(speed)&&Double.isFinite(localMotion)&&Double.isFinite(hullMotion)&&Math.abs(speed)<.05&&Math.abs(localMotion)<.001&&Math.abs(hullMotion)<.001&&ticks>=SETTLE_TICKS;
    }
    public static boolean allowControl(boolean enabled,boolean automatic,boolean toggle){return enabled&&automatic&&toggle;}
    public static boolean within(double x,double y,double z){return Math.abs(x)<(z< -3.6?1.08:1.78)&&y>=.85&&y<1.85&&z>-5.75&&z<5.50;}
    public static boolean locker(int i){return i>=0&&i<LOCKERS;}
    private CabinPolicy(){}
}
