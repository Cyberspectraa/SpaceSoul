package com.cyberspectraa.spacesoul.space;
/** Schematic radial mapping: preserve directions and live centers, spread outer orbits. */
public final class AtlasProjection {
    public static double radial(double distance,double range){
        return Math.pow(Math.max(0,distance)/Math.max(1,range),.40);
    }
    /** Shared Sol is schematic on the overview: expand the crowded inner system. */
    public static double compressedRadial(double distance,double range){
        return Math.pow(Math.max(0,distance)/Math.max(1,range),.60);
    }
    public static double mapTilt(double requested){return Math.max(.85,Math.min(Math.PI/2,requested));}
    public static int labelX(int desired,int width,int left,int right){return Math.max(left,Math.min(desired,Math.max(left,right-width)));}
    public static double fit(double requested,double outer,double nearest){
        return Math.max(.85,Math.min(requested,Math.max(0,nearest-2)*.45/Math.max(1,outer)));
    }
    private AtlasProjection(){}
}
