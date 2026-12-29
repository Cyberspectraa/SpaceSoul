package com.cyberspectraa.spacesoul.client;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.resources.ResourceLocation;

/** Vanilla materials on the approved existing fixtures; no new hull geometry. */
final class NomadFurnishings {
    private static final ResourceLocation CHEST=new ResourceLocation("minecraft","textures/entity/chest/normal.png");
    static void render(PoseStack p,MultiBufferSource b,int light){
        var v=b.getBuffer(RenderType.entityCutoutNoCull(CHEST));
        for(int i=0;i<3;i++){
            float z=3+26*i;
            side(p,v,-10.46f,19.1f,z+.08f,32.7f,z+15.92f,14/64f,43/64f,28/64f,33/64f,light);
            side(p,v,-10.46f,32.7f,z+.08f,39.9f,z+15.92f,14/64f,19/64f,28/64f,14/64f,light);
        }
        var atlas=Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
        var block=b.getBuffer(RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS));
        var red=atlas.apply(new ResourceLocation("minecraft","block/red_wool"));
        var white=atlas.apply(new ResourceLocation("minecraft","block/white_wool"));
        var wood=atlas.apply(new ResourceLocation("minecraft","block/oak_planks"));
        // Existing bench footprint becomes a recognizable narrow bunk.
        top(p,block,11.01f,29.02f,8.01f,20.99f,15,white,light);
        top(p,block,11.01f,29.02f,15,20.99f,38.99f,red,light);
        side(p,block,10.98f,27.01f,8.01f,28.99f,15,white.getU0(),white.getV1(),white.getU1(),white.getV0(),light);
        side(p,block,10.98f,27.01f,15,28.99f,38.99f,red.getU0(),red.getV1(),red.getU1(),red.getV0(),light);
        side(p,block,10.98f,19.01f,6.01f,26.99f,40.99f,wood.getU0(),wood.getV1(),wood.getU1(),wood.getV0(),light);
    }
    private static void side(PoseStack p,VertexConsumer v,float x,float y,float z,float Y,float Z,float u,float t,float U,float T,int light){
        quad(p,v,new float[][]{{x,y,Z},{x,y,z},{x,Y,z},{x,Y,Z}},u,t,U,T,x<0?1:-1,0,0,light);
    }
    private static void top(PoseStack p,VertexConsumer v,float x,float y,float z,float X,float Z,TextureAtlasSprite s,int light){
        quad(p,v,new float[][]{{x,y,z},{X,y,z},{X,y,Z},{x,y,Z}},s.getU0(),s.getV1(),s.getU1(),s.getV0(),0,1,0,light);
    }
    private static void quad(PoseStack p,VertexConsumer v,float[][] a,float u,float t,float U,float T,float nx,float ny,float nz,int light){
        float[][] uv={{u,t},{U,t},{U,T},{u,T}};
        for(int i=0;i<4;i++)v.vertex(p.last().pose(),a[i][0],a[i][1],a[i][2]).color(255,255,255,255).uv(uv[i][0],uv[i][1]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(p.last().normal(),nx,ny,nz).endVertex();
    }
    private NomadFurnishings(){}
}
