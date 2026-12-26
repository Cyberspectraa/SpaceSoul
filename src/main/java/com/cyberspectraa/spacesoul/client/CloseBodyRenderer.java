package com.cyberspectraa.spacesoul.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import java.util.TreeSet;
import java.util.function.UnaryOperator;
import static com.cyberspectraa.spacesoul.client.SpaceVisualMath.*;

/** Project exact visible cube faces to a fixed angular shell, with a denser mesh near the eye.
 * Interpolate material at vertices instead of coloring whole angular ray cells.
 */
final class CloseBodyRenderer {
    private static final int GRID=48;
    private static double[] axis(double coordinate,double gap){
        TreeSet<Double> values=new TreeSet<>();
        for(int i=0;i<=GRID;i++)values.add(-1+2.0*i/GRID);
        if(coordinate>-2&&coordinate<2){
            values.add(clamp(coordinate,-1,1));
            double d=Math.max(1e-10,gap*.20);
            for(int i=0;i<48&&d<3;i++,d*=1.45){
                if(coordinate-d>-1&&coordinate-d<1)values.add(coordinate-d);
                if(coordinate+d>-1&&coordinate+d<1)values.add(coordinate+d);
            }
        }
        return values.stream().mapToDouble(Double::doubleValue).toArray();
    }
    static int sample(int[][] material,int detail,int face,double u,double v){
        double x=clamp((u+1)*detail*.5-.5,0,detail-1),y=clamp((v+1)*detail*.5-.5,0,detail-1);
        int x0=(int)x,y0=(int)y,x1=Math.min(detail-1,x0+1),y1=Math.min(detail-1,y0+1);
        int[] map=material[face];
        return mix(mix(map[y0*detail+x0],map[y0*detail+x1],x-x0),mix(map[y1*detail+x0],map[y1*detail+x1],x-x0),y-y0);
    }
    static void render(Matrix4f view,Vec3 eye,double half,boolean star,Vec3 light,
                       UnaryOperator<Vec3> transform,float visibility,int[][] material,int detail){
        Vec3 e=eye.scale(1/half);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        BufferBuilder buffer=Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        int alpha=channel(visibility*255);
        for(int f=0;f<6;f++){
            Vec3 normal=face(f,0,0);double gap=normal.dot(e)-1;
            if(gap<=0)continue;
            double eu=f<2?e.x:f<4?e.z:e.x,ev=f<4?e.y:e.z;
            double[] us=axis(eu,gap),vs=axis(ev,gap);
            // Cache each projected vertex so adjoining cells share exactly the same edge.
            Vec3[][] rays=new Vec3[vs.length][us.length];int[][] colors=new int[vs.length][us.length];
            for(int j=0;j<vs.length;j++)for(int i=0;i<us.length;i++){
                Vec3 q=face(f,us[i],vs[j]);
                rays[j][i]=transform.apply(q.subtract(e).normalize()).scale(24);
                int c=sample(material,detail,f,us[i],vs[j]);
                colors[j][i]=star?c:shade(c,.045+.955*smooth(-.025,.8,q.normalize().dot(light)));
            }
            for(int j=0;j<vs.length-1;j++)for(int i=0;i<us.length-1;i++){
                put(buffer,view,rays[j][i],colors[j][i],alpha);
                put(buffer,view,rays[j][i+1],colors[j][i+1],alpha);
                put(buffer,view,rays[j+1][i+1],colors[j+1][i+1],alpha);
                put(buffer,view,rays[j+1][i],colors[j+1][i],alpha);
            }
        }
        var rendered=buffer.endOrDiscardIfEmpty();if(rendered!=null)BufferUploader.drawWithShader(rendered);
        RenderSystem.disableBlend();
    }
    private static void put(BufferBuilder b,Matrix4f view,Vec3 q,int c,int a){
        b.vertex(view,(float)q.x,(float)q.y,(float)q.z).color((c>>16)&255,(c>>8)&255,c&255,a).endVertex();
    }
    private CloseBodyRenderer(){}
}
