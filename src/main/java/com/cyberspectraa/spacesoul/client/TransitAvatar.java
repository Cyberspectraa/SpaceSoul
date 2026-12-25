package com.cyberspectraa.spacesoul.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import java.util.*;

/** A lightweight scripted 3-D player surrogate, textured with the local player's skin.
 * No live level/entity renderer is required while Minecraft swaps dimensions.
 */
final class TransitAvatar {
    private record Quad(Vec3[] p,float[][] uv,double depth,int light){}
    private static final Vec3[] CORNERS={new Vec3(-1,-1,-1),new Vec3(1,-1,-1),new Vec3(1,1,-1),new Vec3(-1,1,-1),
        new Vec3(-1,-1,1),new Vec3(1,-1,1),new Vec3(1,1,1),new Vec3(-1,1,1)};
    static void draw(GuiGraphics g,ResourceLocation skin,double x,double y,double scale,double t,boolean departing){
        List<Quad> quads=new ArrayList<>();
        // Skin layout: vanilla 64x64 base head, torso, arms and legs.
        double swing=Math.sin(t*4)*.10;
        part(quads,0,13,0,8,8,8,0,0,0,t);
        part(quads,0,3,0,8,12,4,16,16,0,t);
        part(quads,-6,4,0,4,12,4,40,16,-.20+swing,t);
        part(quads,6,4,0,4,12,4,32,48,.20-swing,t);
        part(quads,-2,-9,0,4,12,4,0,16,swing,t);
        part(quads,2,-9,0,4,12,4,16,48,-swing,t);
        quads.sort((a,b)->Double.compare(b.depth,a.depth));
        g.flush();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);RenderSystem.setShaderTexture(0,skin);
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.disableDepthTest();RenderSystem.disableCull();
        BufferBuilder b=Tesselator.getInstance().getBuilder();b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
        for(Quad q:quads)for(int k=0;k<4;k++){
            Vec3 v=q.p[k];double perspective=85/(85+v.z);
            b.vertex(g.pose().last().pose(),(float)(x+v.x*scale*perspective),(float)(y-v.y*scale*perspective),0)
                .uv(q.uv[k][0],q.uv[k][1]).color(q.light,q.light,q.light,255).endVertex();
        }
        var mesh=b.endOrDiscardIfEmpty();if(mesh!=null)BufferUploader.drawWithShader(mesh);
        RenderSystem.enableDepthTest();RenderSystem.enableCull();RenderSystem.disableBlend();
    }
    private static Vec3 rotate(Vec3 v,double a,double yaw){
        double c=Math.cos(a),s=Math.sin(a);
        double y=v.y*c-v.z*s,z=v.y*s+v.z*c;
        return new Vec3(v.x*Math.cos(yaw)+z*Math.sin(yaw),y,-v.x*Math.sin(yaw)+z*Math.cos(yaw));
    }
    private static void part(List<Quad> quads,double x,double y,double z,int w,int h,int d,int u,int v,double limb,double t){
        double yaw=.32+.12*Math.sin(t*.7),pitch=.70+.06*Math.sin(t*1.7);
        Vec3[] vertices=new Vec3[8];
        for(int k=0;k<8;k++){
            Vec3 c=CORNERS[k];Vec3 local=rotate(new Vec3(c.x*w/2,c.y*h/2,c.z*d/2),limb,0).add(x,y,z);
            vertices[k]=rotate(local,pitch,yaw);
        }
        // bottom-left, bottom-right, top-right, top-left. UVs match standard skin unwrap.
        add(quads,vertices,new int[]{0,1,2,3},u+d+w+d,v+d,w,h,238);
        add(quads,vertices,new int[]{5,4,7,6},u+d,v+d,w,h,210);
        add(quads,vertices,new int[]{4,0,3,7},u,v+d,d,h,190);
        add(quads,vertices,new int[]{1,5,6,2},u+d+w,v+d,d,h,205);
        add(quads,vertices,new int[]{3,2,6,7},u+d,v,w,d,255);
        add(quads,vertices,new int[]{4,5,1,0},u+d+w,v,w,d,170);
    }
    private static void add(List<Quad> out,Vec3[] vertices,int[] ids,int x,int y,int w,int h,int light){
        Vec3[] p=new Vec3[4];double depth=0;for(int i=0;i<4;i++){p[i]=vertices[ids[i]];depth+=p[i].z;}
        float u0=x/64f,u1=(x+w)/64f,v0=y/64f,v1=(y+h)/64f;
        out.add(new Quad(p,new float[][]{{u0,v1},{u1,v1},{u1,v0},{u0,v0}},depth/4,light));
    }
}
