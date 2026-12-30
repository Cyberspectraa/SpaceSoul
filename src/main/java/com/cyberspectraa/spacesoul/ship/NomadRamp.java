package com.cyberspectraa.spacesoul.ship;
/** R2 ramp, model units. Pivot (0,14.4,90.72). */
public final class NomadRamp {
    public static final double OPEN=.95,WIDTH=28.64,START=89.92,END=126.80,DECK=14.4,ANGLE=110.5,SWEEP_END=128.40;
    public static final int STEPS=9;
    public static double surface(double z){double a=Math.toRadians(ANGLE);return 14.4+Math.cos(a)/Math.sin(a)*(z-90.72)+1.28/Math.sin(a);}
    public static double start(int i){return START+(END-START)*i/STEPS;}
    public static double top(int i){return Math.max(.48,Math.min(DECK,surface(start(i)+(END-START)/STEPS*.5)));}
    private NomadRamp(){}
}
