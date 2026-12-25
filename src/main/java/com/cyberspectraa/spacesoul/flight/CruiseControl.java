package com.cyberspectraa.spacesoul.flight;

/** Approach speed scales with clearance; a floor keeps the final approach playable. */
public final class CruiseControl {
    public static double limit(double requested,double gap){
        return Math.min(Math.max(0,requested),Math.max(10000,Math.max(0,gap)*1.25));
    }
    private CruiseControl(){}
}
