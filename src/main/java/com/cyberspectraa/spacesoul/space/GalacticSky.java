package com.cyberspectraa.spacesoul.space;

/** Original deterministic directional sky art, not an observed star catalogue.
 * The approximate galactic plane is fixed in the Solar System frame. */
public final class GalacticSky {
    private static final double NX=.28/Math.sqrt(.28*.28+.83*.83+.48*.48),
        NY=.83/Math.sqrt(.28*.28+.83*.83+.48*.48),
        NZ=.48/Math.sqrt(.28*.28+.83*.83+.48*.48);
    // A direction in the plane toward the stylised central bulge.
    private static final double CX=-NZ/Math.hypot(NX,NZ),CZ=NX/Math.hypot(NX,NZ);
    public static double latitude(double x,double y,double z){return x*NX+y*NY+z*NZ;}
    public static double band(double x,double y,double z){
        double l=latitude(x,y,z);return Math.exp(-l*l*42);
    }
    public static int color(double x,double y,double z){
        double length=Math.sqrt(x*x+y*y+z*z);
        if(!Double.isFinite(length)||length<1e-12)return 0x02040a;
        x/=length;y/=length;z/=length;
        double lat=latitude(x,y,z),core=Math.pow(Math.max(0,x*CX+z*CZ),5);
        double broad=Math.exp(-lat*lat*(38-19*core));
        double cloud=noise(x,y,z,6,19)*.54+noise(x,y,z,15,31)*.29+noise(x,y,z,35,57)*.17;
        double laneOffset=(noise(x,y,z,8,101)-.5)*.18;
        double lane=Math.exp(-Math.pow((lat+laneOffset)*28,2));
        double split=Math.exp(-Math.pow((lat-laneOffset*.6-.045)*44,2));
        double dust=1-(.53+.27*core)*lane-.13*split;
        double glow=broad*Math.max(.12,dust)*(.25+.75*cloud)*(.6+.9*core);
        double knots=broad*smooth(.48,.82,noise(x,y,z,21,81))*(.45+.55*core);
        double cool=Math.exp(-lat*lat*21)*smooth(.58,.83,noise(x,y,z,4,88))*(1-core*.7);
        return rgb(2+glow*(39+35*core)+knots*24+cool*8,
                   3+glow*(43+21*core)+knots*22+cool*14,
                   7+glow*(59-8*core)+knots*25+cool*25);
    }
    private static double smooth(double a,double b,double n){double t=Math.max(0,Math.min(1,(n-a)/(b-a)));return t*t*(3-2*t);}
    private static double noise(double x,double y,double z,double scale,int seed){
        x*=scale;y*=scale;z*=scale;int ix=(int)Math.floor(x),iy=(int)Math.floor(y),iz=(int)Math.floor(z);
        double a=smooth(0,1,x-ix),b=smooth(0,1,y-iy),c=smooth(0,1,z-iz),v=0;
        for(int i=0;i<2;i++)for(int j=0;j<2;j++)for(int k=0;k<2;k++)
            v+=hash(ix+i,iy+j,iz+k,seed)*(i==0?1-a:a)*(j==0?1-b:b)*(k==0?1-c:c);
        return v;
    }
    private static double hash(int x,int y,int z,int seed){
        long n=x*73428767L^y*912931L^z*19349663L^seed*83492791L;
        n^=n>>>33;n*=0xff51afd7ed558ccdL;n^=n>>>33;n*=0xc4ceb9fe1a85ec53L;n^=n>>>33;
        return (n>>>11)*0x1.0p-53;
    }
    private static int channel(double x){return (int)Math.max(0,Math.min(255,Math.round(x)));}
    private static int rgb(double r,double g,double b){return channel(r)<<16|channel(g)<<8|channel(b);}
    private GalacticSky(){}
}
