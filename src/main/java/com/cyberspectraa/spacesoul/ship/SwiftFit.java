package com.cyberspectraa.spacesoul.ship;
/** Approved Swift R2, model units 16/m; role tuning independent of Nomad. */
public final class SwiftFit {
    public static final double RIDER_Y=1,RIDER_Z=22.5/16,EYE_Y=2.62,EYE_Z=-RIDER_Z;
    public static final int CARGO=9;
    public static boolean fits(double width,double height){return width>0&&height>0&&width*16<20.8&&(RIDER_Y+height)*16<45.4;}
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
