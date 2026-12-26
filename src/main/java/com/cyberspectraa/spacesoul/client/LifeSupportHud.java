package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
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
            var life=AstroNetwork.life();
            boolean hostile=SpaceTravel.SPACE.equals(mc.level.dimension())||PlanetSurfaces.of(mc.level.dimension())!=null;
            if(!hostile&&life.oxygen()>=OxygenReserve.MAX)return;
            double ratio=Math.max(0,Math.min(1,life.oxygen()/(double)OxygenReserve.MAX));
            int x=13,y=69,c=ratio<.15?0xffff766d:ratio<.35?0xffffbf72:0xff82c9e4;
            g.fill(x,y,x+88,y+18,0xc0182029);g.fill(x,y,x+88,y+1,0xff4c6373);
            g.drawString(mc.font,"O2 "+Math.round(ratio*100)+"%",x+4,y+3,c,false);
            g.fill(x+4,y+13,x+84,y+16,0xff344451);
            g.fill(x+4,y+13,x+4+(int)Math.round(80*ratio),y+16,c);
            if(hostile)g.drawString(mc.font,SpaceTravel.SPACE.equals(mc.level.dimension())?"Vacuum / life support":"External "+life.temperature()+" C",x,y-10,0xffb9c8d1,true);
            if(ratio<=.15)g.drawString(mc.font,ratio==0?"Oxygen depleted!":"Oxygen low",x,y+21,c,true);
        });
    }
}
