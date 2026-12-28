package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.cyberspectraa.spacesoul.ship.KestrelEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;
import java.util.List;

/** Small ship console control GUI; the actual video/flight displays remain inside the cockpit. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT)
public final class NomadCommsScreen extends Screen {
    private static final KeyMapping OPEN=new KeyMapping("key.spacesoul.comms",GLFW.GLFW_KEY_C,"key.categories.spacesoul");
    @Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
    public static final class Keys {
        @SubscribeEvent public static void register(RegisterKeyMappingsEvent e){e.register(OPEN);}
    }
    @SubscribeEvent public static void tickClient(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        var mc=Minecraft.getInstance();
        while(OPEN.consumeClick())if(mc.player!=null&&mc.player.getVehicle() instanceof KestrelEntity ship&&ship.nomad()&&mc.screen==null)mc.setScreen(new NomadCommsScreen());
    }
    private int page,ticks,lastMode=-1;private boolean lastVisible;private List<String> lastNames=List.of();
    private NomadCommsScreen(){super(Component.literal("Nomad communications"));}
    private void send(String command){if(minecraft!=null&&minecraft.player!=null)minecraft.player.connection.sendCommand("nomadcomms "+command);}
    @Override protected void init(){send("list");build();}
    private void button(String label,int x,int y,int w,Runnable action){
        addRenderableWidget(Button.builder(Component.literal(label),b->action.run()).bounds(x,y,w,20).build());
    }
    private void build(){
        clearWidgets();var state=AstroNetwork.comms();var names=AstroNetwork.directory().pilots();
        lastMode=state.mode();lastVisible=state.discoverable();lastNames=names;
        int w=Math.min(248,width-20),x=(width-w)/2,y=Math.max(20,(height-212)/2);
        button(state.discoverable()?"Available - go offline":"Enable availability",x,y+36,w,()->send("toggle"));
        if(state.mode()==2){button("Accept call",x,y+63,w/2-2,()->send("accept"));button("Decline",x+w/2+2,y+63,w/2-2,()->send("end"));}
        else if(state.mode()!=0){button("End call",x,y+63,w,()->send("end"));}
        else{
            int count=Math.max(1,Math.min(4,(height-y-126)/23));page=Math.min(page,Math.max(0,(names.size()-1)/count));
            for(int i=0;i<count&&page*count+i<names.size();i++){
                String name=names.get(page*count+i);button("Call "+name,x,y+62+i*23,w,()->send("call "+name));
            }
            int row=y+62+count*23;
            button("<",x,row,28,()->{page=Math.max(0,page-1);build();});
            button("Refresh",x+32,row,w-64,()->send("list"));
            button(">",x+w-28,row,28,()->{if((page+1)*count<names.size())page++;build();});
        }
        button("Return to cockpit",x,height-26,w,this::onClose);
    }
    @Override public void tick(){
        if(minecraft==null||minecraft.player==null||!(minecraft.player.getVehicle() instanceof KestrelEntity k)||!k.nomad()){onClose();return;}
        if(++ticks%40==0)send("list");
        var state=AstroNetwork.comms();
        if(lastMode!=state.mode()||lastVisible!=state.discoverable()||!lastNames.equals(AstroNetwork.directory().pilots()))build();
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        renderBackground(g);int y=Math.max(20,(height-212)/2);
        var s=AstroNetwork.comms();g.drawCenteredString(font,"MILKY WAY / SHIP COMMS",width/2,y,0x9de8ed);
        String line=s.mode()==0?(s.audio()?"RADIO READY":"VOICE OFFLINE"):s.mode()==1?"CALLING "+s.name():s.mode()==2?"INCOMING "+s.name():"LINK: "+s.name()+(s.npc()?" / NPC TEST":s.audio()?" / RADIO":" / VIDEO ONLY");
        g.drawCenteredString(font,line,width/2,y+14,0xd3dfdf);
        if(s.mode()==3)g.drawCenteredString(font,s.npc()?"Simulated villager transmission":s.audio()?"Use Simple Voice Chat push-to-talk":"Voice Chat unavailable",width/2,y+88,0xaed3dc);
        super.render(g,mx,my,partial);
    }
}
