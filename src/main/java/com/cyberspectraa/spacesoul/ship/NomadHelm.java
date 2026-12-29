package com.cyberspectraa.spacesoul.ship;
/** Independent camera/helm policy and seat-centred yaw math, shared by ship and flight code. */
public final class NomadHelm {
    public static boolean manual(boolean enabled,boolean automatic,boolean thrust,boolean moving,boolean fresh){
        return enabled&&!automatic&&thrust&&moving&&fresh;
    }
    // Ship input's high bit is a preference, not a movement command.
    public static final int MOUSE=64;
    public static final double EYE_Y=2.32,EYE_Z=-47.04/16;
    public static boolean validInput(int mask){return mask>=0&&mask<=127;}
    public static int movement(int mask){return mask&63;}
    public static boolean mouse(int mask){return (mask&MOUSE)!=0;}
    public static boolean mouseActive(boolean enabled,boolean automatic,boolean preferred,boolean fresh){
        return enabled&&!automatic&&preferred&&fresh;
    }
    public static float pitchStep(float current,float target){
        if(!Float.isFinite(target))target=0;
        target=Math.max(-80,Math.min(80,target));
        return current+Math.max(-8,Math.min(8,target-current));
    }
    // The hull pitches about the pilot's nominal eye, not the origin of the hull.
    // Units here are blocks; negative Minecraft pitch points the nose upwards.
    public static double pitchY(double y,double z,float pitch){
        double a=Math.toRadians(-pitch);
        return EYE_Y+(y-EYE_Y)*Math.cos(a)-(z-EYE_Z)*Math.sin(a);
    }
    public static double pitchZ(double y,double z,float pitch){
        double a=Math.toRadians(-pitch);
        return EYE_Z+(y-EYE_Y)*Math.sin(a)+(z-EYE_Z)*Math.cos(a);
    }
    public static float yawStep(float current,float target){
        double delta=((target-current)%360+540)%360-180;
        return current+(float)Math.max(-10,Math.min(10,delta));
    }
    public static double originX(double seatX,float yaw,double forward){return seatX+Math.sin(Math.toRadians(yaw))*forward;}
    public static double originZ(double seatZ,float yaw,double forward){return seatZ-Math.cos(Math.toRadians(yaw))*forward;}
    private NomadHelm(){}
}
