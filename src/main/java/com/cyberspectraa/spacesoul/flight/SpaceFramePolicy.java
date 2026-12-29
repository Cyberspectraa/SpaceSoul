package com.cyberspectraa.spacesoul.flight;

/** Temporary private-frame geometry. The positive-X, negative-Z quadrant is
 * separate from old player anchors and retired asteroid sites. No celestial
 * identity is inferred from a local Minecraft chunk coordinate. */
public final class SpaceFramePolicy {
    public static final int SIDE=256,COUNT=SIDE*SIDE,SPACING=65536;
    public static final double CONTACT_RANGE=320,DEPARTURE_DISTANCE=256;
    public static final int PROBE_INTERVAL=20;
    public static boolean validSlot(int slot){return slot>=0&&slot<COUNT;}
    public static double x(int slot){return ((slot%SIDE)+1)*(double)SPACING+.5;}
    public static double z(int slot){return -((slot/SIDE)+1)*(double)SPACING+.5;}
    /** Return a slot only for an actual reserved anchor, not a nearby rounded point. */
    public static int slotAt(double x,double z){
        if(!Double.isFinite(x)||!Double.isFinite(z))return -1;
        double cx=(x-.5)/SPACING-1,cz=(.5-z)/SPACING-1;
        if(cx<0||cx>=SIDE||cz<0||cz>=SIDE||cx!=Math.rint(cx)||cz!=Math.rint(cz))return -1;
        return (int)cz*SIDE+(int)cx;
    }
    public static double accumulate(double travelled,double acceptedAdvance){
        return Math.min(DEPARTURE_DISTANCE,Math.max(0,travelled)+Math.max(0,acceptedAdvance));
    }
    public static boolean probe(double travelled,double speed,int elapsed){
        return speed>0&&travelled>=DEPARTURE_DISTANCE&&elapsed>=PROBE_INTERVAL;
    }
    public static double rebase(double offset,double oldLocal,double newLocal){
        return (offset+oldLocal)-newLocal;
    }
    private SpaceFramePolicy(){}
}
