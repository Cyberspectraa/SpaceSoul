package com.cyberspectraa.spacesoul.ship;

/** Approved N-01 revision 3 cabin and hardware coordinates. Units are metres except model pivots. */
public final class NomadFit {
    public static final double RIDER_Y=16.0/16,RIDER_Z=36.5/16;
    public static final double SEAT_TOP=25,ROOF=54,CABIN_WIDTH=44;
    public static final double COLLISION_WIDTH=15.5,COLLISION_HEIGHT=5;
    public static boolean fits(double width,double height){
        return width>0&&height>0&&width*16<20&&(RIDER_Y+height)*16<ROOF;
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
