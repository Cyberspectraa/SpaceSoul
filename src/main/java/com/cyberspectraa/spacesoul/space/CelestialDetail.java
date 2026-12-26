package com.cyberspectraa.spacesoul.space;

import java.util.Arrays;

/** Pure screen-space detail policy. Angular sizes preserve the physical cube extent.
 * Bounded meshes and fixed detail bands keep the render cost predictable. */
public final class CelestialDetail {
    public static final int MAX_AXIS=113;
    public static double focalPixels(int height,double projectionY){
        if(height<=0||!Double.isFinite(projectionY)||projectionY<=0)return 500;
        return Math.max(100,Math.min(8000,height*projectionY*.5));
    }
    public static double diameterPixels(double half,double distance,double focal){
        if(!(half>0)||!Double.isFinite(distance)||!Double.isFinite(focal)||focal<=0)return 0;
        double ratio=Math.min(.999,Math.sqrt(3)*half/Math.max(half,distance));
        return Math.min(16000,2*focal*ratio/Math.sqrt(1-ratio*ratio));
    }
    public static int grid(double pixels){
        if(pixels<2)return 1;
        if(pixels<16)return 4;
        if(pixels<48)return 8;
        if(pixels<120)return 16;
        if(pixels<280)return 24;
        if(pixels<600)return 40;
        return 48;
    }
    public static boolean unresolved(double pixels){return pixels<1.5;}
    /** Add logarithmic subdivisions around the projected eye only near a face.
     * Shared boundaries stay exactly at -1 and 1; arrays never exceed MAX_AXIS. */
    public static double[] axis(int grid,double coordinate,double gap){
        grid=Math.max(1,Math.min(48,grid));
        double[] values=new double[MAX_AXIS];int count=0;
        for(int i=0;i<=grid;i++)values[count++]=-1+2.0*i/grid;
        if(gap>0&&gap<.12&&coordinate>-1.25&&coordinate<1.25){
            values[count++]=Math.max(-1,Math.min(1,coordinate));
            double d=Math.max(1e-12,gap*.25);
            for(int i=0;i<31&&d<3;i++,d*=2.0){
                if(coordinate-d>-1&&coordinate-d<1)values[count++]=coordinate-d;
                if(coordinate+d>-1&&coordinate+d<1)values[count++]=coordinate+d;
            }
        }
        Arrays.sort(values,0,count);
        int n=1;
        for(int i=1;i<count;i++)if(values[i]-values[n-1]>1e-13)values[n++]=values[i];
        values[0]=-1;values[n-1]=1;
        return Arrays.copyOf(values,n);
    }
    /** Same directional lighting for every body, avoiding a completely flat face or a glowing night side. */
    public static double light(double radialDot,double faceDot){
        double t=Math.max(0,Math.min(1,(radialDot+.025)/.825));
        double f=Math.max(0,Math.min(1,(faceDot+1)*.5));
        return .045+.955*t*t*(3-2*t)*(.82+.18*f);
    }
    private CelestialDetail(){}
}
