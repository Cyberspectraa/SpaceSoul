package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.ship.*;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.Locale;
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class KestrelHud {
    @SubscribeEvent public static void register(RegisterGuiOverlaysEvent e){
        e.registerAboveAll("kestrel_instruments",(gui,g,partial,w,h)->{
            var mc=Minecraft.getInstance();
            if(mc.player==null||mc.screen!=null||mc.options.hideGui||!(mc.player.getVehicle() instanceof KestrelEntity ship))return;
            if(ship.physicalInstruments()&&mc.options.getCameraType().isFirstPerson())return;
            int width=Math.min(200,w-16),x=(w-width)/2,y=h-88;
            if(y<35||width<100)return;
            boolean space=ship.space();double speed=space?AstroNetwork.client().speed():ship.actualSpeed();
            g.fill(x,y,x+width,y+36,0xd91b2730);g.fill(x,y,x+width,y+1,0xff78aebd);
            g.drawString(mc.font,ship.shipName().toUpperCase(Locale.ROOT)+" / "+(space?"SPACE":ship.onGround()?"PARKED":"VTOL"),x+5,y+5,0xff99c8d3,false);
            String setting="SPD "+ship.speedLevel()+"/5";
            g.drawString(mc.font,setting,x+width-5-mc.font.width(setting),y+5,0xffd3e5eb,false);
            g.drawString(mc.font,SolarNavigationHud.speed(speed),x+5,y+17,0xffe6f2f6,false);
            String alt=space?(AstroNetwork.client().enabled()?"CRUISE":"HOLD"):String.format(Locale.ROOT,"Y %.0f / %d",ship.getY(),com.cyberspectraa.spacesoul.space.NaturalTravel.launchAltitude(ship.level()));
            g.drawString(mc.font,alt,x+width-5-mc.font.width(alt),y+17,0xffe6f2f6,false);
            for(int i=0;i<5;i++)g.fill(x+5+i*(width-10)/5,y+29,x+3+(i+1)*(width-10)/5,y+33,i<ship.speedLevel()?0xff86b5b9:0xff394b57);
            g.drawCenteredString(mc.font,space?"Wheel speed | V cruise | NAV screen":"Wheel speed | Space lift | Ctrl descend",w/2,y-11,0xffd3e5eb);
        });
    }
}
