package com.cyberspectraa.spacesoul.ship;

/** Approved N-01 Blockline R2 cabin and hardware coordinates. Units are metres except model pivots. */
public final class NomadFit {
    public static final double RIDER_Y=.72,RIDER_Z=4.45;
    public static final double SEAT_TOP=23.52,ROOF=50.88,CABIN_WIDTH=58.24;
    public static final double DECK=.90,HALF_WIDTH=3.13,HALF_LENGTH=6.98,HEIGHT=3.57;
    public static final double JET_Y=16.8,NOZZLE_Y=7.28;
    public static final double[][] LIFT_JETS={{-43.2,-32.8},{-43.2,52.16},{43.2,-32.8},{43.2,52.16}};
    public static final double MAIN_X=22.4,MAIN_Y=27.04,MAIN_Z=102.272;
    public static final double COLLISION_WIDTH=17.4,COLLISION_HEIGHT=4.0;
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
