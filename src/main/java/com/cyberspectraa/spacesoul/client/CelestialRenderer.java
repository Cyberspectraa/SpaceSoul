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
import java.util.function.UnaryOperator;
import static com.cyberspectraa.spacesoul.client.SpaceVisualMath.*;

/** Actual six-face geometry, shared by space and the surface sky. */
final class CelestialRenderer {
    private static final Vec3[] NORMALS = {
        new Vec3(0,0,-1), new Vec3(0,0,1), new Vec3(-1,0,0),
        new Vec3(1,0,0), new Vec3(0,-1,0), new Vec3(0,1,0)
    };
    private static final int DETAIL = 48;
    private static final int[][] MOON = new int[6][DETAIL*DETAIL];
    private static final int[][] STAR = new int[6][DETAIL*DETAIL];
    private static final Vec3[] CRATERS = new Vec3[36];
    private static final double[] CRATER_SIZE = new double[36];
    static {
        java.util.Random random = new java.util.Random(0x4d4f4f4eL);
        for(int i=0;i<CRATERS.length;i++){
            double y=random.nextDouble()*2-1, a=random.nextDouble()*Math.PI*2, s=Math.sqrt(1-y*y);
            CRATERS[i]=new Vec3(s*Math.cos(a),y,s*Math.sin(a));
            CRATER_SIZE[i]=.045+random.nextDouble()*.16;
        }
        for(int face=0;face<6;face++) for(int y=0;y<DETAIL;y++) for(int x=0;x<DETAIL;x++){
            Vec3 p=face(face,-1+2.0*(x+.5)/DETAIL,-1+2.0*(y+.5)/DETAIL).normalize();
            double maria=smooth(.43,.66,fractal(p,4,215));
            double grain=field(p,90,453);
            double grey=155-58*maria+grain*27;
            for(int i=0;i<CRATERS.length;i++){
                double d=p.distanceTo(CRATERS[i])/CRATER_SIZE[i];
                if(d<1.3) grey+=-28*(1-smooth(.1,.8,d))+32*(smooth(.7,.95,d)-smooth(1.0,1.3,d));
            }
            MOON[face][y*DETAIL+x]=rgb(grey,grey*.98,grey*.95);
            double plasma=fractal(p,12,824);
            STAR[face][y*DETAIL+x]=mix(0xffb849,0xffffe8,smooth(.04,.70,plasma));
        }
    }
    private CelestialRenderer() {}

    static void space(Matrix4f view, Vec3 camera, long day, float partial, float animation) {
        Vec3 sun=SolarSystem.sunCenter(day,partial), moon=SolarSystem.moonCenter(day,partial);
        // Far-to-near ordering preserves opaque silhouette occlusion.
        Vec3[] bodies={sun,moon,EarthPlanet.CENTER};
        Integer[] indices={0,1,2};
        java.util.Arrays.sort(indices,(a,b)->Double.compare(bodies[b].distanceToSqr(camera),bodies[a].distanceToSqr(camera)));
        for(int i:indices){
            if(i==2) EarthRenderer.render(view,camera,day,partial,animation);
            else if(i==0) body(view,sun.subtract(camera),SolarSystem.SUN_HALF_EDGE,true,
                    SolarSystem.sunDirection(day,partial),UnaryOperator.identity(),false,1);
            else {
                SolarSystem.Frame frame=SolarSystem.moonFrame(day,partial);
                body(view,frame.toLocal(moon.subtract(camera)),SolarSystem.MOON_HALF_EDGE,false,
                        frame.toLocal(sun.subtract(moon).normalize()),frame::toSpace,false,1);
            }
        }
    }

