package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.item.AtmosphereDisc;
import com.cyberspectraa.spacesoul.space.PlanetSurfaces;
import com.cyberspectraa.spacesoul.space.SpaceTravel;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import static com.cyberspectraa.spacesoul.client.SpaceVisualMath.*;

@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT)
public final class AtmosphereFieldRenderer {
    @SubscribeEvent public static void render(RenderPlayerEvent.Post e){
        var player=e.getEntity();
        if(!(player instanceof AbstractClientPlayer)||!AtmosphereDisc.equipped(player)||player.isSpectator()||player.isInvisible())return;
        var pose=e.getPoseStack();
        // Approximate chest position in the normal standing/crouching render pose.
        pose.pushPose();
        pose.translate(0,1.5,0);
        pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-player.yBodyRot));
        if(player.isCrouching())pose.translate(0,-.15,0);
        Matrix4f m=pose.last().pose();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.disableCull();
        BufferBuilder b=Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        for(int i=0;i<3;i++){
            double size=.115-i*.028,z=.16+i*.004;
            int c=i==0?0x52616c:i==1?0x263d4b:0x82e4e5;
            vertex(b,m,-size,-size,z,c,255);vertex(b,m,size,-size,z,c,255);
            vertex(b,m,size,size,z,c,255);vertex(b,m,-size,size,z,c,255);
        }
        BufferUploader.drawWithShader(b.end());
        pose.popPose();
        boolean active=SpaceTravel.SPACE.equals(player.level().dimension())||PlanetSurfaces.of(player.level().dimension())!=null||player.isInWater();
        if(active){
            double time=player.tickCount+e.getPartialTick();
            double h=player.getBbHeight(),radius=.60;
            m=pose.last().pose();
            RenderSystem.depthMask(false);
            b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
            for(int j=0;j<8;j++)for(int i=0;i<16;i++){
                double a=i*Math.PI/8,d=(i+1)*Math.PI/8;
                double y=j*Math.PI/8,v=(j+1)*Math.PI/8;
                int alpha=channel(10+9*(.5+.5*Math.sin(time*.10+j*.8+i*.4)));
                int c=0x76d5e4;
                shell(b,m,a,y,radius,h,c,alpha);shell(b,m,d,y,radius,h,c,alpha);
                shell(b,m,d,v,radius,h,c,alpha);shell(b,m,a,v,radius,h,c,alpha);
            }
            BufferUploader.drawWithShader(b.end());
            // Keep the translucent field faint and avoid blocking depth writes for other geometry.
            RenderSystem.depthMask(true);
        }
        RenderSystem.enableCull();RenderSystem.disableBlend();
    }
    private static void shell(BufferBuilder b,Matrix4f m,double a,double t,double r,double h,int c,int alpha){
        vertex(b,m,Math.cos(a)*Math.sin(t)*r,h*.5+Math.cos(t)*(h*.5+.16),Math.sin(a)*Math.sin(t)*r,c,alpha);
    }
    private static void vertex(BufferBuilder b,Matrix4f m,double x,double y,double z,int c,int a){
        b.vertex(m,(float)x,(float)y,(float)z).color((c>>16)&255,(c>>8)&255,c&255,a).endVertex();
    }
}
