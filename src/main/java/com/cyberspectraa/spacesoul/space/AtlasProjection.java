package com.cyberspectraa.spacesoul.space;
/** Schematic radial mapping: preserve directions and live centers, spread outer orbits. */
public final class AtlasProjection {
    public static double radial(double distance,double range){
        return Math.pow(Math.max(0,distance)/Math.max(1,range),.40);
    }
    public static double fit(double requested,double outer,double nearest){
        return Math.max(.85,Math.min(requested,Math.max(0,nearest-2)*.45/Math.max(1,outer)));
    }
    private AtlasProjection(){}
}
