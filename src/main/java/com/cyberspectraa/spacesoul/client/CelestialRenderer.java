package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.space.EarthPlanet;
import com.cyberspectraa.spacesoul.space.SolarSystem;
import com.cyberspectraa.spacesoul.space.PlanetCatalog;
import com.cyberspectraa.spacesoul.space.ExtendedBodies;
import com.cyberspectraa.spacesoul.space.CloseBodyGeometry;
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
    private static final java.util.EnumMap<ExtendedBodies,int[][]> EXTRA_MATERIALS=new java.util.EnumMap<>(ExtendedBodies.class);
    private static int[][] extraMaterial(ExtendedBodies extra){
        int[][] map=new int[6][DETAIL*DETAIL];
        for(int f=0;f<6;f++)for(int y=0;y<DETAIL;y++)for(int x=0;x<DETAIL;x++){
            Vec3 p=face(f,-1+2.0*(x+.5)/DETAIL,-1+2.0*(y+.5)/DETAIL).normalize();
            double n=fractal(p,5,721+extra.ordinal()*97);
            int c=mix(extra.tint,0xf2e9d8,smooth(.45,.80,n)*.40);
            if(extra==ExtendedBodies.EUROPA||extra==ExtendedBodies.ENCELADUS||extra==ExtendedBodies.TRITON){
                double crack=Math.abs(field(p,9,55)-.5);c=mix(c,0x655c57,(1-smooth(.012,.06,crack))*.55);
            }else if(extra==ExtendedBodies.IO)c=mix(c,0x8c5131,smooth(.52,.8,field(p,13,21))*.8);
            else c=shade(c,.72+.28*((MOON[f][y*DETAIL+x]&255)/255.0));
            map[f][y*DETAIL+x]=c;
        }
        return map;
    }
    static int atlasColor(String id,int face,double u,double v){
        var extra=ExtendedBodies.named(id);
        int[][] map=extra!=null?EXTRA_MATERIALS.computeIfAbsent(extra,CelestialRenderer::extraMaterial):id.equals("sun")?STAR:MOON;
        int x=(int)clamp((u+1)*DETAIL*.5,0,DETAIL-1),y=(int)clamp((v+1)*DETAIL*.5,0,DETAIL-1);
        return map[face][y*DETAIL+x];
    }
    private CelestialRenderer() {}

    static void space(Matrix4f view, Vec3 camera, long day, float partial, float animation) {
        Vec3 sun=SolarSystem.sunCenter(day,partial), moon=SolarSystem.moonCenter(day,partial);
        record Draw(Vec3 center,Runnable action){}
        java.util.List<Draw> bodies=new java.util.ArrayList<>();
        bodies.add(new Draw(sun,()->body(view,sun.subtract(camera),SolarSystem.SUN_HALF_EDGE,true,
                SolarSystem.sunDirection(day,partial),UnaryOperator.identity(),false,1)));
        bodies.add(new Draw(EarthPlanet.CENTER,()->EarthRenderer.render(view,camera,day,partial,animation)));
        bodies.add(new Draw(moon,()->{
            SolarSystem.Frame frame=SolarSystem.moonFrame(day,partial);
            body(view,frame.toLocal(moon.subtract(camera)),SolarSystem.MOON_HALF_EDGE,false,
                    frame.toLocal(sun.subtract(moon).normalize()),frame::toSpace,false,1);
        }));
        for(PlanetCatalog planet:PlanetCatalog.values()){
            if(planet==PlanetCatalog.EARTH)continue;
            Vec3 center=planet.center(day,partial);
            bodies.add(new Draw(center,()->PlanetRenderer.render(view,planet,center,camera,sun,
                    day,partial,UnaryOperator.identity(),false,1)));
        }
        for(ExtendedBodies extra:ExtendedBodies.values()){
            Vec3 center=extra.center(day,partial);
            // Tiny unresolved moons do not need a mesh; their atlas marker remains available.
            if(extra.halfEdge/Math.max(1,center.distanceTo(camera))<.00012)continue;
            bodies.add(new Draw(center,()->{
                var frame=extra.frame(day,partial);
                body(view,frame.toLocal(center.subtract(camera)),extra.halfEdge,false,
                    frame.toLocal(sun.subtract(center).normalize()),frame::toSpace,false,1,
                    EXTRA_MATERIALS.computeIfAbsent(extra,CelestialRenderer::extraMaterial));
            }));
        }
        bodies.sort((x,y)->Double.compare(y.center().distanceToSqr(camera),x.center().distanceToSqr(camera)));
        bodies.forEach(d->d.action().run());
    }

    static void surface(Matrix4f view, long day, float partial, float visibility) {
        if(visibility<=.01f)return;
        UnaryOperator<Vec3> transform=v->SolarSystem.surfaceDirection(v,day,partial);
        Vec3 sun=SolarSystem.sunCenter(day,partial), moon=SolarSystem.moonCenter(day,partial);
        Vec3 observer=SolarSystem.surfaceObserver(day,partial);
        Vec3 sunRelative=sun.subtract(observer), moonRelative=moon.subtract(observer);
        if(transform.apply(sunRelative).normalize().y > -.04)
            body(view,sunRelative,SolarSystem.SUN_HALF_EDGE*SolarSystem.SUN_SKY_MAGNIFICATION,true,
                    SolarSystem.sunDirection(day,partial),transform,true,visibility);
        if(transform.apply(moonRelative).normalize().y > -.04 && SolarSystem.moonIlluminatedFraction(day,partial)>.005){
            SolarSystem.Frame frame=SolarSystem.moonFrame(day,partial);
            body(view,frame.toLocal(moonRelative),SolarSystem.MOON_HALF_EDGE*SolarSystem.MOON_SKY_MAGNIFICATION,false,
                    frame.toLocal(sun.subtract(moon).normalize()),v->transform.apply(frame.toSpace(v)),true,visibility);
        }
        double sunHeight=SolarSystem.surfaceSun(day,partial).y;
        float darkness=(float)(1-smooth(-.18,.035,sunHeight));
        if(darkness>.005f)for(PlanetCatalog planet:PlanetCatalog.values()){
            if(planet==PlanetCatalog.EARTH||planet==PlanetCatalog.URANUS||planet==PlanetCatalog.NEPTUNE)continue;
            Vec3 center=planet.center(day,partial);
            if(transform.apply(center.subtract(observer)).normalize().y<=.015)continue;
            PlanetRenderer.render(view,planet,center,observer,sun,day,partial,transform,true,visibility*darkness);
        }
    }

    private static void body(Matrix4f view, Vec3 relative, double half, boolean star,
                             Vec3 light, UnaryOperator<Vec3> transform, boolean surface, float visibility) {
        body(view,relative,half,star,light,transform,surface,visibility,star?STAR:MOON);
    }

    static void body(Matrix4f view, Vec3 relative, double half, boolean star,
                     Vec3 light, UnaryOperator<Vec3> transform, boolean surface, float visibility,int[][] material) {
        Vec3 eye=relative.scale(-1);
        if(CloseBodyGeometry.gap(eye.x,eye.y,eye.z,half)<=0)return;
        // Close faces are projected on a fixed angular shell, avoiding the near-plane clip
        // produced when an astronomical cube is shrunk into the ordinary sky radius.
        if(!surface&&CloseBodyGeometry.near(eye.x,eye.y,eye.z,half)){
            CloseBodyRenderer.render(view,eye,half,star,light,transform,visibility,material,DETAIL);return;
        }
        double scale=Math.min(1,22.0/(relative.length()+half*2.1));
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        if(star) for(int i=5;i>=1;i--)
            shell(view,relative,half*(1+i*.10),scale,1,true,light,transform,surface,visibility,
                    0xffad49,9+(5-i)*9,material);
        int detail=half/relative.length()>.025?DETAIL:12;
        shell(view,relative,half,scale,detail,star,light,transform,surface,visibility,-1,255,material);
        RenderSystem.disableBlend();
    }

    private static void shell(Matrix4f view,Vec3 relative,double half,double scale,int detail,
                              boolean star,Vec3 light,UnaryOperator<Vec3> transform,boolean surface,
                              float visibility,int fixed,int alpha,int[][] material) {
        BufferBuilder b=Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        int emitted=0;
        Vec3 eye=relative.scale(-1);
        for(int face=0;face<6;face++){
            if(NORMALS[face].dot(eye)<=half)continue;
            for(int y=0;y<detail;y++)for(int x=0;x<detail;x++){
                double step=2.0/detail,u=-1+x*step,v=-1+y*step;
                Vec3 p=face(face,u+step*.5,v+step*.5).normalize();
                int color=fixed>=0?fixed:CloseBodyRenderer.sample(material,DETAIL,face,u+step*.5,v+step*.5);
                double illumination=star?1:smooth(-.025,.8,p.dot(light));
                int a=channel(alpha*visibility);
                if(!star){
                    if(surface){
                        // Use positive lunar radiance with phase coverage as opacity.
                        // Never paint nearly-black fragments against a bright sky.
                        a=channel(a*smooth(.025,.30,illumination));
                        color=mix(color,0xf2f4ed,.72);
                    }else color=shade(color,.045+.955*illumination);
                } else if(fixed<0) color=shade(color,.9+.1*smooth(-1,1,p.dot(eye.normalize())));
                if(a==0)continue;
                double lit=star?.9+.1*smooth(-1,1,p.dot(eye.normalize())):.045+.955*illumination;
                for(double[] uv:new double[][]{{u,v},{u+step,v},{u+step,v+step},{u,v+step}}){
                    int c=fixed<0&&!surface&&detail==DETAIL?shade(CloseBodyRenderer.sample(material,DETAIL,face,uv[0],uv[1]),lit):color;
                    put(b,view,relative,face(face,uv[0],uv[1]),half,scale,transform,c,a);
                }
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
