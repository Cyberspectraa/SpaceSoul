package com.cyberspectraa.spacesoul.ship;
/** Independent camera/helm policy and seat-centred yaw math, shared by ship and flight code. */
public final class NomadHelm {
    public static boolean manual(boolean enabled,boolean automatic,boolean thrust,boolean moving,boolean fresh){
        return enabled&&!automatic&&thrust&&moving&&fresh;
    }
    public static float yawStep(float current,float target){
        double delta=((target-current)%360+540)%360-180;
        return current+(float)Math.max(-10,Math.min(10,delta));
    }
    public static double originX(double seatX,float yaw,double forward){return seatX+Math.sin(Math.toRadians(yaw))*forward;}
    public static double originZ(double seatZ,float yaw,double forward){return seatZ-Math.cos(Math.toRadians(yaw))*forward;}
    private NomadHelm(){}
}
