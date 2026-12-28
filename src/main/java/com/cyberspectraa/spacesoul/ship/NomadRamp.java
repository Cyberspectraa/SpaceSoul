package com.cyberspectraa.spacesoul.ship;
/** Collision treads derived from the deployed revision-3 inner ramp plane.
 * Model units (16 per metre), pivot (0,19,87), deployed rotation 122 degrees. */
public final class NomadRamp {
    public static final double OPEN=.95,WIDTH=30,START=86,END=119,DECK=19;
    public static final int STEPS=6;
    public static double surface(double z){
        double a=Math.toRadians(122);
        return 19+Math.cos(a)/Math.sin(a)*(z-87)+3.2/Math.sin(a);
    }
    public static double start(int i){return START+(END-START)*i/STEPS;}
    public static double top(int i){return Math.max(.7,surface(start(i)+(END-START)/STEPS*.5));}
    private NomadRamp(){}
}
