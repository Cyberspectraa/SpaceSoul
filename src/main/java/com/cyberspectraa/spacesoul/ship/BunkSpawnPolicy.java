package com.cyberspectraa.spacesoul.ship;
public final class BunkSpawnPolicy {
    public static boolean settled(double speed,double motion,double pitch,double bank){
        return Double.isFinite(speed)&&Double.isFinite(motion)&&Double.isFinite(pitch)&&Double.isFinite(bank)&&Math.abs(speed)<.05&&Math.abs(motion)<.001&&Math.abs(pitch)<.05&&Math.abs(bank)<.5;
    }
    public static boolean waiting(double movementSquared,int now,int expires){return Double.isFinite(movementSquared)&&movementSquared<=16&&now<=expires;}
    private BunkSpawnPolicy(){}
}
