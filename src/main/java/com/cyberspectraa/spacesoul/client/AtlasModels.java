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
        if(id.equals("minor_belt")){
            for(int i=0;i<9;i++){
                double angle=i*2.39996323,r=radius*(.5+.1*(i%4));
                int px=x+(int)Math.round(Math.cos(angle)*r),py=y+(int)Math.round(Math.sin(angle)*r);
                int size=Math.max(1,(int)Math.round(radius*.20));
                g.fill(px,py,px+size,py+size,0xff999087);
            }
            return;
        }
        var frame=SolarSystem.frame(id,day,partial);
        Vec3 light=SolarSystem.sunCenter(day,partial).subtract(SolarSystem.bodyCenter(id,day,partial)).normalize();
        List<Face> faces=new ArrayList<>();
        int color=SolarNavigationHud.color(id);
        for(int f=0;f<6;f++){
            Vec3 n=face(f,0,0);
            if(rotate(frame.toSpace(n),yaw,tilt).z>0)continue;
            int cells=radius>90?18:radius>35?9:3;
            for(int j=0;j<cells;j++)for(int i=0;i<cells;i++){
                double step=2.0/cells,u=-1+i*step,v=-1+j*step;
                Vec3 local=face(f,u+step/2,v+step/2);
                int c=color;
                if(id.equals("sun"))c=mix(0xe88c32,0xffefb7,smooth(.12,.9,fractal(local.normalize(),8,824)));
                else if(id.equals("earth"))c=fractal(local.normalize(),4,31)>.52?0x729858:0x4b84c4;
                else if(id.equals("jupiter")||id.equals("saturn")||id.equals("neptune")||id.equals("uranus"))c=mix(color,0xeee0c9,.18+.19*Math.sin(local.y*13));
                else c=shade(color,.88+.18*fractal(local.normalize(),8,67));
                double lit=id.equals("sun")?1:.48+.52*Math.max(0,frame.toSpace(n).dot(light));
                add(faces,frame,yaw,tilt,new Vec3[]{face(f,u,v),face(f,u+step,v),face(f,u+step,v+step),face(f,u,v+step)},shade(c,lit),255);
            }
        }
        for(var band:RingSystems.bands(id)){
            double inner=band.inner()/SolarSystem.half(id),outer=band.outer()/SolarSystem.half(id);
            for(int k=0;k<16;k++){
                double a=k/4.0,d=(k+1)/4.0;
                add(faces,frame,yaw,tilt,new Vec3[]{RingSystems.point(inner,a),RingSystems.point(outer,a),RingSystems.point(outer,d),RingSystems.point(inner,d)},band.color(),Math.min(255,band.alpha()+38));
            }
        }
        faces.sort((a,b)->Double.compare(b.depth(),a.depth()));
        g.flush();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.disableCull();RenderSystem.disableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b=Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        for(var f:faces)for(Vec3 v:f.points()){
            int c=f.color();
            b.vertex(g.pose().last().pose(),(float)(x+v.x*radius),(float)(y+v.y*radius),0).color((c>>16)&255,(c>>8)&255,c&255,f.alpha()).endVertex();
        }
        if(!faces.isEmpty())BufferUploader.drawWithShader(b.end());else b.end().release();
        RenderSystem.enableDepthTest();RenderSystem.enableCull();RenderSystem.disableBlend();
    }
    private static void add(List<Face> faces,SolarSystem.Frame frame,double yaw,double tilt,Vec3[] p,int color,int alpha){
        double depth=0;for(int i=0;i<p.length;i++){p[i]=rotate(frame.toSpace(p[i]),yaw,tilt);depth+=p[i].z;}
        faces.add(new Face(p,color,alpha,depth/p.length));
    }
}
