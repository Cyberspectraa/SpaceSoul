package com.cyberspectraa.spacesoul.space;

/** Scale-independent close celestial projection. Eye and ray are in body-local axes. */
public final class CloseBodyGeometry {
    public static double gap(double x,double y,double z,double half){
        return Math.max(Math.abs(x),Math.max(Math.abs(y),Math.abs(z)))-half;
    }
    public static boolean near(double x,double y,double z,double half){
        double gap=gap(x,y,z,half);
        return gap>0&&gap<=half*.08;
    }
    /** Ray against a unit half-edge cube. Return entry distance, or -1 for a miss. */
    public static double hit(double x,double y,double z,double dx,double dy,double dz){
        double lo=0,hi=Double.POSITIVE_INFINITY;
        if(Math.abs(dx)<1e-12){if(Math.abs(x)>1)return -1;}
        else{double a=(-1-x)/dx,b=(1-x)/dx;lo=Math.max(lo,Math.min(a,b));hi=Math.min(hi,Math.max(a,b));if(lo>hi)return -1;}
        if(Math.abs(dy)<1e-12){if(Math.abs(y)>1)return -1;}
        else{double a=(-1-y)/dy,b=(1-y)/dy;lo=Math.max(lo,Math.min(a,b));hi=Math.min(hi,Math.max(a,b));if(lo>hi)return -1;}
        if(Math.abs(dz)<1e-12){if(Math.abs(z)>1)return -1;}
        else{double a=(-1-z)/dz,b=(1-z)/dz;lo=Math.max(lo,Math.min(a,b));hi=Math.min(hi,Math.max(a,b));if(lo>hi)return -1;}
        return hi>=0&&Double.isFinite(lo)?lo:-1;
    }
    private CloseBodyGeometry(){}
}
