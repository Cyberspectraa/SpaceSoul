package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.npc.HumanPilot;
import com.cyberspectraa.spacesoul.ship.KestrelEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
final class HumanPilotRenderer extends MobRenderer<HumanPilot,PlayerModel<HumanPilot>> {
    private static final class PilotModel extends PlayerModel<HumanPilot>{
        PilotModel(EntityRendererProvider.Context c,boolean slim){super(c.bakeLayer(slim?ModelLayers.PLAYER_SLIM:ModelLayers.PLAYER),slim);}
        @Override public void setupAnim(HumanPilot pilot,float walk,float amount,float age,float yaw,float pitch){
            boolean seated=pilot.getVehicle() instanceof KestrelEntity;
            super.setupAnim(pilot,seated?0:walk,seated?0:amount,age,yaw,pitch);
            if(seated){
                body.xRot=0;body.yRot=0;body.zRot=0;jacket.copyFrom(body);
                rightArm.xRot=-1.10f;leftArm.xRot=-1.10f;
                rightArm.yRot=-.12f;leftArm.yRot=.12f;
                rightArm.zRot=0;leftArm.zRot=0;
                rightSleeve.copyFrom(rightArm);leftSleeve.copyFrom(leftArm);
            }
        }
    }
    private final PilotModel wide,slim;
    HumanPilotRenderer(EntityRendererProvider.Context c){super(c,new PilotModel(c,false),.35f);wide=(PilotModel)model;slim=new PilotModel(c,true);addLayer(new net.minecraft.client.renderer.entity.layers.ItemInHandLayer<>(this,c.getItemInHandRenderer()));}
    @Override public ResourceLocation getTextureLocation(HumanPilot pilot){return HumanPilotSkins.texture(pilot.getUUID());}
    @Override public void render(HumanPilot pilot,float yaw,float partial,PoseStack p,MultiBufferSource b,int light){
        model=pilot.appearance().slim()?slim:wide;model.setAllVisible(true);
        p.pushPose();try{
            if(pilot.getVehicle() instanceof KestrelEntity ship)ShipRenderTransform.pilot(p,ship,partial,ship.getYRot());
            super.render(pilot,yaw,partial,p,b,light);
        }finally{p.popPose();}
    }
}
