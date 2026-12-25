package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.cyberspectraa.spacesoul.flight.AstroFlight;
import com.cyberspectraa.spacesoul.space.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import static com.cyberspectraa.spacesoul.client.SpaceVisualMath.*;

/** Scripted travel scene retained across the real receiving-level screen. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT)
public final class TransitionHud {
    private static boolean receiving;
    private static long revealStart;
    private static ResourceLocation skin=new ResourceLocation("minecraft","textures/entity/player/wide/steve.png");
    public static boolean locked(){
        var cue=AstroNetwork.cue();
        if(!AstroNetwork.cinematic())return false;
        return !cue.finished()||receiving||revealAge()<1.5;
    }
    private static double revealAge(){return revealStart==0?AstroNetwork.cueAge():(System.nanoTime()-revealStart)/1e9;}
    @SubscribeEvent public static void tick(net.minecraftforge.event.TickEvent.ClientTickEvent e){
        if(e.phase!=net.minecraftforge.event.TickEvent.Phase.END)return;
        var mc=Minecraft.getInstance();
        if(mc.player!=null)skin=mc.player.getSkinTextureLocation();
        boolean now=mc.screen instanceof ReceivingLevelScreen;
        if(receiving&&!now&&AstroNetwork.cue().ticks()>0)revealStart=System.nanoTime();
        receiving=now;
        if(now||AstroNetwork.cue().ticks()<=0)revealStart=0;
        if(mc.level==null&&mc.player==null&&!now){AstroNetwork.clearCue();revealStart=0;}
        if(AstroNetwork.cue().finished()&&!now&&revealAge()>1.5){AstroNetwork.clearCue();revealStart=0;}
        if(AstroNetwork.cueAge()>60){AstroNetwork.clearCue();revealStart=0;}
    }
    @SubscribeEvent public static void loading(ScreenEvent.Render.Pre e){
        if(!(e.getScreen() instanceof ReceivingLevelScreen)||!AstroNetwork.cinematic())return;
        e.setCanceled(true);
        var mc=Minecraft.getInstance();
        scene(e.getGuiGraphics(),mc.getWindow().getGuiScaledWidth(),mc.getWindow().getGuiScaledHeight());
    }
    @Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay{
        @SubscribeEvent public static void register(RegisterGuiOverlaysEvent e){
            e.registerAboveAll("transition",(gui,g,partial,w,h)->{
                var mc=Minecraft.getInstance();
                if(mc.player==null||mc.level==null||mc.screen instanceof ReceivingLevelScreen||!AstroNetwork.cinematic())return;
                var cue=AstroNetwork.cue();double age=revealAge();
                if(!cue.finished()||age<.46){
                    scene(g,w,h);
                    if(cue.finished())g.fill(0,0,w,h,(channel(255*smooth(.18,.46,age))<<24)|0x10121b);
                }else if(age<1.5){
                    g.fill(0,0,w,h,(channel(255*(1-smooth(.46,1.5,age)))<<24)|0x10121b);
                }
            });
        }
    }
    private static void scene(GuiGraphics g,int w,int h){
        var cue=AstroNetwork.cue();double time=Math.max(0,AstroNetwork.sequenceAge());
        boolean departing=cue.departing();
        String id=AstroFlight.BODIES.contains(cue.body())?cue.body():"earth";
        boolean giant=PlanetSurfaces.atmosphereOnly(id);
        int color=giant?InteriorProfile.palette(id).upper():id.equals("earth")?0x76a4d5:SolarNavigationHud.color(id);
        double travel=smooth(0,2.6,time);
        double air=departing?1-travel:travel;
        int background=mix(0x080c17,shade(color,.48),air*.90);
        g.fill(0,0,w,h,0xff000000|background);
        double cx=w*.5,cy=h*.44;
        for(int i=0;i<140;i++){
            double angle=i*2.39996323,phase=(i*.173+time*.32)%1;
            double radius=phase*phase*Math.hypot(w,h)*.62;
            int x=(int)(cx+Math.cos(angle)*radius),y=(int)(cy+Math.sin(angle)*radius);
            int a=channel((1-air)*phase*190);
            g.fill(x,y,x+(phase>.84?2:1),y+1,(a<<24)|0xd5dfef);
        }
        var mc=Minecraft.getInstance();long day=mc.level==null?0:mc.level.getDayTime();
        // Camera travels from a close horizon to a distant cube (or the inverse on entry).
        double radius=Math.min(w,h)*(departing?1.12-.93*travel:.16+1.02*travel);
        int bodyY=(int)(h*(departing?.80+.04*travel:.27+.28*travel));
        AtlasModels.draw(g,id,(int)cx,bodyY,radius,day,0,.37+time*.04,.44);
        // Atmospheric pass: long, muted layers move across the flight path and out of frame.
        if(air>.10){
            for(int i=0;i<20;i++){
                double q=(i*.137+time*(departing?.24:.38))%1;
                int y=(int)((departing?1-q:q)*h);
                int hh=Math.max(2,(int)(h*(.018+q*.04)));
                int alpha=channel(air*Math.sin(q*Math.PI)*38);
                int tint=mix(color,giant?InteriorProfile.palette(id).highlight():0xe4ecf5,.32);
                g.fill(0,y,w,y+hh,(alpha<<24)|tint);
            }
        }
        double avatarScale=Math.max(1.3,Math.min(w,h)/64.0);
        double py=h*(departing?.51-.10*travel:.59+.04*travel)+Math.sin(time*3)*h*.008;
        TransitAvatar.draw(g,skin,cx+Math.sin(time*.8)*w*.018,py,avatarScale,time,departing);
        // Small native text, not a loading progress screen.
        g.drawCenteredString(mc.font,cue.title(),w/2,h-22,0xfff1efec);
    }
}
