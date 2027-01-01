package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.space.EarthPlanet;
import com.cyberspectraa.spacesoul.space.SolarSystem;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import static com.cyberspectraa.spacesoul.client.SpaceVisualMath.*;

/** Original pixel-style planet material, separate cloud and atmospheric layers. */
public final class EarthRenderer {
    private static final int DETAIL = 96;
    private static final int CLOUD_DETAIL = 64;
    private static final int[][] SURFACE = generateSurface();
    private static final int[][] CLOUDS=generateClouds(0);

    private EarthRenderer() {}

    static void render(Matrix4f view, Vec3 camera,long day,float partial,float time) {
        SolarSystem.Frame orientation=SolarSystem.earthFrame(day,partial);
        Vec3 relative = EarthPlanet.CENTER.subtract(camera);
        Vec3 localEye=orientation.toLocal(relative.scale(-1));
        Vec3 light=orientation.toLocal(SolarSystem.sunDirection(day,partial));
        double half = EarthPlanet.HALF_EDGE;
        if (Math.max(Math.abs(localEye.x), Math.max(Math.abs(localEye.y), Math.abs(localEye.z))) <= half) return;
        double pixels=CloseBodyRenderer.pixels(half,relative.length());
        if(com.cyberspectraa.spacesoul.space.CelestialDetail.unresolved(pixels)){
            double phase=(1+light.dot(localEye.normalize()))*.5;
            CloseBodyRenderer.point(view,relative,0x69a8cb,.2+.8*Math.sqrt(Math.max(0,phase)));return;
        }
        // Atmosphere, surface and clouds all use the same body frame and projection.
        int grid=CloseBodyRenderer.grid(half,relative.length());
        for(int i=6;i>=1;i--)
            CloseBodyRenderer.layer(view,localEye,half+i*16000,false,light,orientation::toSpace,false,1,null,1,0x3389ec,8+(6-i)*5,4);
        CloseBodyRenderer.layer(view,localEye,half,false,light,orientation::toSpace,false,1,SURFACE,DETAIL,0,255,grid);
        CloseBodyRenderer.layer(view,localEye,half+12000,false,light,orientation::toSpace,false,1,CLOUDS,CLOUD_DETAIL,0,-1,Math.min(32,grid));
    }

    static void compressed(Matrix4f view,Vec3 relative,double half,Vec3 light){
        Vec3 eye=relative.scale(-1);
        if(Math.max(Math.abs(eye.x),Math.max(Math.abs(eye.y),Math.abs(eye.z)))<=half)return;
        double pixels=CloseBodyRenderer.pixels(half,relative.length());
        if(com.cyberspectraa.spacesoul.space.CelestialDetail.unresolved(pixels)){
            CloseBodyRenderer.point(view,relative,0x69a8cb,.55);return;
        }
        int grid=CloseBodyRenderer.grid(half,relative.length());
        CloseBodyRenderer.layer(view,eye,half*1.018,false,light,java.util.function.UnaryOperator.identity(),false,1,null,1,0x3389ec,30,4);
        CloseBodyRenderer.layer(view,eye,half,false,light,java.util.function.UnaryOperator.identity(),false,1,SURFACE,DETAIL,0,255,grid);
        CloseBodyRenderer.layer(view,eye,half*1.003,false,light,java.util.function.UnaryOperator.identity(),false,1,CLOUDS,CLOUD_DETAIL,0,-1,Math.min(32,grid));
    }
    static int atlasColor(int face,double u,double v){
        return CloseBodyRenderer.sample(SURFACE,DETAIL,face,u,v);
    }
    private static int[][] generateSurface() {
        int[][] result = new int[6][DETAIL*DETAIL];
        for (int face=0;face<6;face++) for (int y=0;y<DETAIL;y++) for (int x=0;x<DETAIL;x++) {
            Vec3 p=face(face,-1+2.0*(x+.5)/DETAIL,-1+2.0*(y+.5)/DETAIL).normalize();
            double land=fractal(p,3.3,82)+.12*(field(p,1.9,42)-.5);
            double detail=field(p,75,53), mountains=fractal(p,15,93);
            double latitude=Math.abs(p.y);
            int color;
            if (latitude>.89+(field(p,11,7)-.5)*.10) color=mix(0xa9cedf,0xf6fbff,detail);
            else if (land<.49) {
                color=mix(0x12386d,0x247bb4,smooth(.26,.49,land));
                if (land>.472) color=mix(color,0x35aeb5,smooth(.472,.49,land)*.75);
            } else if (land<.505) color=mix(0xacaa68,0x628842,detail);
            else {
                double arid=smooth(.50,.75,fractal(p,7,67))*(1-smooth(.35,.73,latitude));
                color=mix(0x387245,0x739b48,detail);
                color=mix(color,0xc0a16b,arid*.8);
                if(mountains>.67) color=mix(color,0x9c9c90,smooth(.67,.82,mountains));
                if(latitude>.68 && mountains>.64) color=mix(color,0xe0ebef,.65);
            }
            result[face][y*DETAIL+x]=color;
        }
        return result;
    }

    private static int[][] generateClouds(int frame) {
        int[][] result=new int[6][CLOUD_DETAIL*CLOUD_DETAIL];
        double angle=frame*.003;
        double cs=Math.cos(angle), sn=Math.sin(angle);
        for(int face=0;face<6;face++) for(int y=0;y<CLOUD_DETAIL;y++) for(int x=0;x<CLOUD_DETAIL;x++) {
            Vec3 p=face(face,-1+2.0*(x+.5)/CLOUD_DETAIL,-1+2.0*(y+.5)/CLOUD_DETAIL).normalize();
            Vec3 q=new Vec3(p.x*cs-p.z*sn,p.y,p.x*sn+p.z*cs);
            double cover=fractal(q,12,159)+.08*field(q,37,192);
            double density=smooth(.57,.78,cover);
            int a=channel(density*188);
            int color=0xe8f4ff;
            result[face][y*CLOUD_DETAIL+x]=(a<<24)|color;
        }
        return result;
    }
}
