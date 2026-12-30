package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.ship.KestrelEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BedRenderer;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Real vanilla UVs and model layers; no copied Minecraft art in the mod.
 * Ship storage and bed interactions are still authoritative on KestrelEntity. */
final class VanillaCabinFurniture {
    private static final ResourceLocation CHEST=new ResourceLocation("minecraft","textures/entity/chest/normal.png");
    private static final ResourceLocation BED=new ResourceLocation("minecraft","textures/entity/bed/red.png");
    private static final class Models{
        static final ModelPart CHEST=ChestRenderer.createSingleBodyLayer().bakeRoot();
        static final ModelPart HEAD=BedRenderer.createHeadLayer().bakeRoot();
        static final ModelPart FOOT=BedRenderer.createFootLayer().bakeRoot();
    }
    static void render(KestrelEntity ship,float partial,PoseStack p,MultiBufferSource buffers,int light){
        // Parent hull uses 16 model units per metre. Vanilla ModelPart uses metres.
        for(int i=0;i<2;i++){
            p.pushPose();p.translate(-1.6325*16,.90*16,(-.8425+i)*16);
            p.mulPose(Axis.YP.rotationDegrees(90));p.scale(16,16,16);
            ModelPart root=Models.CHEST;
            ModelPart lid=root.getChild("lid"),lock=root.getChild("lock");
            // Preserve the approved 65-degree opening envelope and real cargo state.
            lid.xRot=lock.xRot=(float)(-Math.toRadians(65)*ship.lockerOpen(i,partial));
            var v=buffers.getBuffer(RenderType.entityCutoutNoCull(CHEST));
            root.getChild("bottom").render(p,v,light,OverlayTexture.NO_OVERLAY);
            lid.render(p,v,light,OverlayTexture.NO_OVERLAY);
            lock.render(p,v,light,OverlayTexture.NO_OVERLAY);
            lid.xRot=lock.xRot=0;
            p.popPose();
        }
        // Two native bed halves facing forward (head at local Z=-.25).
        bedPiece(p,buffers,Models.HEAD,-.25,light);
        bedPiece(p,buffers,Models.FOOT,.75,light);
    }
    private static void bedPiece(PoseStack p,MultiBufferSource b,ModelPart part,double z,int light){
        p.pushPose();p.translate(.75*16,(.90+9.0/16)*16,z*16);
        p.scale(16,16,16);p.mulPose(Axis.XP.rotationDegrees(90));
        part.render(p,b.getBuffer(RenderType.entityCutoutNoCull(BED)),light,OverlayTexture.NO_OVERLAY);
        p.popPose();
    }
    private VanillaCabinFurniture(){}
}
