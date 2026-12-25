package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.SoulCoreFlight;
import com.cyberspectraa.spacesoul.space.PlanetSurfaces;
import com.cyberspectraa.spacesoul.space.NaturalTravel;
import net.minecraft.world.level.Level;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.Locale;

@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class EnvironmentHud {
    @SubscribeEvent public static void register(RegisterGuiOverlaysEvent e){
        e.registerAboveAll("planet_environment",(gui,g,partial,w,h)->{
            var mc=Minecraft.getInstance();
            if(mc.player==null||mc.level==null||mc.options.hideGui)return;
            var surface=PlanetSurfaces.of(mc.level.dimension());
            if(surface==null&&(!Level.OVERWORLD.equals(mc.level.dimension())||!SoulCoreFlight.hasCore(mc.player)||!mc.player.getAbilities().flying))return;
            boolean shield=SoulCoreFlight.hasCore(mc.player)||mc.player.isCreative()||mc.player.isSpectator();
            int x=8,y=8;
            g.fill(x,y,x+150,y+39,0xc0111724);
            g.drawString(mc.font,(surface==null?"Earth":surface.title())+" | "+String.format(Locale.ROOT,"%.2fg",surface==null?1:surface.gravity),x+5,y+5,0xffb8d7f1,false);
            g.drawString(mc.font,shield?"CORE SHIELD ACTIVE":"UNPROTECTED",x+5,y+17,shield?0xff76e8ba:0xffff7777,false);
            String hint=mc.player.getAbilities().flying?"Launch at Y "+NaturalTravel.launchAltitude(mc.level):"Fly up to depart";
            g.drawString(mc.font,hint,x+5,y+28,0xffaab9cf,false);
        });
    }
}
