package com.cyberspectraa.spacesoul.ship;
/** Approved Swift Blockline, model units 16/m; role tuning independent of Nomad. */
public final class SwiftFit {
    public static final double RIDER_Y=.81,RIDER_Z=0,EYE_Y=RIDER_Y+1.62,EYE_Z=-RIDER_Z;
    public static final double HALF_WIDTH=2.95,HALF_LENGTH=5.0,HEIGHT=3.278,CANOPY_ANGLE=70;
    public static final double JET_Y=18.32,NOZZLE_Y=11.36;
    public static final double[][] LIFT_JETS={{-29.28,-23.36},{-38.88,46.88},{29.28,-23.36},{38.88,46.88}};
    public static final double MAIN_X=23.2,MAIN_Y=26.08,MAIN_Z=80;
    public static double gearScale(double extension){return .14+.86*Math.max(0,Math.min(1,extension));}
    public static double mainPower(double exhaust,double tilt){return Math.max(0,Math.min(1,tilt/60))*Math.max(0,exhaust);}
    public static double liftPower(double exhaust,double tilt,boolean space){return space?Math.max(0,exhaust-mainPower(exhaust,tilt)):Math.max(0,exhaust);}
    public static final int CARGO=9;
    public static boolean fits(double width,double height){return width>0&&height>0&&width<=.90&&RIDER_Y+height<3.12;}
    public static double localLimit(int level){return 1.45*KestrelPhysics.localLimit(level);}
    public static double cruiseLimit(int level){return 1.35*KestrelPhysics.cruiseLimit(level);}
    public static float yawStep(float current,float target){double d=((target-current)%360+540)%360-180;return current+(float)Math.max(-14,Math.min(14,d));}
    public static float pitchStep(float current,float target){if(!Float.isFinite(target))target=0;target=Math.max(-80,Math.min(80,target));return current+Math.max(-12,Math.min(12,target-current));}
    public static double pitchY(double y,double z,float pitch){double a=Math.toRadians(-pitch);return EYE_Y+(y-EYE_Y)*Math.cos(a)-(z-EYE_Z)*Math.sin(a);}
    public static double pitchZ(double y,double z,float pitch){double a=Math.toRadians(-pitch);return EYE_Z+(y-EYE_Y)*Math.sin(a)+(z-EYE_Z)*Math.cos(a);}
    public static double canopy(double current,boolean space,boolean grounded,boolean occupied){return KestrelPhysics.approach(current,!space&&grounded&&!occupied?1:0,.085);}
    public static boolean canBoard(double canopy,boolean grounded,boolean space,boolean occupied){return canopy>=.95&&grounded&&!space&&!occupied;}
    public static boolean canLift(double canopy){return canopy<=.01;}
    private SwiftFit(){}
}
