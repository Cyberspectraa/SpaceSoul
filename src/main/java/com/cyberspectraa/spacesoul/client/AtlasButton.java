package com.cyberspectraa.spacesoul.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Native button interaction and narration, with a restrained instrument-panel skin. */
final class AtlasButton extends Button {
    private final boolean accent;
    private boolean selected;
    void selected(boolean selected){this.selected=selected;}
    private final int iconColor;
    AtlasButton(int x,int y,int w,int h,Component text,OnPress press,boolean accent,int iconColor){
        super(x,y,w,h,text,press,DEFAULT_NARRATION);this.accent=accent;this.iconColor=iconColor;
    }
    @Override protected void renderWidget(GuiGraphics g,int mouseX,int mouseY,float partial){
        int x=getX(),y=getY(),w=getWidth(),h=getHeight();
        boolean hover=isHoveredOrFocused()&&active;
        boolean highlighted=accent||selected;
        int top=active?(highlighted?0xff30442a:hover?0xff263524:0xff192419):0xff151a14;
        g.fill(x,y,x+w,y+h,active?0xff4d6441:0xff303a2a);
        g.fill(x+1,y+1,x+w-1,y+h-1,top);
        if(iconColor!=0){g.fill(x+4,y+4,x+7,y+h-4,iconColor);}
        var font=Minecraft.getInstance().font;
        String label=font.plainSubstrByWidth(getMessage().getString(),Math.max(0,w-(iconColor==0?8:15)));
        int color=active?0xffc1db9f:0xff56644f;
        if(iconColor==0)g.drawCenteredString(font,label,x+w/2,y+(h-8)/2,color);
        else g.drawString(font,label,x+11,y+(h-8)/2,color,false);
    }
}
