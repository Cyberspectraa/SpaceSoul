package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.space.CloseBodyGeometry;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import java.util.function.UnaryOperator;
import static com.cyberspectraa.spacesoul.client.SpaceVisualMath.*;

/** Angular ray projection for very close cubes. Never scales a nearby face into the camera near plane. */
final class CloseBodyRenderer {
    private static final int GRID=64;
    private record Cell(Vec3 ray,Vec3 a,Vec3 b,Vec3 c,Vec3 d){}
    private static final Cell[] CELLS=build();
    private static Cell[] build(){
        Cell[] cells=new Cell[6*GRID*GRID];int n=0;
        for(int f=0;f<6;f++)for(int y=0;y<GRID;y++)for(int x=0;x<GRID;x++){
            double step=2.0/GRID,u=-1+x*step,v=-1+y*step;
            cells[n++]=new Cell(face(f,u+step*.5,v+step*.5).normalize(),face(f,u,v).normalize(),face(f,u+step,v).normalize(),face(f,u+step,v+step).normalize(),face(f,u,v+step).normalize());
        }
        return cells;
    }
    static void render(Matrix4f view,Vec3 eye,double half,boolean star,Vec3 light,
                       UnaryOperator<Vec3> transform,float visibility,int[][] material,int detail){
        Vec3 e=eye.scale(1/half);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        BufferBuilder buffer=Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        for(Cell cell:CELLS){
            Vec3 ray=cell.ray;
            double t=CloseBodyGeometry.hit(e.x,e.y,e.z,ray.x,ray.y,ray.z);
            if(t<0)continue;
            Vec3 q=e.add(ray.scale(t));
            double ax=Math.abs(q.x),ay=Math.abs(q.y),az=Math.abs(q.z);
            int face;double u,v;
            if(az>=ax&&az>=ay){face=q.z<0?0:1;u=q.x;v=q.y;}
            else if(ax>=ay){face=q.x<0?2:3;u=q.z;v=q.y;}
            else{face=q.y<0?4:5;u=q.x;v=q.z;}
            int ix=(int)clamp((u+1)*detail*.5,0,detail-1),iy=(int)clamp((v+1)*detail*.5,0,detail-1);
            int color=material[face][iy*detail+ix];
            if(!star)color=shade(color,.045+.955*smooth(-.025,.8,q.normalize().dot(light)));
            int a=channel(visibility*255);
            put(buffer,view,transform.apply(cell.a).scale(24),color,a);
            put(buffer,view,transform.apply(cell.b).scale(24),color,a);
            put(buffer,view,transform.apply(cell.c).scale(24),color,a);
            put(buffer,view,transform.apply(cell.d).scale(24),color,a);
        }
        var rendered=buffer.endOrDiscardIfEmpty();if(rendered!=null)BufferUploader.drawWithShader(rendered);
        RenderSystem.disableBlend();
    }
    private static void put(BufferBuilder b,Matrix4f view,Vec3 q,int c,int a){
        b.vertex(view,(float)q.x,(float)q.y,(float)q.z).color((c>>16)&255,(c>>8)&255,c&255,a).endVertex();
    }
    private CloseBodyRenderer(){}
}
