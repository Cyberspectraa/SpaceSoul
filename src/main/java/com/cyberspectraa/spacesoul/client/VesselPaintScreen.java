package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.cyberspectraa.spacesoul.ship.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.UUID;
/** Paint controls live under the existing ship registry, not a new keybind. */
final class VesselPaintScreen extends Screen {
    private final UUID vessel;
    private int primary,accent,requested=-1,wait;
    private Button main,trim,apply,reset;
    VesselPaintScreen(KestrelEntity k){super(Component.literal("Ship paint"));vessel=k.getUUID();primary=VesselPaint.primary(k.paintScheme());accent=VesselPaint.accent(k.paintScheme());}
    private KestrelEntity ship(){return minecraft!=null&&minecraft.player!=null&&minecraft.player.getVehicle() instanceof KestrelEntity k&&vessel.equals(k.getUUID())?k:null;}
    private boolean editable(KestrelEntity k){return k!=null&&k.identityOwnedBy(minecraft.player)&&!k.deploying()&&!k.testPilot()&&Math.abs(k.actualSpeed())<.5&&NomadCockpit.holding(k)&&(k.space()||k.parked()||k.onGround());}
    @Override protected void init(){
        var k=ship();if(k==null){onClose();return;}
        int w=Math.min(226,width-16),x=(width-w)/2,y=Math.max(4,(height-154)/2);
        main=addRenderableWidget(Button.builder(Component.empty(),b->{primary=(primary+1)%VesselPaint.COUNT;refresh();}).bounds(x+28,y+38,w-28,20).build());
        trim=addRenderableWidget(Button.builder(Component.empty(),b->{accent=(accent+1)%VesselPaint.COUNT;refresh();}).bounds(x+28,y+63,w-28,20).build());
        reset=addRenderableWidget(Button.builder(Component.literal("Factory"),b->{primary=accent=0;refresh();}).bounds(x,y+89,w/2-2,20).build());
        apply=addRenderableWidget(Button.builder(Component.literal("Apply paint"),b->{
            if(!editable(ship())||requested>=0)return;
            requested=VesselPaint.pack(primary,accent);wait=0;AstroNetwork.paintVessel(vessel,requested);refresh();
        }).bounds(x+w/2+2,y+89,w/2-2,20).build());
        addRenderableWidget(Button.builder(Component.literal("Back"),b->onClose()).bounds(x,y+130,w,20).build());
        refresh();
    }
    private void refresh(){
        var k=ship();boolean edit=editable(k)&&requested<0;
        main.setMessage(Component.literal("Hull: "+VesselPaint.name(false,primary)+" >"));
        trim.setMessage(Component.literal("Accent: "+VesselPaint.name(true,accent)+" >"));
        main.active=trim.active=reset.active=edit;
        apply.active=edit&&k.paintScheme()!=VesselPaint.pack(primary,accent);
    }
    @Override public void tick(){
        var k=ship();if(k==null){minecraft.setScreen(null);return;}
        if(requested>=0&&(k.paintScheme()==requested||++wait>60))requested=-1;
        refresh();
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        renderBackground(g);var k=ship();if(k==null)return;
        int w=Math.min(226,width-16),x=(width-w)/2,y=Math.max(4,(height-154)/2);
        g.fill(x-4,y-4,x+w+4,y+154,0xff182218);
        g.drawCenteredString(font,"VESSEL PAINT / "+k.shipName(),width/2,y+5,0xffb8ce9e);
        g.drawCenteredString(font,k.registration(),width/2,y+20,0xffb8ce9e);
        for(int i=0;i<2;i++){
            int value=i==0?primary:accent,c=value==0?(i==0?0xc2c0b3:k.swift()?0xc2c0b3:0xa77b43):VesselPaint.rgb(i==1,value);
            int top=y+38+i*25;g.fill(x,top,x+23,top+20,0xff6d7a65);g.fill(x+1,top+1,x+22,top+19,0xff000000|c);
        }
        String status=requested>=0?"Saving...":!editable(k)?"Owner / parked or HOLD only":k.paintScheme()==VesselPaint.pack(primary,accent)?"Saved on vessel":"Apply to save colours";
        g.drawCenteredString(font,font.plainSubstrByWidth(status,w),width/2,y+115,0xffb8ce9e);
        super.render(g,mx,my,partial);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){if(minecraft!=null)minecraft.setScreen(ship()==null?null:new VesselIdentityScreen(ship()));}
}