    static void surface(Matrix4f view, long day, float partial, double skyAngle, float visibility) {
        if(visibility<=.01f)return;
        UnaryOperator<Vec3> transform=v->SolarSystem.surfaceDirection(v,day,partial);
        Vec3 sun=SolarSystem.sunCenter(day,partial), moon=SolarSystem.moonCenter(day,partial);
        Vec3 observer=SolarSystem.surfaceObserver(day,partial);
        Vec3 sunRelative=sun.subtract(observer), moonRelative=moon.subtract(observer);
        double magnification=SolarSystem.SURFACE_SKY_MAGNIFICATION;
        if(transform.apply(sunRelative).normalize().y > -.04)
            body(view,sunRelative,SolarSystem.SUN_HALF_EDGE*magnification,true,
                    SolarSystem.sunDirection(day,partial),transform,true,visibility);
        if(transform.apply(moonRelative).normalize().y > -.04){
            SolarSystem.Frame frame=SolarSystem.moonFrame(day,partial);
            body(view,frame.toLocal(moonRelative),SolarSystem.MOON_HALF_EDGE*magnification,false,
                    frame.toLocal(sun.subtract(moon).normalize()),v->transform.apply(frame.toSpace(v)),true,visibility);
        }
    }

    private static void body(Matrix4f view, Vec3 relative, double half, boolean star,
                             Vec3 light, UnaryOperator<Vec3> transform, boolean surface, float visibility) {
        Vec3 eye=relative.scale(-1);
        if(Math.max(Math.abs(eye.x),Math.max(Math.abs(eye.y),Math.abs(eye.z)))<=half*1.02)return;
        double scale=Math.min(1,22.0/(relative.length()+half*2.1));
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        if(star) for(int i=5;i>=1;i--)
            shell(view,relative,half*(1+i*.10),scale,1,true,light,transform,surface,visibility,
                    0xffad49,9+(5-i)*9);
        int detail=half/relative.length()>.025?DETAIL:12;
        shell(view,relative,half,scale,detail,star,light,transform,surface,visibility,-1,255);
        RenderSystem.disableBlend();
    }

    private static void shell(Matrix4f view,Vec3 relative,double half,double scale,int detail,
                              boolean star,Vec3 light,UnaryOperator<Vec3> transform,boolean surface,
                              float visibility,int fixed,int alpha) {
        BufferBuilder b=Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        int emitted=0;
        Vec3 eye=relative.scale(-1);
        for(int face=0;face<6;face++){
            if(NORMALS[face].dot(eye)<=half)continue;
            for(int y=0;y<detail;y++)for(int x=0;x<detail;x++){
                double step=2.0/detail,u=-1+x*step,v=-1+y*step;
                Vec3 p=face(face,u+step*.5,v+step*.5).normalize();
                int color=fixed>=0?fixed:(star?STAR:MOON)[face][(y*DETAIL/detail)*DETAIL+x*DETAIL/detail];
                double illumination=star?1:smooth(-.025,.8,p.dot(light));
                int a=channel(alpha*visibility);
                if(!star){
                    color=shade(color,.035+.965*illumination);
                    // From the surface an unlit Moon blends with the atmospheric sky.
                    if(surface){
                        a=channel(a*smooth(0,.14,illumination));
                        color=mix(color,0xf2f4ed,illumination*.48);
                    }
                } else if(fixed<0) color=shade(color,.9+.1*smooth(-1,1,p.dot(eye.normalize())));
                if(a==0)continue;
                put(b,view,relative,face(face,u,v),half,scale,transform,color,a);
                put(b,view,relative,face(face,u+step,v),half,scale,transform,color,a);
                put(b,view,relative,face(face,u+step,v+step),half,scale,transform,color,a);
                put(b,view,relative,face(face,u,v+step),half,scale,transform,color,a);
                emitted++;
            }
        }
        if(emitted>0)BufferUploader.drawWithShader(b.end());else b.end().release();
    }

    private static void put(BufferBuilder b,Matrix4f view,Vec3 relative,Vec3 p,double half,double scale,
                            UnaryOperator<Vec3> transform,int color,int a){
        Vec3 pos=transform.apply(relative.add(p.scale(half))).scale(scale);
        b.vertex(view,(float)pos.x,(float)pos.y,(float)pos.z)
            .color((color>>16)&255,(color>>8)&255,color&255,a).endVertex();
    }
}
