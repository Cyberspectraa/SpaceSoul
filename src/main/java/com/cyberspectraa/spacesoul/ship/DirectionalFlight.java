package com.cyberspectraa.spacesoul.ship;
/** Gravity-aware assisted surface flight. Minecraft pitch: negative is climb. */
public final class DirectionalFlight {
    private DirectionalFlight(){}
    public static double clamp(double v,double low,double high){return Math.max(low,Math.min(high,v));}
    public static double blend(double clearance){
        double t=clamp((clearance-10)/12,0,1);return t*t*(3-2*t);
    }
    public static double pitch(boolean swift,double old,double look,double clearance,int forward,int vertical,boolean piloted){
        double target=0;
        if(piloted&&forward>0&&vertical==0&&Double.isFinite(look))
            target=clamp(look,-(swift?32:22),swift?32:22)*blend(clearance);
        return KestrelPhysics.approach(old,target,swift?2.8:1.5);
    }
    public static double climb(double pitch,double speed,double maxAscent){
        return clamp(-Math.tan(Math.toRadians(pitch))*Math.max(0,speed),-.65,maxAscent);
    }
    public static double podAngle(double old,double target,double pitch,double bank,double g,double rate){
        double rollSupport=Math.max(.01,Math.cos(Math.toRadians(bank)));
        double allowed=Math.toDegrees(Math.acos(clamp(KestrelPhysics.gravity(g)*1.2/(KestrelPhysics.MAX_ACCEL*rollSupport),0,1)));
        double local=clamp(clamp(target,-allowed,allowed)-pitch,-60,60);
        double next=KestrelPhysics.approach(old,local,rate);
        return clamp(clamp(next+pitch,-allowed,allowed)-pitch,-60,60);
    }
    public static double effectiveAngle(double pod,double pitch,double bank){
        return Math.toDegrees(Math.acos(clamp(Math.cos(Math.toRadians(pod+pitch))*Math.cos(Math.toRadians(bank)),-1,1)));
    }
    public static double bank(double old,double desired,double clearance,boolean swift){
        return KestrelPhysics.approach(old,desired*blend(clearance),swift?2.5:1.4);
    }
    /** Conservative symmetric X/Z extents and true vertical limits about the same pivots as the mesh. */
    public static double[] bounds(double width,double length,double height,double eyeY,double eyeZ,double pitch,double bank){
        double x=width,z=length,lo=0,hi=height;
        double a=Math.toRadians(-pitch),c=Math.cos(a),s=Math.sin(a),r=Math.toRadians(bank),C=Math.cos(r),S=Math.sin(r);
        for(double X:new double[]{-width,width})for(double Y:new double[]{0,height})for(double Z:new double[]{-length,length}){
            double yy=Y-21.0/16,xx=X*C-yy*S;
            yy=21.0/16+X*S+yy*C;
            double py=eyeY+(yy-eyeY)*c-(Z-eyeZ)*s,pz=eyeZ+(yy-eyeY)*s+(Z-eyeZ)*c;
            x=Math.max(x,Math.abs(xx));z=Math.max(z,Math.abs(pz));lo=Math.min(lo,py);hi=Math.max(hi,py);
        }
        return new double[]{x,z,lo,hi};
    }
}
