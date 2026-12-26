package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.item.AtmosphereDisc;
import com.cyberspectraa.spacesoul.space.PlanetSurfaces;
import com.cyberspectraa.spacesoul.space.SpaceTravel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** A normal player render layer: uses the actual animated body transform, not entity yaw. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class AtmosphereFieldRenderer {
    private static final ResourceLocation DISC=new ResourceLocation(SpaceSoul.MOD_ID,"textures/item/atmosphere_disc.png");
    private static final ResourceLocation FIELD=new ResourceLocation(SpaceSoul.MOD_ID,"textures/entity/atmosphere_field.png");
    private static final int FULL_LIGHT=0xF000F0;
    @SubscribeEvent public static void addLayers(EntityRenderersEvent.AddLayers event){
        for(String skin:event.getSkins()){
            if(event.getSkin(skin) instanceof PlayerRenderer renderer)
                renderer.addLayer(new FieldLayer(renderer,skin.equals("slim")));
        }
    }
    private static final class FieldLayer extends RenderLayer<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>> {
        private final HumanoidModel<AbstractClientPlayer> field;
        FieldLayer(PlayerRenderer renderer,boolean slim){
            super(renderer);
            field=new HumanoidModel<>(LayerDefinition.create(PlayerModel.createMesh(new CubeDeformation(.68f),slim),64,64).bakeRoot());
        }
        @Override public void render(PoseStack pose,MultiBufferSource buffers,int light,AbstractClientPlayer player,
                float limbSwing,float limbAmount,float partial,float age,float yaw,float pitch){
            if(!AtmosphereDisc.equipped(player)||player.isInvisible()||player.isSpectator())return;
            boolean active=SpaceTravel.SPACE.equals(player.level().dimension())||PlanetSurfaces.of(player.level().dimension())!=null||player.isInWater();
            var parent=getParentModel();
            pose.pushPose();
            parent.body.translateAndRotate(pose);
            // Player model units: torso extends from y=0 to y=12, front is negative z.
            // Device sits just outside the jacket layer. The back is a dim field echo,
            // not a second physical device or a depth-test bypass.
            var disc=buffers.getBuffer(RenderType.entityCutoutNoCull(DISC));
            quad(disc,pose,-.171875f,1,1,1,1,false);
            quad(disc,pose,-.1875f,1,1,1,1,false);
            if(active){
                var projection=buffers.getBuffer(RenderType.entityTranslucent(DISC));
                quad(projection,pose,.184f,.42f,.87f,1,.48f,true);
            }
            pose.popPose();
            if(active){
                parent.copyPropertiesTo(field);
                field.setAllVisible(true);
                field.hat.visible=false;
                float pulse=.82f+.12f*(float)Math.sin(age*.09f);
                // Expanded voxel skin follows all animated limbs. The world depth test
                // remains enabled; only the shell itself overlays the character.
                field.renderToBuffer(pose,buffers.getBuffer(RenderType.entityTranslucent(FIELD)),
                    FULL_LIGHT,OverlayTexture.NO_OVERLAY,.52f,.89f,1f,pulse);
            }
        }
    }
    private static void quad(VertexConsumer v,PoseStack pose,float z,float r,float g,float b,float a,boolean back){
        var mat=pose.last().pose();var norm=pose.last().normal();
        float x=.153f,y=.27f,h=.153f,n=back?1:-1;
        v.vertex(mat,-x,y-h,z).color(r,g,b,a).uv(0,0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL_LIGHT).normal(norm,0,0,n).endVertex();
        v.vertex(mat,-x,y+h,z).color(r,g,b,a).uv(0,1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL_LIGHT).normal(norm,0,0,n).endVertex();
        v.vertex(mat,x,y+h,z).color(r,g,b,a).uv(1,1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL_LIGHT).normal(norm,0,0,n).endVertex();
        v.vertex(mat,x,y-h,z).color(r,g,b,a).uv(1,0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL_LIGHT).normal(norm,0,0,n).endVertex();
    }
}
