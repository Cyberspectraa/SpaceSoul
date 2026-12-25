package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.space.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import static com.cyberspectraa.spacesoul.client.SpaceVisualMath.*;

/**
 * Dedicated, opaque interior background and three translucent, world-sampled cloud shells.
 * Directions and noise are evaluated in world axes; no camera-facing cards or self-body geometry.
 */
final class InteriorRenderer {
    private static final int GRID=20;
    private record Sample(Vec3 direction,int color,int alpha){}
    static void render(Matrix4f view,PlanetSurfaces surface,Vec3 eye,long time,float partial){
        double t=(time+partial)*.012,depth=InteriorProfile.depth(eye.y);
        double storm=WorldHazards.sample(surface.id,time,partial).strength();
        var palette=InteriorProfile.palette(surface.id);
        int base=InteriorProfile.color(surface.id,eye.y);
        boolean solar=surface==PlanetSurfaces.SUN;
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.disableBlend();
        shell(view,eye,surface,palette,base,depth,storm,t,solar,0,31);
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        // Far-to-near textured fields sampled at fixed world-scale distances.
        for(int layer=1;layer<=3;layer++)shell(view,eye,surface,palette,base,depth,storm,t,solar,layer,31-layer*6);
        RenderSystem.disableBlend();
    }
    private static void shell(Matrix4f view,Vec3 eye,PlanetSurfaces surface,InteriorProfile.Palette p,int base,
                              double depth,double storm,double t,boolean solar,int layer,double radius){
        BufferBuilder b=Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        for(int f=0;f<6;f++){
            Sample[][] grid=new Sample[GRID+1][GRID+1];
            for(int y=0;y<=GRID;y++)for(int x=0;x<=GRID;x++){
                Vec3 d=face(f,-1+2.0*x/GRID,-1+2.0*y/GRID).normalize();
                double range=layer==0?220:layer==1?130:layer==2?64:25;
                Vec3 q=eye.add(d.scale(range)).scale(.027);
                q=q.add(t*(.4+layer*.22),0,-t*.13);
                double n=field(q,1,824+surface.ordinal()*71+layer*13);
                double detail=field(q,2.7,231+layer*37);
                double bands=.5+.5*Math.sin(q.y*2.7+n*4+q.x*.32);
                double density=smooth(.22,.77,.55*n+.26*detail+.19*bands+storm*.12);
                int color;double opacity;
                if(solar){
                    double ridge=1-smooth(.035,.27,Math.abs(n-.5));
                    double flow=.5+.5*Math.sin(q.x*2.8+q.z*1.4+detail*6+t);
                    double plasma=clamp(.48*ridge+.34*flow+.18*detail,0,1);
                    color=mix(p.shadow(),p.highlight(),smooth(.12,.90,plasma));
                    if(layer==0)color=mix(base,color,.83);
                    opacity=layer==0?1:(.12+.64*ridge)*(.65+.35*flow)*(layer==3?.65:1);
                }else{
                    color=mix(p.shadow(),p.highlight(),smooth(.12,.93,.57*density+.43*bands));
                    color=mix(base,color,layer==0?.78:.88);
                    if(surface==PlanetSurfaces.JUPITER||surface==PlanetSurfaces.NEPTUNE){
                        // Slowly evolving broad storm structures; no intense strobing.
                        double swirl=.5+.5*Math.sin(Math.atan2(q.z,q.x)*3+Math.hypot(q.x,q.z)*1.9+t*.7);
                        color=mix(color,p.shadow(),storm*.22*swirl);
                        double glow=Math.pow(Math.max(0,Math.sin(t*.32+layer*2)),28)*storm*smooth(.65,.95,n);
                        color=mix(color,p.highlight(),glow*.32);
                    }
                    opacity=layer==0?1:smooth(.27,.82,density)*(.29+depth*.25+storm*.17)*(layer==3?.72:1);
                }
                grid[x][y]=new Sample(d,color,channel(opacity*255));
            }
            for(int y=0;y<GRID;y++)for(int x=0;x<GRID;x++){
                put(b,view,grid[x][y],radius);put(b,view,grid[x+1][y],radius);
                put(b,view,grid[x+1][y+1],radius);put(b,view,grid[x][y+1],radius);
            }
        }
        BufferUploader.drawWithShader(b.end());
    }
    private static void put(BufferBuilder b,Matrix4f view,Sample s,double radius){
        Vec3 q=s.direction.scale(radius);int c=s.color;
        b.vertex(view,(float)q.x,(float)q.y,(float)q.z).color((c>>16)&255,(c>>8)&255,c&255,s.alpha).endVertex();
    }
    private InteriorRenderer(){}
}
