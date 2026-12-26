package com.cyberspectraa.spacesoul.space;
/** Simple grace period: a field is sustained by worn equipment, not a consumable meter. */
public final class FieldProtection {
    public static final int GRACE_TICKS=200;
    public static int exposure(int ticks,boolean hostile,boolean shield,boolean exempt){
        return hostile&&!shield&&!exempt?Math.min(GRACE_TICKS+1,Math.max(0,ticks)+1):0;
    }
    public static boolean damage(int ticks){return ticks>=GRACE_TICKS;}
    private FieldProtection(){}
}
