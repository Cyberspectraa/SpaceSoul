package com.cyberspectraa.spacesoul.ship;

/** Shared dashboard coordinates, 16 model units per block. A ray is tested against
 * the actual tilted screen face rather than the broad vehicle hitbox. */
public final class NomadPanel {
    public enum Panel {NONE,COMMS,NAVIGATION,FLIGHT}
    public static final double PIVOT_Y=0,PIVOT_Z=0,ANGLE=0;
    public static final double FACE_Z=-63.55,BOTTOM=28.08,TOP=33.84;
    public static final double[][] X={{-18.928,-7.952},{-5.488,5.488},{7.952,18.928}};
    public static Panel hit(double ox,double oy,double oz,double dx,double dy,double dz,double shipYaw){
        return hit(ox,oy,oz,dx,dy,dz,shipYaw,0);
    }
    public static Panel hit(double ox,double oy,double oz,double dx,double dy,double dz,double shipYaw,float hullPitch){
        return RebuildPanels.hit(false,ox,oy,oz,dx,dy,dz,shipYaw,hullPitch);
    }
    public static boolean interactive(boolean space,boolean automatic,boolean enabled,double speed){
        return !automatic&&(space?!enabled:Math.abs(speed)<.5);
    }
    private NomadPanel(){}
}
