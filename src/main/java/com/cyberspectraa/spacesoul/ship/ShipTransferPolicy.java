package com.cyberspectraa.spacesoul.ship;

import java.util.UUID;

/** Bounded confirmation window, independent of other pilots' transfers. */
public final class ShipTransferPolicy {
    public static final int CONFIRM_TICKS=60;
    public static final double RECOVERY_RANGE=64;
    public static boolean matches(UUID expected,UUID actual){return java.util.Objects.equals(expected,actual);}
    public static boolean resend(int age){return age==1||age==5||age==15||age==30||age==45||age==CONFIRM_TICKS;}
    public static boolean recover(boolean alive,boolean sameLevel,boolean emptySeat,boolean unmounted,double distanceSquared){
        return alive&&sameLevel&&emptySeat&&unmounted&&Double.isFinite(distanceSquared)&&distanceSquared>=0&&distanceSquared<=RECOVERY_RANGE*RECOVERY_RANGE;
    }
    public static boolean expired(int age){return age>CONFIRM_TICKS;}
    private ShipTransferPolicy(){}
}
