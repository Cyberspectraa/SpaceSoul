package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.space.CelestialDetail;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import java.util.function.UnaryOperator;
import static com.cyberspectraa.spacesoul.client.SpaceVisualMath.*;

/** Shared angular cube mesh for near and distant bodies, including atmosphere and cloud layers.
 * Render positions remain camera-relative and never depend on astronomical float precision. */
final class CloseBodyRenderer {
    private static double focal=500;
    static void configure(Matrix4f projection){
        focal=CelestialDetail.focalPixels(Minecraft.getInstance().getWindow().getHeight(),Math.abs(projection.m11()));
    }
    static double pixels(double half,double distance){return CelestialDetail.diameterPixels(half,distance,focal);}
    static int grid(double half,double distance){return CelestialDetail.grid(pixels(half,distance));}
    static int sample(int[][] material,int detail,int face,double u,double v){
        double x=clamp((u+1)*detail*.5-.5,0,detail-1),y=clamp((v+1)*detail*.5-.5,0,detail-1);
        int x0=(int)x,y0=(int)y,x1=Math.min(detail-1,x0+1),y1=Math.min(detail-1,y0+1);
        int[] map=material[face];
        return mix(mix(map[y0*detail+x0],map[y0*detail+x1],x-x0),mix(map[y1*detail+x0],map[y1*detail+x1],x-x0),y-y0);
    }
    private static double sampleAlpha(int[][] map,int detail,int f,double u,double v){
        double x=clamp((u+1)*detail*.5-.5,0,detail-1),y=clamp((v+1)*detail*.5-.5,0,detail-1);
        int x0=(int)x,y0=(int)y,x1=Math.min(detail-1,x0+1),y1=Math.min(detail-1,y0+1);
        int[] m=map[f];double a=x-x0,c=y-y0;
        return ((m[y0*detail+x0]>>>24)*(1-a)+(m[y0*detail+x1]>>>24)*a)*(1-c)
             + ((m[y1*detail+x0]>>>24)*(1-a)+(m[y1*detail+x1]>>>24)*a)*c;
    }
    static void render(Matrix4f view,Vec3 eye,double half,boolean star,Vec3 light,
                       UnaryOperator<Vec3> transform,float visibility,int[][] material,int detail){
        layer(view,eye,half,star,light,transform,false,visibility,material,detail,0,255,grid(half,eye.length()));
    }
    /** alpha=-1 means interpolate the alpha channel of the supplied material (clouds). */
    static void layer(Matrix4f view,Vec3 eye,double half,boolean star,Vec3 light,UnaryOperator<Vec3> transform,
                      boolean daylightSky,float visibility,int[][] material,int detail,int fixed,int alpha,int grid){
        if(!(half>0)||visibility<=.005f)return;
        Vec3 e=eye.scale(1/half);
        if(Math.max(Math.abs(e.x),Math.max(Math.abs(e.y),Math.abs(e.z)))<=1)return;
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        BufferBuilder buffer=Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        for(int f=0;f<6;f++){
            Vec3 normal=face(f,0,0);double gap=normal.dot(e)-1;
            if(gap<=0)continue;
            double eu=f<2?e.x:f<4?e.z:e.x,ev=f<4?e.y:e.z;
            double[] us=CelestialDetail.axis(grid,eu,gap),vs=CelestialDetail.axis(grid,ev,gap);
            int width=us.length,height=vs.length;
            Vec3[] rays=new Vec3[width*height];int[] colors=new int[rays.length],alphas=new int[rays.length];
            double faceLight=normal.dot(light);
            for(int j=0;j<height;j++)for(int i=0;i<width;i++){
                int at=j*width+i;
                Vec3 q=face(f,us[i],vs[j]);
                // Vec3.normalize() discards very small vectors; normalized cube coordinates
                // can be tiny even thousands of metres above a giant. Preserve their direction.
                Vec3 ray=q.subtract(e);
                rays[at]=transform.apply(ray.scale(1/Math.sqrt(ray.lengthSqr()))).scale(24);
                int c=material==null?fixed:sample(material,detail,f,us[i],vs[j]);
                double lit=star?1:CelestialDetail.light(q.normalize().dot(light),faceLight);
                double a=alpha<0?sampleAlpha(material,detail,f,us[i],vs[j]):alpha;
                if(daylightSky&&!star){
                    a*=smooth(.055,.32,lit);
                    c=mix(c,0xf2f4ed,.60);
                }else c=shade(c,lit);
                colors[at]=c;alphas[at]=channel(a*visibility);
            }
            for(int j=0;j<height-1;j++)for(int i=0;i<width-1;i++){
                int a=j*width+i,d=a+width;
                if((alphas[a]|alphas[a+1]|alphas[d]|alphas[d+1])==0)continue;
                put(buffer,view,rays[a],colors[a],alphas[a]);
                put(buffer,view,rays[a+1],colors[a+1],alphas[a+1]);
                put(buffer,view,rays[d+1],colors[d+1],alphas[d+1]);
                put(buffer,view,rays[d],colors[d],alphas[d]);
            }
        }
        var rendered=buffer.endOrDiscardIfEmpty();if(rendered!=null)BufferUploader.drawWithShader(rendered);
        RenderSystem.disableBlend();
    }
    /** Unresolved objects remain small points, not oversized cubes. */
    static void point(Matrix4f view,Vec3 direction,int color,double brightness){
        Vec3 dir=direction.normalize();if(dir.lengthSqr()<.5)return;
        Vec3 center=dir.scale(24),ref=Math.abs(dir.y)>.95?new Vec3(1,0,0):new Vec3(0,1,0);
        Vec3 right=dir.cross(ref).normalize().scale(24*.85/focal),up=right.cross(dir).normalize().scale(24*.85/focal);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        BufferBuilder b=Tesselator.getInstance().getBuilder();b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        int c=mix(color,0xffffff,.45),a=channel(255*brightness);
        put(b,view,center.subtract(right).subtract(up),c,a);put(b,view,center.add(right).subtract(up),c,a);
        put(b,view,center.add(right).add(up),c,a);put(b,view,center.subtract(right).add(up),c,a);
        BufferUploader.drawWithShader(b.end());RenderSystem.disableBlend();
    }
    private static void put(BufferBuilder b,Matrix4f view,Vec3 q,int c,int a){
        b.vertex(view,(float)q.x,(float)q.y,(float)q.z).color((c>>16)&255,(c>>8)&255,c&255,a).endVertex();
    }
    private CloseBodyRenderer(){}
}
