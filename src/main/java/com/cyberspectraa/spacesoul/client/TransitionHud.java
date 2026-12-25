package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Replace only the drawing of vanilla's receiving screen. Its normal tick/loading logic stays intact. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT)
public final class TransitionHud {
    private static boolean receiving;
    private static long revealStart;
    @SubscribeEvent public static void tick(net.minecraftforge.event.TickEvent.ClientTickEvent e){
        if(e.phase!=net.minecraftforge.event.TickEvent.Phase.END)return;
        boolean now=Minecraft.getInstance().screen instanceof ReceivingLevelScreen;
        if(receiving&&!now&&AstroNetwork.cue().ticks()>0)revealStart=System.nanoTime();
        receiving=now;
        if(now||AstroNetwork.cue().ticks()<=0)revealStart=0;
    }
    @SubscribeEvent public static void loading(ScreenEvent.Render.Pre e){
        if(!(e.getScreen() instanceof ReceivingLevelScreen))return;
        var cue=AstroNetwork.cue();
        if(cue.ticks()<=0||AstroNetwork.cueAge()>60)return;
        e.setCanceled(true);
        var mc=Minecraft.getInstance();
        draw(e.getGuiGraphics(),mc.getWindow().getGuiScaledWidth(),mc.getWindow().getGuiScaledHeight(),1,true);
    }
    @Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay{
        @SubscribeEvent public static void register(RegisterGuiOverlaysEvent e){
            e.registerAboveAll("transition",(gui,g,partial,w,h)->{
                var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null||mc.screen instanceof ReceivingLevelScreen)return;
                var cue=AstroNetwork.cue();if(cue.ticks()<=0)return;
                double age=cue.finished()&&revealStart!=0?(System.nanoTime()-revealStart)/1e9:AstroNetwork.cueAge(),duration=cue.ticks()/20.0;
                if(age>Math.max(8,duration+3)){AstroNetwork.clearCue();revealStart=0;return;}
                double t=Math.max(0,Math.min(1,age/duration)),a=cue.finished()?1-t:t;
                if(a>.01)draw(g,w,h,a*a*(3-2*a),false);
            });
        }
    }
    private static void draw(GuiGraphics g,int w,int h,double alpha,boolean loading){
        var mc=Minecraft.getInstance();
        double age=AstroNetwork.cueAge();
        int a=(int)(alpha*255);
        g.fill(0,0,w,h,(a<<24)|0x080d18);
        int cx=w/2,cy=h/2;
        for(int i=0;i<100;i++){
            double angle=i*2.39996323,phase=(i*.173+age*.32)%1;
            double r=phase*phase*Math.hypot(w,h)*.58;
            int x=cx+(int)(Math.cos(angle)*r),y=cy+(int)(Math.sin(angle)*r);
            int size=phase>.85?2:1;
            int opacity=(int)(a*phase*.85);
            g.fill(x,y,x+size,y+size,(opacity<<24)|0xc9d9eb);
        }
        // A restrained stepped atmosphere horizon, no progress percentages or artificial loading delay.
        for(int i=0;i<12;i++){
            int y=h*3/4+i*Math.max(1,h/48);
            int opacity=(int)(a*(12+i*3)/255.0);
            g.fill(0,y,w,Math.min(h,y+Math.max(1,h/48)),(opacity<<24)|0x70a3dc);
        }
        if(a>80)g.drawCenteredString(mc.font,AstroNetwork.cue().title(),cx,cy-6,(a<<24)|0xe0e8f1);
    }
}
