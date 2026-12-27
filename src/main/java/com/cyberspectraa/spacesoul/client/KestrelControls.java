package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.ship.*;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT)
public final class KestrelControls {
    private static int last=-1,shipId=-1;
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        var mc=Minecraft.getInstance();
        if(mc.player==null||!(mc.player.getVehicle() instanceof KestrelEntity ship)){last=-1;shipId=-1;return;}
        if(shipId!=ship.getId()){last=-1;shipId=ship.getId();}
        int mask=0;
        if(mc.screen==null){
            if(mc.options.keyUp.isDown())mask|=KestrelPhysics.FORWARD;
            if(mc.options.keyDown.isDown())mask|=KestrelPhysics.BACK;
            if(mc.options.keyLeft.isDown())mask|=KestrelPhysics.LEFT;
            if(mc.options.keyRight.isDown())mask|=KestrelPhysics.RIGHT;
            if(mc.options.keyJump.isDown())mask|=KestrelPhysics.UP;
            if(mc.options.keySprint.isDown())mask|=KestrelPhysics.DOWN;
        }
        if(last!=mask||mc.player.tickCount%3==0){AstroNetwork.shipInput(mask);last=mask;}
    }
}
