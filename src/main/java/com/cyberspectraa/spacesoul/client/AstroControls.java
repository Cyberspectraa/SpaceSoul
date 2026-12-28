package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.cyberspectraa.spacesoul.space.SpaceTravel;
import com.cyberspectraa.spacesoul.space.SolarSystem;
import com.cyberspectraa.spacesoul.flight.AstroFlight;
import com.cyberspectraa.spacesoul.flight.AdaptiveCruise;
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
    static boolean aimAssist=true;
    static String atlasKey(){return ATLAS.getTranslatedKeyMessage().getString();}
    static String flightKey(){return TOGGLE.getTranslatedKeyMessage().getString();}
    private static int sent=-1;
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
            AstroNetwork.resetFlightClient();sent=-1;
            if(mc.player==null||!(mc.player.getVehicle() instanceof com.cyberspectraa.spacesoul.ship.KestrelEntity ship)||!ship.nomad())AstroNetwork.resetCommsClient();
            while(TOGGLE.consumeClick()){}while(ATLAS.consumeClick()){}
            return;
        }
        if(mc.screen==null){
            if(ATLAS.consumeClick())mc.setScreen(new DestinationAtlas());
            else if(TOGGLE.consumeClick())AstroNetwork.send(TravelIntent.control(TravelIntent.Kind.TOGGLE));
        }
        var snapshot=AstroNetwork.client();
        boolean ship=mc.player.getVehicle() instanceof com.cyberspectraa.spacesoul.ship.KestrelEntity;
        if(snapshot.automatic()&&!ship&&mc.screen==null){
            String body=AstroFlight.BODIES.get(Math.max(0,Math.min(AstroFlight.BODIES.size()-1,snapshot.target())));
            var sample=AstroNetwork.sample(mc.level.getDayTime(),0);
            var eye=mc.player.getEyePosition().add(sample.offset());
            var d=SolarSystem.bodyCenter(body,sample.day(),sample.partial()).subtract(eye);
            float yaw=(float)Math.toDegrees(Math.atan2(-d.x,d.z)),pitch=(float)-Math.toDegrees(Math.atan2(d.y,Math.hypot(d.x,d.z)));
            mc.player.setYRot(mc.player.getYRot()+Mth.wrapDegrees(yaw-mc.player.getYRot())*.28f);
            mc.player.setXRot(mc.player.getXRot()+(pitch-mc.player.getXRot())*.2f);
        }
        int mask=0;
        if(snapshot.enabled()&&!snapshot.automatic()&&snapshot.eligible()&&mc.screen==null){
            if(mc.options.keyUp.isDown())mask|=AdaptiveCruise.FORWARD;
            if(mc.options.keyDown.isDown())mask|=AdaptiveCruise.BACK;
            if(mc.options.keyLeft.isDown())mask|=AdaptiveCruise.LEFT;
            if(mc.options.keyRight.isDown())mask|=AdaptiveCruise.RIGHT;
            if(mc.options.keyJump.isDown())mask|=AdaptiveCruise.UP;
            if(ship?mc.options.keySprint.isDown():mc.options.keyShift.isDown())mask|=AdaptiveCruise.DOWN;
            if(!ship&&mc.options.keySprint.isDown())mask|=AdaptiveCruise.BOOST;
            if(aimAssist&&!(ship&&KestrelControls.mouseSteering()))mask|=AdaptiveCruise.ASSIST;
        }
        // Only gentle tracking inside the player's existing aim cone, while holding forward.
        if((mask&AdaptiveCruise.ASSIST)!=0&&AdaptiveCruise.forwardOnly(mask)){
            String body=AstroFlight.BODIES.get(Math.max(0,Math.min(AstroFlight.BODIES.size()-1,snapshot.target())));
            var sample=AstroNetwork.sample(mc.level.getDayTime(),0);
            var d=SolarSystem.bodyCenter(body,sample.day(),sample.partial()).subtract(mc.player.getEyePosition().add(sample.offset()));
            double weight=AdaptiveCruise.assistWeight(mc.player.getLookAngle().normalize().dot(d.normalize()));
            if(weight>0){
                float yaw=(float)Math.toDegrees(Math.atan2(-d.x,d.z)),pitch=(float)-Math.toDegrees(Math.atan2(d.y,Math.hypot(d.x,d.z)));
                mc.player.setYRot(mc.player.getYRot()+Mth.wrapDegrees(yaw-mc.player.getYRot())*(float)(weight*.22));
                mc.player.setXRot(mc.player.getXRot()+(pitch-mc.player.getXRot())*(float)(weight*.22));
            }
        }
        if(snapshot.enabled()&&!snapshot.automatic()&&snapshot.eligible()){
            if(mask!=sent||mc.player.tickCount%3==0)AstroNetwork.send(TravelIntent.move(mask));
            sent=mask;
        }else sent=-1;
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){
        AstroNetwork.resetClient();
        AstroNetwork.clearCue();AstroNetwork.resetLife();
        sent=-1;
    }
}
