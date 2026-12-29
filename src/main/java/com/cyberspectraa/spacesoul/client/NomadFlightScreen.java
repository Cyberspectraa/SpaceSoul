package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.cyberspectraa.spacesoul.flight.TravelIntent;
import com.cyberspectraa.spacesoul.ship.KestrelEntity;
import com.cyberspectraa.spacesoul.ship.KestrelPhysics;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Actual flight console controls, using the same speed and travel packets as the keys. */
final class NomadFlightScreen extends Screen {
    private int selected=3;
    NomadFlightScreen(){super(Component.literal("Ship flight console"));}
    private KestrelEntity ship(){
        return minecraft!=null&&minecraft.player!=null&&minecraft.player.getVehicle() instanceof KestrelEntity k&&k.modern()?k:null;
    }
    @Override protected void init(){
        var ship=ship();if(ship==null)return;
        selected=KestrelControls.selectedSpeed(ship);
        int w=Math.min(240,width-20),x=(width-w)/2,y=Math.max(12,(height-(ship.swift()?205:180))/2);
        int size=(w-16)/5;
        for(int i=1;i<=5;i++){
            int level=i;
            addRenderableWidget(Button.builder(Component.literal(Integer.toString(i)),button->{
                var current=ship();if(current!=null){KestrelControls.selectSpeed(current,level);selected=level;}
            }).bounds(x+(i-1)*(size+4),y+48,size,20).build());
        }
        if(ship.space())addRenderableWidget(Button.builder(Component.literal(KestrelControls.helmLabel()),button->{
            var current=ship();if(current!=null){KestrelControls.toggleMouse(current);button.setMessage(Component.literal(KestrelControls.helmLabel()));}
        }).bounds(x,y+73,w,20).build());
        if(ship.space())addRenderableWidget(Button.builder(Component.literal("Enable manual cruise"),button->{
            if(!AstroNetwork.client().enabled()&&!AstroNetwork.client().automatic())AstroNetwork.send(TravelIntent.control(TravelIntent.Kind.TOGGLE));
            onClose();
        }).bounds(x,y+98,w,20).build());
        if(ship.swift())addRenderableWidget(Button.builder(Component.literal("Cargo (9 slots)"),button->{if(minecraft!=null&&minecraft.player!=null)minecraft.player.connection.sendCommand("nomadcomms cargo");}).bounds(x,y+122,w,20).build());
        addRenderableWidget(Button.builder(Component.literal("Return to cockpit"),button->onClose()).bounds(x,y+(ship.swift()?146:126),w,20).build());
    }
    @Override public void tick(){var k=ship();if(k==null||!NomadCockpit.holding(k))onClose();}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        renderBackground(g);var k=ship();int y=Math.max(12,(height-(k!=null&&k.swift()?205:180))/2);
        g.drawCenteredString(font,(k==null?"SHIP":k.shipName().toUpperCase(java.util.Locale.ROOT))+" / FLIGHT CONTROL",width/2,y,0x9ce7ec);
        if(k!=null){
            g.drawCenteredString(font,"Speed level "+selected+"/5",width/2,y+15,0xd3e7ea);
            double limit=k.space()?k.cruiseLimit(selected):k.localLimit(selected)*20;
            g.drawCenteredString(font,"Limit: "+SolarNavigationHud.speed(limit),width/2,y+28,0xa5c5cf);
        }
        if(k!=null&&k.space())g.drawCenteredString(font,"Toggle: "+KestrelControls.mouseKey()+" | W/S thrust",width/2,y+(k.swift()?175:151),0x8faeb5);
        super.render(g,mx,my,partial);
    }
}
