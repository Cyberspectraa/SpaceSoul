package com.cyberspectraa.spacesoul.flight;

/** Canonical region grid in a nonrotating astronomical reference frame.
 * One metre per block; slots are physical chunk storage, not position. */
public final class SharedSpacePolicy {
    public static final int HORIZONTAL=1024,VERTICAL=256;
    public static final double GUARD=32;
    public record Key(String body,long x,long y,long z){
        public double centerX(){return (x+.5)*HORIZONTAL;}
        public double centerY(){return (y+.5)*VERTICAL;}
        public double centerZ(){return (z+.5)*HORIZONTAL;}
    }
    public static Key key(String body,double x,double y,double z){
        if(!Double.isFinite(x)||!Double.isFinite(y)||!Double.isFinite(z)||Math.max(Math.abs(x),Math.max(Math.abs(y),Math.abs(z)))>2e14)
            throw new IllegalArgumentException("Invalid astronomical coordinates");
        return new Key(body,(long)Math.floor(x/HORIZONTAL),(long)Math.floor(y/VERTICAL),(long)Math.floor(z/HORIZONTAL));
    }
    public static boolean inGuard(double x,double y,double z){
        return Math.abs(x)<=HORIZONTAL/2.0+GUARD&&Math.abs(y)<=VERTICAL/2.0+GUARD&&Math.abs(z)<=HORIZONTAL/2.0+GUARD;
    }
    public static double offset(double reference,double center,double anchor){return (reference+center)-anchor;}
    public static double local(double absolute,double offset){return absolute-offset;}
    public static double speed(boolean swift,int level){return Math.min(swift?1.8:1.15,Math.max(1,Math.min(5,level))*(swift?.36:.23));}
    public static double acceleration(boolean swift){return swift?.085:.048;}
    private SharedSpacePolicy(){}
}
