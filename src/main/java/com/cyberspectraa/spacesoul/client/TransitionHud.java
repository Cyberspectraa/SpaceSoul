package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class TransitionHud {
    @SubscribeEvent public static void register(RegisterGuiOverlaysEvent e){
        e.registerAboveAll("transition",(gui,g,partial,w,h)->{
            var mc=Minecraft.getInstance();
            if(mc.player==null||mc.level==null)return;
            var cue=AstroNetwork.cue();if(cue.ticks()<=0)return;
            double age=AstroNetwork.cueAge(),duration=cue.ticks()/20.0;
            if(age>Math.max(6,duration+2)){AstroNetwork.clearCue();return;}
            double t=Math.max(0,Math.min(1,age/duration)),a=cue.finished()?1-t:t;
            int alpha=(int)(240*a*a*(3-2*a));
            if(alpha<3)return;
            g.fill(0,0,w,h,(alpha<<24)|0x080e20);
            if(alpha>55)g.drawCenteredString(mc.font,cue.title(),w/2,h/2-5,0xffdceaff);
        });
    }
}
