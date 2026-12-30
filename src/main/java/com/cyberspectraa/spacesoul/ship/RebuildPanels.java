package com.cyberspectraa.spacesoul.ship;
/** Three display planes derived from the approved curved CRT endpoints, model units.
 * A very shallow front plane carries live text, not the preview's fake telemetry. */
public final class RebuildPanels {
    public static final double[][][] SWIFT={{{-11.00912,33.542848,-19.064},{-5.19248,33.925952,-20.6992},{-11.00912,36.613504,-19.7552}},{{-3.005264,33.9968,-21.0016},{3.005264,33.9968,-21.0016},{-3.005264,37.3664,-21.6928}},{{5.19248,33.925952,-20.6992},{11.00912,33.542848,-19.064},{5.19248,37.248896,-21.3904}}};
    public static final double[][][] NOMAD={{{-13.264,30.982848,-87.384},{-6.256,31.365952,-89.0192},{-13.264,34.053504,-88.0752}},{{-3.6208,31.4368,-89.3216},{3.6208,31.4368,-89.3216},{-3.6208,34.8064,-90.0128}},{{6.256,31.365952,-89.0192},{13.264,30.982848,-87.384},{6.256,34.688896,-89.7104}}};
    public static double[][] corners(boolean swift,int screen){return (swift?SWIFT:NOMAD)[screen];}
    public static NomadPanel.Panel panel(int i){return switch(i){case 0->NomadPanel.Panel.COMMS;case 1->NomadPanel.Panel.FLIGHT;default->NomadPanel.Panel.NAVIGATION;};}
    private static double[] sub(double[] a,double[] b){return new double[]{a[0]-b[0],a[1]-b[1],a[2]-b[2]};}
    private static double dot(double[] a,double[] b){return a[0]*b[0]+a[1]*b[1]+a[2]*b[2];}
    private static double[] cross(double[] a,double[] b){return new double[]{a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]};}
    public static NomadPanel.Panel hit(boolean swift,double ox,double oy,double oz,double dx,double dy,double dz,double yaw,float pitch){
        double a=Math.toRadians(yaw-180),c=Math.cos(a),s=Math.sin(a);
        double x=(ox*c+oz*s)*16,y=oy*16,z=(-ox*s+oz*c)*16,u=(dx*c+dz*s)*16,v=dy*16,w=(-dx*s+dz*c)*16;
        double ey=(swift?SwiftFit.EYE_Y:NomadHelm.EYE_Y)*16,ez=(swift?SwiftFit.EYE_Z:NomadHelm.EYE_Z)*16;
        a=Math.toRadians(pitch);c=Math.cos(a);s=Math.sin(a);
        double py=y-ey,pz=z-ez;y=ey+py*c-pz*s;z=ez+py*s+pz*c;double vv=v*c-w*s;w=v*s+w*c;v=vv;
        double[] origin={x,y,z},d={u,v,w};double closest=4;NomadPanel.Panel result=NomadPanel.Panel.NONE;
        for(int i=0;i<3;i++){
            double[][] q=corners(swift,i);double[] right=sub(q[1],q[0]),up=sub(q[2],q[0]),normal=cross(right,up);
            double denom=dot(d,normal);if(denom>=-1e-8)continue;
            double t=dot(sub(q[0],origin),normal)/denom;if(!(t>=0&&t<closest))continue;
            double[] h={x+t*u-q[0][0],y+t*v-q[0][1],z+t*w-q[0][2]};
            double rr=dot(right,right),uu=dot(up,up),ru=dot(right,up),det=rr*uu-ru*ru;
            double rx=(dot(h,right)*uu-dot(h,up)*ru)/det,uy=(dot(h,up)*rr-dot(h,right)*ru)/det;
            if(rx>=-.001&&rx<=1.001&&uy>=-.001&&uy<=1.001){closest=t;result=panel(i);}
        }
        return result;
    }
    private RebuildPanels(){}
}
