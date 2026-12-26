package com.cyberspectraa.spacesoul.flight;
/** Shared manual cruise policy; no client-provided speed or coordinates. */
public final class AdaptiveCruise {
    public static final int FORWARD=1,BACK=2,LEFT=4,RIGHT=8,UP=16,DOWN=32,BOOST=64,ASSIST=128;
    public static boolean valid(int mask){return mask>=0&&mask<=255;}
    public static int axis(int mask,int positive,int negative){return ((mask&positive)!=0?1:0)-((mask&negative)!=0?1:0);}
    public static boolean moving(int mask){return axis(mask,FORWARD,BACK)!=0||axis(mask,LEFT,RIGHT)!=0||axis(mask,UP,DOWN)!=0;}
    public static boolean forwardOnly(int mask){return axis(mask,FORWARD,BACK)==1&&axis(mask,LEFT,RIGHT)==0&&axis(mask,UP,DOWN)==0;}
    public static double maximum(int mask){return (mask&BOOST)!=0?29979245800.0:8993773740.0;}
    public static double orbitLimit(double gap){return Math.max(10000,Math.max(0,gap)*2.0);}
    public static double accelerate(double previous,double cap){
        if(!Double.isFinite(previous)||previous<0)previous=0;
        if(!Double.isFinite(cap)||cap<=0)return 0;
        return Math.min(cap,previous+Math.max(25000,previous*.24));
    }
    public static double assistWeight(double dot){
        double t=Math.max(0,Math.min(1,(dot-.985)/(.999-.985)));
        return .85*t*t*(3-2*t);
    }
    public static double leadTicks(double gap,double speed){return Math.max(1,Math.min(12,20*Math.max(0,gap)/Math.max(10000,speed)));}
    private AdaptiveCruise(){}
}
