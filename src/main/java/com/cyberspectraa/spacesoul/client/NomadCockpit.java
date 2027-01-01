package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.cyberspectraa.spacesoul.ship.KestrelEntity;
import com.cyberspectraa.spacesoul.ship.NomadPanel;
import com.cyberspectraa.spacesoul.ship.SwiftPanel;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** First-person dashboard interaction. Opens the existing menus; the server still
 * validates every flight, speed and communications action. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT)
public final class NomadCockpit {
    static boolean holding(KestrelEntity ship){
        var state=AstroNetwork.client();
        return NomadPanel.interactive(ship.space(),ship.space()&&state.automatic(),ship.space()&&state.enabled(),ship.actualSpeed());
    }
    static NomadPanel.Panel target(KestrelEntity ship,float partial){
        var mc=Minecraft.getInstance();
        if(mc.screen!=null||mc.player==null||mc.player.getVehicle()!=ship||!mc.options.getCameraType().isFirstPerson())return NomadPanel.Panel.NONE;
        var eye=mc.player.getEyePosition(partial).subtract(ship.getPosition(partial));
        var look=mc.player.getViewVector(partial);
        float yaw=Mth.rotLerp(partial,ship.yRotO,ship.getYRot());
        return ship.swift()?SwiftPanel.hit(eye.x,eye.y,eye.z,look.x,look.y,look.z,yaw,ship.hullPitch(partial)):NomadPanel.hit(eye.x,eye.y,eye.z,look.x,look.y,look.z,yaw,ship.hullPitch(partial));
    }
    private static boolean suppressOffhand;
    @SubscribeEvent public static void use(InputEvent.InteractionKeyMappingTriggered e){
        if(!e.isUseItem())return;
        if(e.getHand()!=net.minecraft.world.InteractionHand.MAIN_HAND){
            if(suppressOffhand){e.setCanceled(true);e.setSwingHand(false);suppressOffhand=false;}
            return;
        }
        suppressOffhand=false;
        var mc=Minecraft.getInstance();
        if(mc.player==null||!(mc.player.getVehicle() instanceof KestrelEntity ship)||!ship.modern())return;
        var panel=target(ship,mc.getFrameTime());if(panel==NomadPanel.Panel.NONE)return;
        suppressOffhand=true;e.setCanceled(true);e.setSwingHand(false);
        if(panel!=NomadPanel.Panel.NAVIGATION&&!holding(ship)){
            mc.player.displayClientMessage(Component.literal("Hold position to operate the cockpit screens."),true);return;
        }
        switch(panel){
            case COMMS->mc.setScreen(new NomadCommsScreen());
            case NAVIGATION->{
                if(ship.space()&&!com.cyberspectraa.spacesoul.space.DeepSpace.is(mc.level))AstroNetwork.openNavigation();
                else if(com.cyberspectraa.spacesoul.space.DeepSpace.is(mc.level))mc.player.displayClientMessage(Component.literal("No stellar navigation in Deep Space staging."),true);
                else mc.player.displayClientMessage(Component.literal("Launch into space to use the navigation atlas."),true);
            }
            case FLIGHT->mc.setScreen(new NomadFlightScreen());
            default->{}
        }
    }
    private NomadCockpit(){}
}
