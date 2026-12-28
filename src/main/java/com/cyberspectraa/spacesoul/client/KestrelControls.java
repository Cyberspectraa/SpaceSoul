package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.ship.*;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT)
public final class KestrelControls {
    private static boolean mouseSteering=false;
    private static final KeyMapping MOUSE=new KeyMapping("key.spacesoul.mouse_helm",GLFW.GLFW_KEY_R,"key.categories.spacesoul");
    @Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
    public static final class Keys{
        @SubscribeEvent public static void register(RegisterKeyMappingsEvent e){e.register(MOUSE);}
    }
    static boolean mouseSteering(){return mouseSteering;}
    static String mouseKey(){return MOUSE.getTranslatedKeyMessage().getString();}
    static String helmLabel(){return mouseSteering?"Mouse steering: ON":"Mouse steering: OFF";}
    static void toggleMouse(KestrelEntity ship){
        if(!ship.nomad()||!ship.space())return;
        mouseSteering=!mouseSteering;
        selectedSpeed(ship);AstroNetwork.shipInput(mouseSteering?NomadHelm.MOUSE:0,speed);last=-1;
        var player=Minecraft.getInstance().player;
        if(player!=null)player.displayClientMessage(Component.literal(helmLabel()+" (manual cruise only)"),true);
    }
    private static int last=-1,shipId=-1,speed=KestrelPhysics.DEFAULT_SPEED,lastSpeed=-1;
    static int selectedSpeed(KestrelEntity ship){
        if(shipId!=ship.getId()){shipId=ship.getId();speed=ship.speedLevel();last=-1;}
        return speed;
    }
    static void selectSpeed(KestrelEntity ship,int level){
        if(!KestrelPhysics.validSpeed(level))return;
        selectedSpeed(ship);speed=level;
        int mode=ship.nomad()&&ship.space()&&mouseSteering?NomadHelm.MOUSE:0;
        AstroNetwork.shipInput(mode,speed);last=mode;lastSpeed=speed;
    }
    @SubscribeEvent public static void scroll(net.minecraftforge.client.event.InputEvent.MouseScrollingEvent e){
        var mc=Minecraft.getInstance();
        if(mc.screen==null&&mc.player!=null&&mc.player.getVehicle() instanceof KestrelEntity ship){
            if(shipId!=ship.getId()){shipId=ship.getId();speed=ship.speedLevel();last=-1;}
            speed=Math.max(1,Math.min(5,speed+(e.getScrollDelta()>0?1:-1)));e.setCanceled(true);
        }
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        var mc=Minecraft.getInstance();
        if(mc.player==null||!(mc.player.getVehicle() instanceof KestrelEntity ship)){last=-1;shipId=-1;while(MOUSE.consumeClick()){}return;}
        if(shipId!=ship.getId()){last=-1;shipId=ship.getId();speed=ship.speedLevel();}
        while(MOUSE.consumeClick())if(mc.screen==null&&ship.nomad()&&ship.space())toggleMouse(ship);
        int mask=ship.nomad()&&ship.space()&&mouseSteering?NomadHelm.MOUSE:0;
        if(mc.screen==null){
            if(mc.options.keyUp.isDown())mask|=KestrelPhysics.FORWARD;
            if(mc.options.keyDown.isDown())mask|=KestrelPhysics.BACK;
            if(mc.options.keyLeft.isDown())mask|=KestrelPhysics.LEFT;
            if(mc.options.keyRight.isDown())mask|=KestrelPhysics.RIGHT;
            if(mc.options.keyJump.isDown())mask|=KestrelPhysics.UP;
            if(mc.options.keySprint.isDown())mask|=KestrelPhysics.DOWN;
        }
        if(last!=mask||lastSpeed!=speed||mc.player.tickCount%3==0){AstroNetwork.shipInput(mask,speed);last=mask;lastSpeed=speed;}
    }
}
