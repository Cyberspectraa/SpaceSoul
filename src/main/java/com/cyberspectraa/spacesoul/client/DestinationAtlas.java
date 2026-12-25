package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.flight.*;
import com.cyberspectraa.spacesoul.space.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.Locale;

/** Select any known body without operator commands or repeated key cycling. */
public final class DestinationAtlas extends Screen {
    public DestinationAtlas(){super(Component.literal("Solar System Atlas"));}
    @Override protected void init(){
        if(minecraft==null||minecraft.player==null||minecraft.level==null)return;
        var pos=minecraft.player.position().add(AstroNetwork.client().offset());
        long day=minecraft.level.getDayTime();
        int w=Math.min(160,(width-36)/2),left=width/2-w-4,top=height/2-57;
        for(int i=0;i<AstroFlight.BODIES.size();i++){
            String id=AstroFlight.BODIES.get(i);
            int action=20+i;
            double km=AstroFlight.surfaceDistance(id,pos,day,0)/1000;
            String name=id.substring(0,1).toUpperCase(Locale.ROOT)+id.substring(1);
            boolean land=id.equals("earth")||PlanetSurfaces.named(id)!=null;
            String d=km>=1e6?String.format(Locale.ROOT,"%.1fM km",km/1e6):String.format(Locale.ROOT,"%.0f km",km);
            int x=left+(i%2)*(w+8),y=top+(i/2)*23;
            addRenderableWidget(Button.builder(Component.literal(name+" | "+d+(land?" *":"")),button->{
                AstroNetwork.send(action);onClose();
            }).bounds(x,y,w,20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Close"),button->onClose()).bounds(width/2-45,top+120,90,20).build());
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        renderBackground(g);
        g.drawCenteredString(font,title,width/2,height/2-86,0xffb8ddff);
        g.drawCenteredString(font,"* Landable worlds   |   Select, then G to fly",width/2,height/2-72,0xffb7c4d5);
        super.render(g,mx,my,partial);
    }
    @Override public boolean isPauseScreen(){return false;}
}
