package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.ship.KestrelEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Native-font painted registration on the approved static hull surfaces.
 * All positions here use R2 runtime model units (16 per metre). */
final class VesselPlate {
    private static final ResourceLocation WHITE=new ResourceLocation("spacesoul","textures/entity/kestrel_white.png");
    static void render(KestrelEntity ship,PoseStack p,MultiBufferSource b,int light){
        if(ship.registration().isEmpty()||ship.distanceToSqr(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition())>64*64)return;
        p.pushPose();
        float width,height;
        if(ship.swift()){
            // Existing Flush nose sensor face, outward -Z, no added geometry beyond the panel.
            p.translate(0,17.40,-71.904);p.mulPose(Axis.YP.rotationDegrees(180));
            width=6.70f;height=2.18f;
        }else{
            // Rear-right lower fuselage cap, under drive nacelle and outside ramp sweep.
            p.translate(1.35*16,.59*16,5.623*16);
            width=.80f*16;height=.30f*16;
        }
        // Small dark enamel marking, lit by ordinary world lighting, not emissive.
        var v=b.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        float w=width/2,h=height/2;
        float[][] q={{-w,-h,0},{w,-h,0},{w,h,0},{-w,h,0}};
        for(int i=0;i<4;i++)v.vertex(p.last().pose(),q[i][0],q[i][1],q[i][2]).color(48,49,49,255).uv(i==1||i==2?1:0,i<2?1:0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(p.last().normal(),0,0,1).endVertex();
        Font font=Minecraft.getInstance().font;
        line(p,b,font,ship.registration(),width*.92f,height*.48f,.82f*height/2,0xffe5e1d5,light);
        line(p,b,font,ship.vesselName(),width*.90f,height*.35f,-.05f*height,0xffc5c5bc,light);
        p.popPose();
    }
    private static void line(PoseStack p,MultiBufferSource b,Font font,String text,float width,float height,float top,int color,int light){
        float scale=Math.min(height/9, width/Math.max(1,font.width(text)));
        p.pushPose();p.translate(-font.width(text)*scale/2,top,.016);p.scale(scale,-scale,scale);
        font.drawInBatch(text,0,0,color,false,p.last().pose(),b,Font.DisplayMode.NORMAL,0,light);
        p.popPose();
    }
    private VesselPlate(){}
}
