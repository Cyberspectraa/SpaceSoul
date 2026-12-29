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
        // Inverse of the renderer's 180-yaw world rotation, then inverse screen tilt.
        double a=Math.toRadians(shipYaw-180),c=Math.cos(a),s=Math.sin(a);
        double x=(ox*c+oz*s)*16,y=oy*16,z=(-ox*s+oz*c)*16;
        double u=(dx*c+dz*s)*16,v=dy*16,w=(-dx*s+dz*c)*16;
        // Undo the hull's pitch about the nominal eye before the screen tilt.
        double ey=NomadHelm.EYE_Y*16,ez=NomadHelm.EYE_Z*16;
        a=Math.toRadians(hullPitch);c=Math.cos(a);s=Math.sin(a);
        double hy0=y-ey,hz0=z-ez;
        y=hy0*c-hz0*s+ey;z=hy0*s+hz0*c+ez;
        double v0=v*c-w*s;w=v*s+w*c;v=v0;
        a=Math.toRadians(-ANGLE);c=Math.cos(a);s=Math.sin(a);
        double py=y-PIVOT_Y,pz=z-PIVOT_Z;
        y=py*c-pz*s+PIVOT_Y;z=py*s+pz*c+PIVOT_Z;
        double vy=v*c-w*s;w=v*s+w*c;v=vy;
        if(w>=-1e-6)return Panel.NONE;
        double t=(FACE_Z-z)/w;
        if(t<0||t>4)return Panel.NONE;
        double hx=x+t*u,hy=y+t*v;
        if(hy<BOTTOM||hy>TOP)return Panel.NONE;
        for(int i=0;i<X.length;i++)if(hx>=X[i][0]&&hx<=X[i][1])return Panel.values()[i+1];
        return Panel.NONE;
    }
    public static boolean interactive(boolean space,boolean automatic,boolean enabled,double speed){
        return !automatic&&(space?!enabled:Math.abs(speed)<.5);
    }
    private NomadPanel(){}
}
