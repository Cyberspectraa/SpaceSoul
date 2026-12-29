package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.item.SoulEntities;
import com.cyberspectraa.spacesoul.ship.KestrelEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class KestrelRenderer extends EntityRenderer<KestrelEntity>{
    private static final ResourceLocation WHITE=new ResourceLocation(SpaceSoul.MOD_ID,"textures/entity/kestrel_white.png");
    public KestrelRenderer(EntityRendererProvider.Context context){super(context);shadowRadius=1.5f;}
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(SoulEntities.KESTREL.get(),KestrelRenderer::new);e.registerEntityRenderer(SoulEntities.WAYFARER.get(),WayfarerRenderer::new);e.registerEntityRenderer(SoulEntities.NOMAD.get(),NomadRenderer::new);e.registerEntityRenderer(SoulEntities.SWIFT.get(),SwiftRenderer::new);}
    @Override public ResourceLocation getTextureLocation(KestrelEntity entity){return WHITE;}
    @Override public void render(KestrelEntity ship,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        var mc=net.minecraft.client.Minecraft.getInstance();
        boolean inside=mc.player!=null&&mc.player.getVehicle()==ship&&mc.options.getCameraType().isFirstPerson();
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180-yaw));
        // Cosmetic roll only: preserve level seat and conservative collision envelope.
        if(!inside){pose.translate(0,2,0);pose.mulPose(Axis.ZP.rotationDegrees(ship.bank(partial)));pose.translate(0,-2,0);}
        pose.scale(1/16f,1/16f,1/16f);
        VertexConsumer buffer=buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        for(var group:KestrelGeometry.GROUPS){
            pose.pushPose();
            if(group.tilting()){
                pose.translate(group.x(),group.y(),group.z());
                pose.mulPose(Axis.XP.rotationDegrees(-ship.tilt(partial)));
                pose.translate(-group.x(),-group.y(),-group.z());
            }
            for(var cube:group.cubes()){
                pose.pushPose();
                if(cube.rx()!=0||cube.ry()!=0||cube.rz()!=0){
                    pose.translate(cube.px(),cube.py(),cube.pz());
                    pose.mulPose(Axis.ZP.rotationDegrees(cube.rz()));
                    pose.mulPose(Axis.YP.rotationDegrees(cube.ry()));
                    pose.mulPose(Axis.XP.rotationDegrees(cube.rx()));
                    pose.translate(-cube.px(),-cube.py(),-cube.pz());
                }
                boolean glass=cube.color()==0x527f98;
                // Draw the windshield last using a translucent render layer.
                if(!glass)box(pose,buffer,cube,light,1f);
                pose.popPose();
            }
            pose.popPose();
        }
        VertexConsumer glass=buffers.getBuffer(RenderType.entityTranslucent(WHITE));
        for(var group:KestrelGeometry.GROUPS)for(var cube:group.cubes())if(cube.color()==0x527f98)box(pose,glass,cube,light,inside?.10f:.27f);
        pose.popPose();
        super.render(ship,yaw,partial,pose,buffers,light);
    }
    static void box(PoseStack pose,VertexConsumer v,KestrelGeometry.Cube c,int light,float alpha){
        float x=c.x0(),y=c.y0(),z=c.z0(),X=c.x1(),Y=c.y1(),Z=c.z1();
        int rgb=c.color();
        face(pose,v,rgb,light,alpha,0,0,-1,new float[]{X,y,z,x,y,z,x,Y,z,X,Y,z});
        face(pose,v,rgb,light,alpha,0,0,1,new float[]{x,y,Z,X,y,Z,X,Y,Z,x,Y,Z});
        face(pose,v,rgb,light,alpha,-1,0,0,new float[]{x,y,z,x,y,Z,x,Y,Z,x,Y,z});
        face(pose,v,rgb,light,alpha,1,0,0,new float[]{X,y,Z,X,y,z,X,Y,z,X,Y,Z});
        face(pose,v,rgb,light,alpha,0,1,0,new float[]{x,Y,Z,X,Y,Z,X,Y,z,x,Y,z});
        face(pose,v,rgb,light,alpha,0,-1,0,new float[]{x,y,z,X,y,z,X,y,Z,x,y,Z});
    }
    private static void face(PoseStack pose,VertexConsumer v,int rgb,int light,float alpha,float nx,float ny,float nz,float[] q){
        var mat=pose.last().pose();var normal=pose.last().normal();
        float r=((rgb>>16)&255)/255f,g=((rgb>>8)&255)/255f,b=(rgb&255)/255f;
        for(int i=0;i<4;i++)v.vertex(mat,q[i*3],q[i*3+1],q[i*3+2]).color(r,g,b,alpha)
            .uv(i==0||i==3?0:1,i<2?0:1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(normal,nx,ny,nz).endVertex();
    }
}
