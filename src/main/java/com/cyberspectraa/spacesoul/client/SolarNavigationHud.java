package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.*;
import com.cyberspectraa.spacesoul.space.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.Locale;

/** Minimal vanilla-font status; optional nearby map is off by default. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class SolarNavigationHud {
    static int color(String id){
        var minor=MinorBodies.named(id);if(minor!=null)return minor.tint;
        var extra=ExtendedBodies.named(id);if(extra!=null)return extra.tint;
        if(id.equals("moon"))return 0xbab8b3;
        if(id.equals("sun"))return 0xffcf65;
        return PlanetCatalog.valueOf(id.toUpperCase(Locale.ROOT)).tint;
    }
    static String title(String id){var minor=MinorBodies.named(id);if(minor!=null)return minor.title;return id.substring(0,1).toUpperCase(Locale.ROOT)+id.substring(1);}
    static String distance(double m){
        if(m>=1e9)return String.format(Locale.ROOT,"%.2fM km",m/1e9);
        if(m>=1000)return String.format(Locale.ROOT,"%,.0f km",m/1000);
        return String.format(Locale.ROOT,"%.0f m",m);
    }
    static String speed(double m){
        if(m>=299792458)return String.format(Locale.ROOT,"%.1fc",m/299792458);
        if(m>=1000)return String.format(Locale.ROOT,"%,.0f km/s",m/1000);
        return String.format(Locale.ROOT,"%.0f m/s",m);
    }
    @SubscribeEvent public static void register(RegisterGuiOverlaysEvent e){
        e.registerAboveAll("solar_navigation",(gui,g,partial,w,h)->render(g,partial,w,h));
    }
    private static void render(GuiGraphics g,float partial,int w,int h){
        Minecraft mc=Minecraft.getInstance();
        if(mc.player==null||mc.level==null||mc.screen!=null||mc.options.hideGui||!CompressedSol.vacuum(mc.level))return;
        if(DeepSpace.is(mc.level)){var state=AstroNetwork.client();right(g,"DEEP SPACE / staging",w-7,7,0xffc4d8e0);right(g,(state.enabled()?"Cruise":"Local")+"  "+speed(state.speed()),w-7,18,0xffbcbcbc);right(g,"/spacesoul solreturn",w-7,29,0xffaaaaaa);return;}
        if(!NavigationSpace.compressed()&&mc.player.getVehicle() instanceof com.cyberspectraa.spacesoul.ship.KestrelEntity ship&&ship.physicalInstruments()&&mc.options.getCameraType().isFirstPerson())return;
        var state=AstroNetwork.client();
        var sample=AstroNetwork.sample(mc.level.getDayTime(),partial);
        String id=AstroFlight.BODIES.get(Math.max(0,Math.min(AstroFlight.BODIES.size()-1,state.target())));
        Vec3 pos=mc.player.position().add(NavigationSpace.offset(sample.offset())),center=NavigationSpace.center(id,sample.day(),sample.partial());
        double dist=NavigationSpace.gap(id,pos,sample.day(),sample.partial());
        String line=title(id)+"  "+distance(dist);
        String mode=state.automatic()?"Guided":state.enabled()?"Adaptive cruise":"Local";
        String motion=mode+(state.orbit().isEmpty()?"":" / "+title(state.orbit()))+"  "+speed(state.speed());
        int x=w-7,y=7;
        right(g,line,x,y,0xffeeeeee);
        right(g,motion,x,y+11,0xffbcbcbc);
        right(g,(mc.player.getVehicle() instanceof com.cyberspectraa.spacesoul.ship.KestrelEntity?"NAV screen  ":"")+"["+AstroControls.flightKey()+"] "+(state.enabled()?"Stop":"Cruise"),x,y+22,0xffaaaaaa);
        if(NaturalTravel.landable(id)&&dist<=NavigationSpace.entry(id)&&!state.automatic())right(g,PlanetSurfaces.atmosphereOnly(id)?"Atmosphere entry":"Landing available",x,y+33,0xffa6d39e);
        if(NavigationSpace.compressed()){
            right(g,"SHARED SOL / physical coordinates",x,y+45,0xff9bb4c5);
            right(g,String.format(Locale.ROOT,"X %.0f  Y %.0f  Z %.0f",pos.x,pos.y,pos.z),x,y+56,0xffa6d39e);
            return;
        }
        Vec3 solar=pos.subtract(SolarSystem.sunCenter(sample.day(),sample.partial()));
        boolean insideSun=Math.max(Math.abs(solar.x),Math.max(Math.abs(solar.y),Math.abs(solar.z)))<=SolarSystem.SUN_HALF_EDGE;
        var event=WorldHazards.active(insideSun?"sun":"space",mc.level.getGameTime());
        double heat=SolarHeat.intensity(CloseBodyGeometry.gap(solar.x,solar.y,solar.z,SolarSystem.SUN_HALF_EDGE));
        if(heat>0)right(g,insideSun?"Inside Sun | Extreme heat":"Solar heating "+Math.max(1,Math.round(heat*100))+"%",x,y+33,0xffffa36b);
        if(event!=WorldHazards.Event.NONE)right(g,event.label,x,y+44,0xffffbf78);
        if(state.enabled()&&!state.automatic()){
            String boost=mc.options.keySprint.getTranslatedKeyMessage().getString();
            right(g,mc.player.getVehicle() instanceof com.cyberspectraa.spacesoul.ship.KestrelEntity?"Wheel speed / release to brake":"Move / "+boost+" boost / release to brake",x,y+55,0xff9bb4c5);
        }
        // A compact directional cue without numerical yaw/pitch instructions.
        Vec3 d=center.subtract(pos);
        double yaw=net.minecraft.util.Mth.wrapDegrees(Math.toDegrees(Math.atan2(-d.x,d.z))-mc.player.getYRot());
        double pitch=-Math.toDegrees(Math.atan2(d.y,Math.hypot(d.x,d.z)))-mc.player.getXRot();
        int cx=w/2,cy=h/2;
        int px=cx+(int)Math.round(Math.max(-w*.34,Math.min(w*.34,yaw*w/115))),py=cy+(int)Math.round(Math.max(-h*.30,Math.min(h*.30,pitch*h/90)));
        boolean aligned=Math.abs(yaw)<3&&Math.abs(pitch)<3;
        int c=aligned?0xffa6d39e:0xff000000|color(id);
        if(!aligned){g.fill(px-3,py-3,px+4,py-2,c);g.fill(px-3,py+2,px+4,py+3,c);g.fill(px-3,py-3,px-2,py+3,c);g.fill(px+3,py-3,px+4,py+3,c);}
        else{g.fill(cx-9,cy-1,cx-6,cy+1,c);g.fill(cx+6,cy-1,cx+9,cy+1,c);}
        if(state.enabled()&&!state.automatic()&&AstroControls.aimAssist&&Math.abs(yaw)<7&&Math.abs(pitch)<7)g.drawCenteredString(mc.font,"Target aligned",cx,cy+13,0xffa6d39e);
        if(AstroControls.showMinimap&&w>=220&&h>=170){
            int size=72,left=w-size-7,top=state.enabled()?78:65,midX=left+size/2,midY=top+size/2;
            g.fill(left,top,left+size,top+size,0x99000000);
            g.fill(left,top,left+size,top+1,0xff777777);
            double range=Math.max(1e6,Math.hypot(d.x,d.z)*1.3);
            for(String body:AstroFlight.BODIES){
                Vec3 p=NavigationSpace.center(body,sample.day(),sample.partial()).subtract(pos);
                if(Math.hypot(p.x,p.z)>range)continue;
                int xx=midX+(int)Math.round(p.x/range*31),yy=midY+(int)Math.round(p.z/range*31);
                if(body.equals(id))g.fill(xx-2,yy-2,xx+3,yy+3,0xffeeeeee);
                g.fill(xx-1,yy-1,xx+2,yy+2,0xff000000|color(body));
            }
            g.fill(midX-1,midY-1,midX+2,midY+2,0xff9edc91);
        }
    }
    private static void right(GuiGraphics g,String s,int x,int y,int color){
        var font=Minecraft.getInstance().font;g.drawString(font,s,x-font.width(s),y,color,true);
    }
}
