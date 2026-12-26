package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.space.GalacticSky;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import java.util.Random;
import static com.cyberspectraa.spacesoul.client.SpaceVisualMath.*;

/** Original directional galactic backdrop and stars, generated once and cached on GPU.
 * No copied textures, external shader pack or per-frame noise evaluation. */
final class SpaceSkyRenderer {
    private static final int GRID=112;
    private static final double RADIUS=32;
    private static VertexBuffer sky,stars;
    private SpaceSkyRenderer(){}
    static void render(Matrix4f view,Matrix4f projection){
        RenderSystem.disableBlend();
        renderBackground(view,projection);
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        renderStars(view,projection);
        RenderSystem.disableBlend();
    }
    static void renderBackground(Matrix4f view,Matrix4f projection){
        if(sky==null||stars==null)build();
        draw(sky,view,projection);
    }
    static void renderStars(Matrix4f view,Matrix4f projection){
        if(sky==null||stars==null)build();
        draw(stars,view,projection);
    }
    private static void draw(VertexBuffer mesh,Matrix4f view,Matrix4f projection){
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferUploader.reset();
        mesh.bind();mesh.drawWithShader(view,projection,GameRenderer.getPositionColorShader());
        VertexBuffer.unbind();BufferUploader.reset();
    }
    private static VertexBuffer upload(BufferBuilder b){
        var mesh=new VertexBuffer(VertexBuffer.Usage.STATIC);
        mesh.bind();mesh.upload(b.end());VertexBuffer.unbind();BufferUploader.reset();return mesh;
    }
    private static void build(){
        if(sky!=null){sky.close();sky=null;}
        if(stars!=null){stars.close();stars=null;}
        BufferBuilder b=Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        for(int f=0;f<6;f++){
            Vec3[][] points=new Vec3[GRID+1][GRID+1];int[][] colors=new int[GRID+1][GRID+1];
            for(int j=0;j<=GRID;j++)for(int i=0;i<=GRID;i++){
                Vec3 q=face(f,-1+2.0*i/GRID,-1+2.0*j/GRID).normalize();
                points[j][i]=q.scale(RADIUS);colors[j][i]=GalacticSky.color(q.x,q.y,q.z);
            }
            for(int j=0;j<GRID;j++)for(int i=0;i<GRID;i++){
                put(b,points[j][i],colors[j][i],255);put(b,points[j][i+1],colors[j][i+1],255);
                put(b,points[j+1][i+1],colors[j+1][i+1],255);put(b,points[j+1][i],colors[j+1][i],255);
            }
        }
        sky=upload(b);
        Random rng=new Random(0x5350414345534F55L);
        b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        for(int i=0;i<10500;i++){
            double y=rng.nextDouble()*2-1,az=rng.nextDouble()*Math.PI*2,xz=Math.sqrt(1-y*y);
            Vec3 dir=new Vec3(Math.cos(az)*xz,y,Math.sin(az)*xz);
            double band=GalacticSky.band(dir.x,dir.y,dir.z);
            if(i>=4700&&rng.nextDouble()>band)continue;
            double brightness=Math.pow(rng.nextDouble(),2.5);
            boolean bright=i%127==0;
            int tint=switch(rng.nextInt(10)){
                case 0->0xa8caff;case 1->0xffd2a6;case 2->0xf6e2c1;default->0xe8efff;
            };
            double size=.009+brightness*.041+(bright?.018:0);
            Vec3 center=dir.scale(RADIUS-2),ref=Math.abs(dir.y)>.95?new Vec3(1,0,0):new Vec3(0,1,0);
            Vec3 right=dir.cross(ref).normalize(),up=right.cross(dir).normalize();
            if(bright)halo(b,center,right.scale(size*3),up.scale(size*3),tint,channel(36+brightness*55));
            quad(b,center,right.scale(size),up.scale(size),tint,channel(55+brightness*195+(bright?35:0)));
        }
        stars=upload(b);
    }
    private static void quad(BufferBuilder b,Vec3 p,Vec3 right,Vec3 up,int c,int a){
        put(b,p.subtract(right).subtract(up),c,a);put(b,p.add(right).subtract(up),c,a);
        put(b,p.add(right).add(up),c,a);put(b,p.subtract(right).add(up),c,a);
    }
    private static void halo(BufferBuilder b,Vec3 p,Vec3 r,Vec3 u,int c,int a){
        // Four quads with a shared bright centre and transparent outer edges.
        for(int sx:new int[]{-1,1})for(int sy:new int[]{-1,1}){
            Vec3 x=r.scale(sx),y=u.scale(sy);
            put(b,p,c,a);put(b,p.add(x),c,0);put(b,p.add(x).add(y),c,0);put(b,p.add(y),c,0);
        }
    }
    private static void put(BufferBuilder b,Vec3 p,int c,int a){
        b.vertex(p.x,p.y,p.z).color((c>>16)&255,(c>>8)&255,c&255,a).endVertex();
    }
}
