package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.ship.KestrelEntity;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import java.util.*;

/** Translucent canopy must never hide other ships or passengers through depth writes.
 * Draw visible glass after entity/particle buffers have completed, using the
 * exact same model transform as the opaque hull. No second entity render. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT)
public final class NomadGlazing {
    private record Glass(Matrix4f pose,float alpha,double distance,List<NomadMesh.Face> faces){}
    private static final List<Glass> pending=new ArrayList<>();
    private static boolean collecting;
    static void queue(KestrelEntity ship,Matrix4f pose,float alpha){
        queue(ship,pose,alpha,NomadRenderer.glazing());
    }
    static void queue(KestrelEntity ship,Matrix4f pose,float alpha,List<NomadMesh.Face> faces){
        if(!collecting||pending.size()>=128||faces.isEmpty())return;
        var mc=Minecraft.getInstance();
        if(mc.level!=ship.level())return;
        pending.add(new Glass(new Matrix4f(pose),alpha,ship.position().distanceToSqr(mc.gameRenderer.getMainCamera().getPosition()),faces));
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent event){
        if(event.getStage()==RenderLevelStageEvent.Stage.AFTER_SKY){
            pending.clear();collecting=true;return;
        }
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
        collecting=false;
        if(pending.isEmpty())return;
        pending.sort(Comparator.comparingDouble(Glass::distance).reversed());
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.setShaderColor(1,1,1,1);
        try{
            BufferBuilder buffer=Tesselator.getInstance().getBuilder();
            buffer.begin(VertexFormat.Mode.TRIANGLES,DefaultVertexFormat.POSITION_COLOR);
            for(Glass glass:pending)for(var face:glass.faces()){
                int c=face.color();
                float r=((c>>16)&255)/255f,g=((c>>8)&255)/255f,b=(c&255)/255f;
                var v=face.vertices();
                for(int i=1;i+1<v.size();i++){
                    vertex(buffer,glass,v.get(0),r,g,b);
                    vertex(buffer,glass,v.get(i),r,g,b);
                    vertex(buffer,glass,v.get(i+1),r,g,b);
                }
            }
            BufferUploader.drawWithShader(buffer.end());
        }finally{
            pending.clear();RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1,1,1,1);
        }
    }
    private static void vertex(BufferBuilder b,Glass glass,NomadMesh.V v,float r,float g,float blue){
        b.vertex(glass.pose(),(float)v.x(),(float)v.y(),(float)v.z()).color(r,g,blue,glass.alpha()).endVertex();
    }
    private NomadGlazing(){}
}
