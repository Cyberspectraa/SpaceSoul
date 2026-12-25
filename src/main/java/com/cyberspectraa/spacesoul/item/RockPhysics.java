package com.cyberspectraa.spacesoul.item;
/** Shared projectile gravity and water impact response in blocks per tick. */
public final class RockPhysics {
    public static double gravity(double relativeGravity){return .045*Math.max(0,relativeGravity);}
    public static double rebound(double downwardSpeed,double relativeGravity){
        // Gravity-dependent lift and energy loss. Never generate more energy than the impact.
        return Math.min(.26,Math.max(0,downwardSpeed)*.52+Math.min(.045*Math.max(0,relativeGravity),Math.max(0,downwardSpeed)*.18));
    }
    private RockPhysics(){}
}
