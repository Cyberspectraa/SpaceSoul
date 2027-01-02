package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.cyberspectraa.spacesoul.ship.KestrelEntity;
import com.cyberspectraa.spacesoul.ship.VesselIdentity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.UUID;

/** Accessed from existing COMMS; no additional keybind. */
final class VesselIdentityScreen extends Screen {
    private final UUID vessel;
    private EditBox name;
    private Button save;
    private boolean waiting;
    private String requested="";
    private int waitTicks;
    VesselIdentityScreen(KestrelEntity ship){super(Component.literal("Ship identity"));vessel=ship.getUUID();}
    private KestrelEntity ship(){
        return minecraft!=null&&minecraft.player!=null&&minecraft.player.getVehicle() instanceof KestrelEntity k&&vessel.equals(k.getUUID())?k:null;
    }
    @Override protected void init(){
        var k=ship();if(k==null){onClose();return;}
        int w=Math.min(224,width-20),x=(width-w)/2,y=Math.max(8,(height-188)/2);
        name=new EditBox(font,x,y+79,w,20,Component.literal("Ship name"));name.setMaxLength(VesselIdentity.NAME_LIMIT);
        name.setValue(k.customVesselName());name.setEditable(k.identityOwnedBy(minecraft.player));addRenderableWidget(name);
        save=addRenderableWidget(Button.builder(Component.literal("Save name"),b->submit()).bounds(x,y+120,w/2-2,20).build());
        addRenderableWidget(Button.builder(Component.literal("Back"),b->onClose()).bounds(x+w/2+2,y+120,w/2-2,20).build());
        addRenderableWidget(Button.builder(Component.literal("Ship paint"),b->minecraft.setScreen(new VesselPaintScreen(k))).bounds(x,y+144,w,20).build());
        updateSave();
    }
    private void updateSave(){
        var k=ship();save.active=k!=null&&k.identityOwnedBy(minecraft.player)&&!waiting&&VesselIdentity.cleanName(name.getValue())!=null;
    }
    private void submit(){
        var k=ship();String clean=VesselIdentity.cleanName(name.getValue());
        if(k==null||clean==null||!k.identityOwnedBy(minecraft.player))return;
        requested=clean;waiting=true;waitTicks=0;AstroNetwork.renameVessel(vessel,clean);updateSave();
    }
    @Override public void tick(){
        var k=ship();if(k==null){minecraft.setScreen(null);return;}
        if(waiting&&(requested.equals(k.customVesselName())||++waitTicks>60))waiting=false;
        name.setEditable(k.identityOwnedBy(minecraft.player));updateSave();
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){if(minecraft!=null)minecraft.setScreen(ship()!=null?new NomadCommsScreen():null);}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        renderBackground(g);var k=ship();if(k==null)return;
        int y=Math.max(8,(height-188)/2),w=Math.min(224,width-20);
        g.drawCenteredString(font,"SHIP REGISTRY",width/2,y,0xd2d9c5);
        g.drawCenteredString(font,k.registration().isEmpty()?"Registering...":k.registration(),width/2,y+15,0xffeeeeee);
        g.drawCenteredString(font,font.plainSubstrByWidth("Name: "+k.vesselName(),w),width/2,y+29,0xffcccccc);
        g.drawCenteredString(font,"Class: "+k.shipName(),width/2,y+42,0xffcccccc);
        g.drawCenteredString(font,"Owner: "+k.vesselOwnerName(),width/2,y+55,0xffcccccc);
        g.drawCenteredString(font,waiting?"Saving...":!k.identityOwnedBy(minecraft.player)?"Owner only":VesselIdentity.cleanName(name.getValue())==null?"Invalid name":"Blank restores class name",width/2,y+105,0xffbcbcbc);
        super.render(g,mx,my,partial);
    }
}
