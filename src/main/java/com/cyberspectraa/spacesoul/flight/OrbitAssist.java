package com.cyberspectraa.spacesoul.flight;

/** Gameplay capture envelopes, measured from a body's actual cube surface.
 * Hysteresis prevents flickering between orbital and independent travel.
 * Not a Newtonian gravity or orbital trajectory solver.
 */
public final class OrbitAssist {
    public static double captureRange(double half){
        return Math.max(600000,Math.min(20000000,half*.30));
    }
    public static double releaseRange(double half){return captureRange(half)*1.45;}
    public static boolean canCapture(double gap,double half){return gap>=0&&gap<=captureRange(half);}
    public static boolean shouldRelease(double gap,double half){return !Double.isFinite(gap)||gap>releaseRange(half);}
    private OrbitAssist(){}
}
