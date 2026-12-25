package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.cyberspectraa.spacesoul.space.SpaceTravel;
import com.cyberspectraa.spacesoul.space.SolarSystem;
import com.cyberspectraa.spacesoul.flight.AstroFlight;
import net.minecraft.util.Mth;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT)
public final class AstroControls {
    private static final String CAT="key.categories.spacesoul";
    private static final KeyMapping TOGGLE=new KeyMapping("key.spacesoul.cosmic",GLFW.GLFW_KEY_V,CAT);
    private static final KeyMapping FASTER=new KeyMapping("key.spacesoul.faster",GLFW.GLFW_KEY_RIGHT_BRACKET,CAT);
    private static final KeyMapping SLOWER=new KeyMapping("key.spacesoul.slower",GLFW.GLFW_KEY_LEFT_BRACKET,CAT);
    private static final KeyMapping TARGET=new KeyMapping("key.spacesoul.target",GLFW.GLFW_KEY_N,CAT);
    private static final KeyMapping MAP=new KeyMapping("key.spacesoul.map",GLFW.GLFW_KEY_M,CAT);
    private static final KeyMapping GUIDE=new KeyMapping("key.spacesoul.guide",GLFW.GLFW_KEY_G,CAT);
    private static final KeyMapping LAND=new KeyMapping("key.spacesoul.land",GLFW.GLFW_KEY_L,CAT);
    private static final KeyMapping ATLAS=new KeyMapping("key.spacesoul.atlas",GLFW.GLFW_KEY_B,CAT);
    static int mapMode=0;
    private static boolean sent;
    private AstroControls(){}
    @Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
    public static final class Keys{
        @SubscribeEvent public static void register(RegisterKeyMappingsEvent e){
            e.register(TOGGLE);e.register(FASTER);e.register(SLOWER);e.register(TARGET);e.register(MAP);e.register(GUIDE);e.register(LAND);e.register(ATLAS);
        }
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        Minecraft mc=Minecraft.getInstance();
        if(mc.player==null||mc.level==null||!SpaceTravel.SPACE.equals(mc.level.dimension())){
            AstroNetwork.resetClient();sent=false;
            while(TOGGLE.consumeClick()){}while(FASTER.consumeClick()){}while(SLOWER.consumeClick()){}while(TARGET.consumeClick()){}while(MAP.consumeClick()){}while(GUIDE.consumeClick()){}while(LAND.consumeClick()){}while(ATLAS.consumeClick()){}
            return;
        }
        if(mc.screen==null){
            if(ATLAS.consumeClick()){mc.setScreen(new DestinationAtlas());return;}
            while(TOGGLE.consumeClick())AstroNetwork.send(2);
            while(FASTER.consumeClick())AstroNetwork.send(3);
            while(SLOWER.consumeClick())AstroNetwork.send(4);
            while(TARGET.consumeClick())AstroNetwork.send(mc.options.keyShift.isDown()?6:5);
            while(MAP.consumeClick())mapMode=(mapMode+1)%3;
            while(GUIDE.consumeClick())AstroNetwork.send(7);
            while(LAND.consumeClick())AstroNetwork.send(8);
        }
        var snapshot=AstroNetwork.client();
        if(snapshot.automatic()&&mc.screen==null){
            String body=AstroFlight.BODIES.get(Math.max(0,Math.min(AstroFlight.BODIES.size()-1,snapshot.target())));
            var sample=AstroNetwork.sample(mc.level.getDayTime(),0);
            var d=SolarSystem.bodyCenter(body,sample.day(),sample.partial()).subtract(mc.player.getEyePosition().add(sample.offset()));
            float yaw=(float)Math.toDegrees(Math.atan2(-d.x,d.z)),pitch=(float)-Math.toDegrees(Math.atan2(d.y,Math.hypot(d.x,d.z)));
            mc.player.setYRot(mc.player.getYRot()+Mth.wrapDegrees(yaw-mc.player.getYRot())*.28f);
            mc.player.setXRot(mc.player.getXRot()+(pitch-mc.player.getXRot())*.2f);
        }
        boolean thrust=snapshot.enabled()&&!snapshot.automatic()&&snapshot.eligible()&&mc.screen==null&&mc.options.keyUp.isDown();
        if(thrust){if(!sent||mc.player.tickCount%3==0)AstroNetwork.send(1);}
        else if(sent)AstroNetwork.send(0);
        sent=thrust;
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){
        AstroNetwork.resetClient();
        AstroNetwork.clearCue();
        sent=false;
    }
}
