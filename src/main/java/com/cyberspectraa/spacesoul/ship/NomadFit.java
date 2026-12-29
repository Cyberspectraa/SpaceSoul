package com.cyberspectraa.spacesoul.ship;

/** Approved N-01 Blockline R2 cabin and hardware coordinates. Units are metres except model pivots. */
public final class NomadFit {
    public static final double RIDER_Y=.70,RIDER_Z=47.04/16;
    public static final double SEAT_TOP=22.88,ROOF=53.44,CABIN_WIDTH=48.64;
    public static final double DECK=.96,HALF_WIDTH=2.91,HALF_LENGTH=5.90,HEIGHT=4.13;
    public static final double JET_Y=13.12,NOZZLE_Y=4.56;
    public static final double[][] LIFT_JETS={{-40.8,-17.6},{-40.8,42.72},{40.8,-17.6},{40.8,42.72}};
    public static final double MAIN_X=36.16,MAIN_Y=31.28,MAIN_Z=94.4;
    public static final double COLLISION_WIDTH=15.5,COLLISION_HEIGHT=5;
    public static boolean fits(double width,double height){
        return width>0&&height>0&&width<=.90&&height<=2.2&&(RIDER_Y+height)*16<ROOF;
    }
    public static double rampTarget(boolean space,boolean grounded,boolean occupied){
        return !space&&grounded&&!occupied?1:0;
    }
    public static boolean canLift(double ramp){return ramp<=.01;}
    // Smaller roll than the light shuttle, with a cabin-centred pilot.
    public static double bank(double old,int strafe,double turn,boolean parked){
        return KestrelPhysics.approach(old,parked?0:Math.max(-9,Math.min(9,-strafe*7-turn*.35)),1.4);
    }
    private NomadFit(){}
}
