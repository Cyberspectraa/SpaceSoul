package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.*;
import com.cyberspectraa.spacesoul.space.SpaceTravel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT)
public final class CosmicTrafficRendering {
    private static CosmicTraffic.Frame previous=new CosmicTraffic.Frame(0,List.of()),current=previous;
    private static Object world;
    @SubscribeEvent public static void render(RenderLevelStageEvent event){
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_ENTITIES)return;
        var mc=Minecraft.getInstance();if(mc.level!=world){world=mc.level;previous=new CosmicTraffic.Frame(0,List.of());current=previous;}
        if(mc.player==null||mc.level==null||!mc.level.dimension().equals(SpaceTravel.SPACE))return;
        var frame=AstroNetwork.traffic();if(frame.contacts().isEmpty()){current=frame;previous=frame;return;}
        if(frame!=current){previous=current;current=frame;}
        double t=Math.max(0,Math.min(1,(System.nanoTime()-AstroNetwork.trafficReceived())/100_000_000.0));
        Vec3 camera=event.getCamera().getPosition(),origin=mc.player.getPosition(event.getPartialTick()).subtract(camera);
        PoseStack pose=event.getPoseStack();var buffers=mc.renderBuffers().bufferSource();
        for(var c:current.contacts()){
            Vec3 rel=c.relative();
            for(var old:previous.contacts())if(old.id().equals(c.id())&&old.relative().distanceToSqr(rel)<64*64){rel=old.relative().lerp(rel,t);break;}
            if(rel.lengthSqr()<9||rel.lengthSqr()>TrafficPolicy.RANGE*TrafficPolicy.RANGE)continue;
            pose.pushPose();Vec3 at=origin.add(rel);pose.translate(at.x,at.y,at.z);
            RebuildShipRenderer.projection(c,pose,buffers);pose.popPose();
        }
        buffers.endBatch();
    }
}
