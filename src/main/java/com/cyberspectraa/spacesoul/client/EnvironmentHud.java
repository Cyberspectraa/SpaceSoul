package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.SoulCoreFlight;
import com.cyberspectraa.spacesoul.space.PlanetSurfaces;
import com.cyberspectraa.spacesoul.space.NaturalTravel;
import com.cyberspectraa.spacesoul.space.WorldHazards;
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
            if(mc.player==null||mc.level==null||mc.options.hideGui||mc.screen!=null)return;
            var surface=PlanetSurfaces.of(mc.level.dimension());
            if(surface==null&&(!Level.OVERWORLD.equals(mc.level.dimension())||(!SoulCoreFlight.hasCore(mc.player)&&!mc.player.isCreative()&&!(mc.player.getVehicle() instanceof com.cyberspectraa.spacesoul.ship.KestrelEntity))||(!mc.player.getAbilities().flying&&!(mc.player.getVehicle() instanceof com.cyberspectraa.spacesoul.ship.KestrelEntity))))return;
            boolean shield=com.cyberspectraa.spacesoul.item.AtmosphereDisc.equipped(mc.player)||mc.player.isCreative()||mc.player.isSpectator();
            int x=8,y=8;
            g.drawString(mc.font,(surface==null?"Earth":surface.atmosphereOnly()?(surface==PlanetSurfaces.SUN?"Inside Sun": "Inside "+surface.title()):surface.title())+" | "+String.format(Locale.ROOT,"%.2fg",surface==null?1:surface.gravity),x+5,y+5,0xffeeeeee,true);

            String hint=surface==PlanetSurfaces.SUN?(mc.player.getY()<150?"Extreme heat | Ascend":"Solar plasma | Ascend to escape"):surface!=null&&surface.atmosphereOnly()?(mc.player.getY()<85?"Deep pressure layer":"Cloud layer | Ascend to escape"):"Launch at Y "+NaturalTravel.launchAltitude(mc.level);
            if(mc.player.getAbilities().flying||mc.player.getVehicle() instanceof com.cyberspectraa.spacesoul.ship.KestrelEntity)g.drawString(mc.font,hint,x+5,y+17,0xffbcbcbc,true);
            if(surface!=null){var event=WorldHazards.active(surface.id,mc.level.getGameTime());
                if(event!=WorldHazards.Event.NONE)g.drawString(mc.font,event.label,x+5,y+39,0xffffbf78,true);}
        });
    }
}
