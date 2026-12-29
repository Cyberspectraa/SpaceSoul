package com.cyberspectraa.spacesoul.ship;
/** Inverse hull transform and the three approved model's small physical displays. */
public final class SwiftPanel {
    public static NomadPanel.Panel hit(double ox,double oy,double oz,double dx,double dy,double dz,double yaw,float pitch){
        double a=Math.toRadians(yaw-180),c=Math.cos(a),s=Math.sin(a);
        double x=(ox*c+oz*s)*16,y=oy*16,z=(-ox*s+oz*c)*16;
        double u=(dx*c+dz*s)*16,v=dy*16,w=(-dx*s+dz*c)*16;
        a=Math.toRadians(pitch);c=Math.cos(a);s=Math.sin(a);
        double ey=SwiftFit.EYE_Y*16,ez=SwiftFit.EYE_Z*16,py=y-ey,pz=z-ez;
        y=py*c-pz*s+ey;z=py*s+pz*c+ez;double vy=v*c-w*s;w=v*s+w*c;v=vy;
        if(w>=-1e-6)return NomadPanel.Panel.NONE;
        double t=(-29.32-z)/w,hx=x+t*u,hy=y+t*v;
        if(t<0||t>4||hy<20.992||hy>24.768)return NomadPanel.Panel.NONE;
        for(int i=0;i<3;i++){double left=-7.776+i*5.44;if(hx>=left&&hx<=left+4.672)return NomadPanel.Panel.values()[i+1];}
        return NomadPanel.Panel.NONE;
    }
    private SwiftPanel(){}
}
