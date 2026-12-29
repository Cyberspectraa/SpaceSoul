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
            float z=-8.8f+25.44f*i;
            side(p,v,-12.30f,15.72f,z+.08f,28.72f,z+18.48f,14/64f,43/64f,28/64f,33/64f,light);
            side(p,v,-11.98f,28.52f,z+.08f,31.32f,z+18.48f,14/64f,19/64f,28/64f,14/64f,light);
        }
        var atlas=Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
        var block=b.getBuffer(RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS));
        var red=atlas.apply(new ResourceLocation("minecraft","block/red_wool"));
        var white=atlas.apply(new ResourceLocation("minecraft","block/white_wool"));
        var wood=atlas.apply(new ResourceLocation("minecraft","block/oak_planks"));
        // Texture the actual R2 pillow, blanket and bunk frame; retain model trim.
        top(p,block,12.17f,26.42f,4.65f,22.71f,11.83f,white,light);
        top(p,block,10.89f,25.62f,12.66f,23.99f,35.99f,red,light);
        side(p,block,10.39f,15.37f,2.57f,21.75f,36.79f,wood.getU0(),wood.getV1(),wood.getU1(),wood.getV0(),light);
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
