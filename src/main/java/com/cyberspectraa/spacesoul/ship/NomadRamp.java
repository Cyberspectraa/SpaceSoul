package com.cyberspectraa.spacesoul.ship;
/** Model-unit treads matching the Blockline R2 ramp, pivot (0,14.72,76.48). */
public final class NomadRamp {
    public static final double OPEN=.95,WIDTH=23.36,START=73.8,END=109.08,DECK=15.36,ANGLE=111.5;
    // The outermost corner travels farther rearward near 90 degrees than at full deployment.
    // Conservative bound: pivot Z + max vertex radius = 111.383713627... model units.
    public static final double SWEEP_END=111.40;
    public static final int STEPS=8;
    public static double surface(double z){
        double a=Math.toRadians(ANGLE);
        return 14.72+Math.cos(a)/Math.sin(a)*(z-76.48)+1.52/Math.sin(a);
    }
    public static double start(int i){return START+(END-START)*i/STEPS;}
    public static double top(int i){return Math.max(.7,Math.min(DECK,surface(start(i)+(END-START)/STEPS*.5)));}
    private NomadRamp(){}
}
