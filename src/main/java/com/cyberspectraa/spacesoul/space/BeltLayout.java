package com.cyberspectraa.spacesoul.space;
import java.util.Arrays;

/** Sun-relative, stable annular mining regions. No orbital phase for the belt itself. */
public final class BeltLayout {
    public static final int SECTORS=24,BANDS=3,COUNT=SECTORS*BANDS,LEGACY=38;
    public static int cell(double x,double z,double inner,double outer){
        double angle=Math.atan2(z,x);
        if(angle<0)angle+=2*Math.PI;
        int sector=Math.min(SECTORS-1,(int)(angle*SECTORS/(2*Math.PI)));
        int band=Math.max(0,Math.min(BANDS-1,(int)Math.floor((Math.hypot(x,z)-inner)/(outer-inner)*BANDS)));
        return band*SECTORS+sector;
    }
    public static double angle(int cell){return (cell%SECTORS+.5)*2*Math.PI/SECTORS;}
    public static double radius(int cell,double inner,double outer){return inner+(outer-inner)*(cell/SECTORS+.5)/BANDS;}
    public static boolean contains(double x,double y,double z,double inner,double outer,double height){
        double r=Math.hypot(x,z);return r>=inner&&r<=outer&&Math.abs(y)<=height;
    }
    /** Earliest segment intersection with annular slab, including a step crossing the entire ring. */
    public static double entry(double x,double y,double z,double dx,double dy,double dz,double inner,double outer,double height){
        double[] cuts=new double[8];int n=0;cuts[n++]=0;cuts[n++]=1;
        double a=dx*dx+dz*dz,b=2*(x*dx+z*dz);
        if(a>0)for(double radius:new double[]{inner,outer}){
            double c=x*x+z*z-radius*radius,disc=b*b-4*a*c;
            if(disc>=0){double root=Math.sqrt(disc);double t=(-b-root)/(2*a),u=(-b+root)/(2*a);
                if(t>0&&t<1)cuts[n++]=t;if(u>0&&u<1)cuts[n++]=u;}
        }
        if(Math.abs(dy)>1e-12)for(double boundary:new double[]{-height,height}){
            double t=(boundary-y)/dy;if(t>0&&t<1)cuts[n++]=t;
        }
        Arrays.sort(cuts,0,n);
        for(int i=0;i<n;i++){
            double t=cuts[i];
            if(contains(x+dx*t,y+dy*t,z+dz*t,inner,outer,height))return t;
            if(i+1<n){double m=(t+cuts[i+1])*.5;
                if(contains(x+dx*m,y+dy*m,z+dz*m,inner,outer,height))return t;}
        }
        return -1;
    }
    private BeltLayout(){}
}
