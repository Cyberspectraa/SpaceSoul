package com.cyberspectraa.spacesoul.space;

/** Map physical radial extents to square bands without exaggerating corner distance.
 * Radii are in metres. The inner square must clear the planetary cube.
 */
public final class RingGeometry {
    public static double squareEdge(double radius,double inner,double outer,double half){
        double maxEdge=outer/Math.sqrt(2);
        double minEdge=Math.max(inner/Math.sqrt(2),half*1.08);
        if(!(outer>inner&&minEdge<maxEdge))throw new IllegalArgumentException("Ring cannot clear cube");
        double t=Math.max(0,Math.min(1,(radius-inner)/(outer-inner)));
        return minEdge+(maxEdge-minEdge)*t;
    }
    public static double cornerRadius(double edge){return edge*Math.sqrt(2);}
    public static double moonClearance(double outerEdge,double orbitRadius,double eccentricity,double moonHalf){
        return orbitRadius*(1-eccentricity)-moonHalf*Math.sqrt(3)-cornerRadius(outerEdge);
    }
    /** Thin bands should not become opaque horizon-wide sheets when viewed edge-on. */
    public static double opacity(double normalDot){
        return .20+.80*Math.sqrt(Math.max(0,Math.min(1,Math.abs(normalDot))));
    }
    private RingGeometry(){}
}
