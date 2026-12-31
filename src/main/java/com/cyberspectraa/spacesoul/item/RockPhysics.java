package com.cyberspectraa.spacesoul.item;
/** Shared projectile gravity and water impact response in blocks per tick. */
public final class RockPhysics {
    public enum Kind {
        SKIPPING(1.8f,8,0), PEBBLE(1.6f,0,1), HEAVY(1.05f,0,2);
        public final float speed,damage;public final int skips;
        Kind(float speed,int skips,float damage){this.speed=speed;this.skips=skips;this.damage=damage;}
    }
    public static double gravity(double relativeGravity){return .045*Math.max(0,relativeGravity);}
    public static double rebound(double downwardSpeed,double relativeGravity){
        // Gravity-dependent lift and energy loss. Never generate more energy than the impact.
        return Math.min(.26,Math.max(0,downwardSpeed)*.52+Math.min(.045*Math.max(0,relativeGravity),Math.max(0,downwardSpeed)*.18));
    }
    private RockPhysics(){}
}
