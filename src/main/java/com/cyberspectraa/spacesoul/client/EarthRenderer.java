package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.space.EarthPlanet;
import com.cyberspectraa.spacesoul.space.SolarSystem;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import static com.cyberspectraa.spacesoul.client.SpaceVisualMath.*;

/** Original pixel-style planet material, separate cloud and atmospheric layers. */
public final class EarthRenderer {
    private static final int DETAIL = 96;
    private static final int CLOUD_DETAIL = 64;
    private static final Vec3[] NORMALS = {
            new Vec3(0,0,-1), new Vec3(0,0,1), new Vec3(-1,0,0),
            new Vec3(1,0,0), new Vec3(0,-1,0), new Vec3(0,1,0)
    };
    private static final int[][] SURFACE = generateSurface();
    private static final int[][] CLOUDS=generateClouds(0);

    private EarthRenderer() {}

    static void render(Matrix4f view, Vec3 camera,long day,float partial,float time) {
        SolarSystem.Frame orientation=SolarSystem.earthFrame(day,partial);
        Vec3 relative = EarthPlanet.CENTER.subtract(camera);
        Vec3 localEye=orientation.toLocal(relative.scale(-1));
        Vec3 light=orientation.toLocal(SolarSystem.sunDirection(day,partial));
        double half = EarthPlanet.HALF_EDGE;
        double scale = Math.min(1.0, 24.0/(relative.length()+Math.sqrt(3)*half*1.06));
        if (Math.max(Math.abs(localEye.x), Math.max(Math.abs(localEye.y), Math.abs(localEye.z))) <= half) return;
        if(com.cyberspectraa.spacesoul.space.CloseBodyGeometry.near(localEye.x,localEye.y,localEye.z,half)){
            CloseBodyRenderer.render(view,localEye,half,false,light,orientation::toSpace,1,SURFACE,DETAIL);return;
        }
        Matrix4f bodyView=new Matrix4f(view).translate((float)(relative.x*scale),(float)(relative.y*scale),(float)(relative.z*scale))
                .rotateX((float)SolarSystem.EARTH_AXIS_TILT).rotateY((float)SolarSystem.earthSpin(day,partial));
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        // Outer-to-inner silhouettes leave a thin blue limb around the opaque cube.
        for (int i = 8; i >= 1; i--) {
            double extent = half + i*12000;
            drawShell(bodyView, localEye, light, scale, extent, 1, null, 0x3389ec, 8 + (8-i)*4);
        }
        RenderSystem.disableBlend();
        double range=relative.length()/half;
        int resolution = range > 15 ? 24 : range > 6 ? 32 : 48;
        drawShell(bodyView, localEye, light, scale, half, resolution, SURFACE, 0, 255);

        // Reuse the original cloud field rather than rebuilding procedural noise on the render thread.
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        drawShell(bodyView, localEye, light, scale, half+12000, resolution == 24 ? 16 : 32,
                CLOUDS, 0, -1);
        RenderSystem.disableBlend();
    }

    private static void drawShell(Matrix4f view, Vec3 fromCenter,Vec3 light,double scale, double extent,
                                  int res, int[][] colors, int constant, int alpha) {
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        int emitted = 0;
        
        int sourceRes = colors == SURFACE ? DETAIL : CLOUD_DETAIL;
        Matrix4f shellView=new Matrix4f(view).scale((float)(extent*scale));
        for (int face = 0; face < 6; face++) {
            if (NORMALS[face].dot(fromCenter) <= extent) continue;
            for (int y = 0; y < res; y++) for (int x = 0; x < res; x++) {
                double u = -1+2.0*x/res, v = -1+2.0*y/res, step=2.0/res;
                Vec3 normal = face(face,u+step*.5,v+step*.5).normalize();
                int rgb = colors == null ? shade(constant,.4+.6*smooth(-.4,.8,normal.dot(light)))
                        : colors[face][(y*sourceRes/res)*sourceRes+x*sourceRes/res];
                int a = alpha < 0 ? (rgb >>> 24) : alpha;
                if (a == 0) continue;
                if(colors!=null){
                    double illumination=.11+.89*smooth(-.24,.75,normal.dot(light));
                    rgb=shade(rgb,illumination*(.86+.14*smooth(-1,1,NORMALS[face].dot(light))));
                    if(colors==SURFACE && illumination<.3 && ((x*73+y*131+face*47)&255)>245 && ((colors[face][(y*sourceRes/res)*sourceRes+x*sourceRes/res]>>8)&255)>65)
                        rgb=mix(rgb,0xffc276,.38);
                }
                put(buffer,shellView,face(face,u,v),rgb,a);
                put(buffer,shellView,face(face,u+step,v),rgb,a);
                put(buffer,shellView,face(face,u+step,v+step),rgb,a);
                put(buffer,shellView,face(face,u,v+step),rgb,a);
                emitted++;
            }
        }
        if (emitted > 0) BufferUploader.drawWithShader(buffer.end());
        else buffer.end().release();
    }

    private static void put(BufferBuilder b, Matrix4f view, Vec3 p,int color,int alpha) {
        b.vertex(view,(float)p.x,(float)p.y,(float)p.z)
                .color((color>>16)&255,(color>>8)&255,color&255,alpha).endVertex();
    }

    static int atlasColor(int face,double u,double v){
        int x=(int)clamp((u+1)*DETAIL*.5,0,DETAIL-1),y=(int)clamp((v+1)*DETAIL*.5,0,DETAIL-1);
        return SURFACE[face][y*DETAIL+x];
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
