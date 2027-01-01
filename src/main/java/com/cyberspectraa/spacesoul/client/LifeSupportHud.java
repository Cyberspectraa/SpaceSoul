package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.cyberspectraa.spacesoul.item.AtmosphereDisc;
import com.cyberspectraa.spacesoul.space.*;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class LifeSupportHud {
    @SubscribeEvent public static void register(RegisterGuiOverlaysEvent e){
        e.registerAboveAll("life_support",(gui,g,partial,w,h)->{
            var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null||mc.screen!=null||mc.options.hideGui||mc.player.isCreative()||mc.player.isSpectator())return;
            boolean space=CompressedSol.vacuum(mc.level);
            if(!space&&PlanetSurfaces.of(mc.level.dimension())==null)return;
            boolean shield=AtmosphereDisc.equipped(mc.player)||AstroNetwork.life().shield();
            int x=13,y=65,c=shield?0xff9cdccb:0xffff9b83;
            g.drawString(mc.font,shield?"Field active | Breathable":"Field offline | No air",x,y,c,true);
            if(!space)g.drawString(mc.font,(shield?"Regulated | Outside ":"Outside ")+AstroNetwork.life().temperature()+" C",x,y+11,0xffb9c8d1,true);
        });
    }
}
