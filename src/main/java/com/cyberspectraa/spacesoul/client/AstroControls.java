package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.cyberspectraa.spacesoul.space.SpaceTravel;
import com.cyberspectraa.spacesoul.space.SolarSystem;
import com.cyberspectraa.spacesoul.flight.AstroFlight;
import com.cyberspectraa.spacesoul.flight.TravelIntent;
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
    private static final KeyMapping ATLAS=new KeyMapping("key.spacesoul.atlas",GLFW.GLFW_KEY_B,CAT);
    static boolean showMinimap=false;
    static double atlasBodyScale=1;
    static boolean autoEntry=false;
    static String atlasKey(){return ATLAS.getTranslatedKeyMessage().getString();}
    static String flightKey(){return TOGGLE.getTranslatedKeyMessage().getString();}
    private static boolean sent;
    private AstroControls(){}
    @Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
    public static final class Keys{
        @SubscribeEvent public static void register(RegisterKeyMappingsEvent e){
            e.register(ATLAS);e.register(TOGGLE);
        }
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        Minecraft mc=Minecraft.getInstance();
        if(mc.player==null||mc.level==null||!SpaceTravel.SPACE.equals(mc.level.dimension())){
            AstroNetwork.resetClient();sent=false;
            while(TOGGLE.consumeClick()){}while(ATLAS.consumeClick()){}
            return;
        }
        if(mc.screen==null){
            if(ATLAS.consumeClick())mc.setScreen(new DestinationAtlas());
            else if(TOGGLE.consumeClick())AstroNetwork.send(TravelIntent.control(TravelIntent.Kind.TOGGLE));
        }
        var snapshot=AstroNetwork.client();
        if(snapshot.automatic()&&mc.screen==null){
            String body=AstroFlight.BODIES.get(Math.max(0,Math.min(AstroFlight.BODIES.size()-1,snapshot.target())));
            var sample=AstroNetwork.sample(mc.level.getDayTime(),0);
            var eye=mc.player.getEyePosition().add(sample.offset());
            var d=(body.equals("minor_belt")?com.cyberspectraa.spacesoul.space.AsteroidBelt.nearest(eye,sample.day(),sample.partial()):SolarSystem.bodyCenter(body,sample.day(),sample.partial())).subtract(eye);
            float yaw=(float)Math.toDegrees(Math.atan2(-d.x,d.z)),pitch=(float)-Math.toDegrees(Math.atan2(d.y,Math.hypot(d.x,d.z)));
            mc.player.setYRot(mc.player.getYRot()+Mth.wrapDegrees(yaw-mc.player.getYRot())*.28f);
            mc.player.setXRot(mc.player.getXRot()+(pitch-mc.player.getXRot())*.2f);
        }
        boolean thrust=snapshot.enabled()&&!snapshot.automatic()&&snapshot.eligible()&&mc.screen==null&&mc.options.keyUp.isDown();
        if(thrust){if(!sent||mc.player.tickCount%3==0)AstroNetwork.send(TravelIntent.control(TravelIntent.Kind.THRUST_ON));}
        else if(sent)AstroNetwork.send(TravelIntent.control(TravelIntent.Kind.THRUST_OFF));
        sent=thrust;
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){
        AstroNetwork.resetClient();
        AstroNetwork.clearCue();
        sent=false;
    }
}
