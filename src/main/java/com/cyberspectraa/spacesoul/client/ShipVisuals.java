package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.ship.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.resources.ResourceLocation;

/** Shared Minecraft fire sprite, cockpit palette and bounded speed streaks. */
final class ShipVisuals {
    private static final ResourceLocation FIRE=new ResourceLocation("minecraft","block/fire_0");
    private static final ResourceLocation WHITE=new ResourceLocation("spacesoul","textures/entity/kestrel_white.png");
    static void fire(PoseStack p,MultiBufferSource b,float x,float y,float z,float width,float length,boolean rear){
        if(length<.18f)return;
        var sprite=Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(FIRE);
        var v=b.getBuffer(RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS));
        // Two crossed, tapered sheets per nozzle. Vanilla animated sprite supplies flicker.
        for(int i=0;i<2;i++){
            float dx=i==0?width:0,dz=i==0?0:width;
            if(rear){
                float dy=i==0?0:width;
                quad(p,v,new float[][]{{x-dx,y-dy,z},{x+dx,y+dy,z},{x+dx*.20f,y+dy*.20f,z+length},{x-dx*.20f,y-dy*.20f,z+length}},sprite.getU0(),sprite.getV1(),sprite.getU1(),sprite.getV0(),0xffffff);
            }else quad(p,v,new float[][]{{x-dx,y,z-dz},{x+dx,y,z+dz},{x+dx*.20f,y-length,z+dz*.20f},{x-dx*.20f,y-length,z-dz*.20f}},sprite.getU0(),sprite.getV1(),sprite.getU1(),sprite.getV0(),0xffffff);
        }
    }
    /** Compact stepped pixel-like plume; no flame sprite or allocation of particle entities. */
    static void exhaust(PoseStack p,MultiBufferSource b,float x,float y,float z,float width,float length,boolean rear,boolean vacuum){
        if(length<.18f)return;
        var v=b.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        int[] colours=vacuum?new int[]{0xe3e2da,0xb0c5ca,0x657d86}:new int[]{0xf3dfb8,0xd6a56b,0x8b6449};
        for(int i=0;i<3;i++){float a=length*i/3f,c=length*(i+1)/3f,r=width*(1-i*.27f),s=width*(1-(i+1)*.27f);
            for(int k=0;k<2;k++){float dx=k==0?r:0,dy=k==1?r:0,ex=k==0?s:0,ey=k==1?s:0;
                float[][] q=rear?new float[][]{{x-dx,y-dy,z+a},{x+dx,y+dy,z+a},{x+ex,y+ey,z+c},{x-ex,y-ey,z+c}}:new float[][]{{x-dx,y-a,z-dy},{x+dx,y-a,z+dy},{x+ex,y-c,z+ey},{x-ex,y-c,z-ey}};
                quad(p,v,q,0,0,1,1,colours[i]);
            }
        }
    }
    static void quad(PoseStack p,VertexConsumer v,float[][] q,float u,float t,float U,float T,int color){
        float r=((color>>16)&255)/255f,g=((color>>8)&255)/255f,b=(color&255)/255f;
        float[][] uv={{u,t},{U,t},{U,T},{u,T}};
        for(int i=0;i<4;i++)v.vertex(p.last().pose(),q[i][0],q[i][1],q[i][2]).color(r,g,b,1).uv(uv[i][0],uv[i][1]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(p.last().normal(),0,1,0).endVertex();
    }
    private static void flat(PoseStack p,VertexConsumer v,float x,float y,float X,float Y,float z,int color){
        quad(p,v,new float[][]{{x,y,z},{X,y,z},{X,Y,z},{x,Y,z}},0,1,1,0,color);
    }
    static void screen(PoseStack p,MultiBufferSource b,float x,float X,float y,float Y,float z,boolean hot){
        var v=b.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        flat(p,v,x,y,X,Y,z,ShipStyle.SCREEN);
        float h=Y-y;
        for(int i=0;i<18;i++){float a=y+.02f*h+i*h/18;flat(p,v,x+.08f,a,X-.08f,a+h*.010f,z+.02f,ShipStyle.SCAN);}
        flat(p,v,x+.12f,Y-h*.028f,X-.12f,Y-h*.008f,z+.03f,hot?ShipStyle.HOT:0x395036);
    }
    static void speed(PoseStack p,MultiBufferSource b,KestrelEntity ship,float partial){
        var mc=Minecraft.getInstance();
        if(mc.player==null||(mc.player.getVehicle()!=ship&&!ship.cabinMember(mc.player))||mc.options.hideGui)return;
        double strength=ShipStyle.streaks(ship.actualSpeed(),ship.space());
        if(strength<.01)return;
        int count=switch(mc.options.particles().get()){case ALL->32;case DECREASED->16;default->8;};
        var v=b.getBuffer(RenderType.lines());
        double time=(ship.tickCount+partial)*(.055+.11*strength);
        for(int i=0;i<count;i++){
            double angle=i*2.39996323,radius=66+(i*31%78);
            float x=(float)(Math.cos(angle)*radius),y=(float)(21+Math.sin(angle)*radius);
            double phase=time+i*.61803399;phase-=Math.floor(phase);
            float z=(float)(-220+440*phase),end=(float)(z+12+48*strength);
            float a=(float)(strength*.48*Math.sin(Math.PI*phase));
            v.vertex(p.last().pose(),x,y,z).color(.78f,.9f,1,a).normal(p.last().normal(),0,0,1).endVertex();
            v.vertex(p.last().pose(),x,y,end).color(.78f,.9f,1,0).normal(p.last().normal(),0,0,1).endVertex();
        }
    }
    private ShipVisuals(){}
}
