package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.space.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import java.util.*;
import static com.cyberspectraa.spacesoul.client.SpaceVisualMath.*;
final class AtlasModels {
    record Face(Vec3[] points,int color,int alpha,double depth){}
    static Vec3 rotate(Vec3 p,double yaw,double tilt){
        double c=Math.cos(yaw),s=Math.sin(yaw),x=p.x*c-p.z*s,z=p.x*s+p.z*c;
        return new Vec3(x,p.y*Math.cos(tilt)+z*Math.sin(tilt),-p.y*Math.sin(tilt)+z*Math.cos(tilt));
    }
    static void draw(GuiGraphics g,String id,int x,int y,double radius,long day,float partial,double yaw,double tilt){
        drawModel(g,id,x,y,radius,day,partial,yaw,tilt,false);
    }
    static void preview(GuiGraphics g,String id,int x,int y,double radius,long day,float partial,double spin){
        drawModel(g,id,x,y,radius,day,partial,spin,.43,true);
    }
    private static void drawModel(GuiGraphics g,String id,int x,int y,double radius,long day,float partial,double yaw,double tilt,boolean preview){
        var frame=NavigationSpace.compressed()?new SolarSystem.Frame(new Vec3(1,0,0),new Vec3(0,1,0),new Vec3(0,0,1)):SolarSystem.frame(id,day,partial);
        Vec3 light=NavigationSpace.center("sun",day,partial).subtract(NavigationSpace.center(id,day,partial)).normalize();
        List<Face> faces=new ArrayList<>();
        Vec3 key=new Vec3(-.5,-.65,-1).normalize();
        for(int f=0;f<6;f++){
            Vec3 n=face(f,0,0);
            if(rotate(frame.toSpace(n),yaw,tilt).z>0)continue;
            int cells=preview?Math.min(32,Math.max(16,CelestialDetail.grid(radius*4))):Math.max(2,Math.min(8,CelestialDetail.grid(radius*2)));
            for(int j=0;j<cells;j++)for(int i=0;i<cells;i++){
                double step=2.0/cells,u=-1+i*step,v=-1+j*step;
                Vec3 local=face(f,u+step/2,v+step/2);
                int c=material(id,f,u+step*.5,v+step*.5);
                double lit=id.equals("sun")?1:preview?.32+.68*Math.max(0,rotate(frame.toSpace(n),yaw,tilt).dot(key)):Math.max(.48,CelestialDetail.light(frame.toSpace(local.normalize()).dot(light),frame.toSpace(n).dot(light)));
                add(faces,frame,yaw,tilt,new Vec3[]{face(f,u,v),face(f,u+step,v),face(f,u+step,v+step),face(f,u,v+step)},shade(c,lit),255);
            }
        }
        for(var band:RingSystems.bands(id)){
            double inner=band.inner()/SolarSystem.half(id),outer=band.outer()/SolarSystem.half(id);
            for(int k=0;k<16;k++){
                double a=k/4.0,d=(k+1)/4.0;
                add(faces,frame,yaw,tilt,new Vec3[]{RingSystems.point(inner,a),RingSystems.point(outer,a),RingSystems.point(outer,d),RingSystems.point(inner,d)},band.color(),Math.min(255,Math.max(preview?60:95,band.alpha()+38)));
            }
        }
        faces.sort((a,b)->Double.compare(b.depth(),a.depth()));
        g.flush();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.disableCull();RenderSystem.disableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b=Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        for(var f:faces)for(Vec3 v:f.points()){
            int c=f.color();
            double perspective=preview?7/(7+v.z):1;
            b.vertex(g.pose().last().pose(),(float)(x+v.x*radius*perspective),(float)(y+v.y*radius*perspective),0).color((c>>16)&255,(c>>8)&255,c&255,f.alpha()).endVertex();
        }
        var mesh=b.endOrDiscardIfEmpty();if(mesh!=null)BufferUploader.drawWithShader(mesh);
        RenderSystem.enableDepthTest();RenderSystem.enableCull();RenderSystem.disableBlend();
    }
    private static int material(String id,int face,double u,double v){
        if(id.equals("earth"))return EarthRenderer.atlasColor(face,u,v);
        if(id.equals("sun")||id.equals("moon")||ExtendedBodies.named(id)!=null)return CelestialRenderer.atlasColor(id,face,u,v);
        return PlanetRenderer.atlasColor(PlanetCatalog.valueOf(id.toUpperCase(Locale.ROOT)),face,u,v);
    }
    private static void add(List<Face> faces,SolarSystem.Frame frame,double yaw,double tilt,Vec3[] p,int color,int alpha){
        double depth=0;for(int i=0;i<p.length;i++){p[i]=rotate(frame.toSpace(p[i]),yaw,tilt);depth+=p[i].z;}
        faces.add(new Face(p,color,alpha,depth/p.length));
    }
}
