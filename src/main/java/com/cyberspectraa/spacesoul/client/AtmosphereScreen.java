package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.item.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class AtmosphereScreen extends AbstractContainerScreen<AtmosphereMenu>{
    public AtmosphereScreen(AtmosphereMenu menu,Inventory inv,Component title){super(menu,inv,title);imageWidth=176;imageHeight=173;inventoryLabelY=80;}
    @Override protected void init(){
        super.init();
        for(int row=0;row<2;row++)for(int col=0;col<8;col++){
            int id=row*8+col;
            addRenderableWidget(Button.builder(Component.empty(),button->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);})
                .bounds(leftPos+8+col*20,topPos+43+row*19,18,17)
                .tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal((row==0?"Primary: ":"Accent: ")+SuitColours.NAMES[col]))).build());
        }
    }
    private void slot(GuiGraphics g,int x,int y){g.fill(x-1,y-1,x+17,y+17,0xff555555);g.fill(x,y,x+17,y+17,0xffeeeeee);g.fill(x,y,x+16,y+16,0xff8b8b8b);}
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
        int x=leftPos,y=topPos;
        g.fill(x,y,x+176,y+173,0xff333333);g.fill(x+2,y+2,x+174,y+171,0xffc6c6c6);
        g.fill(x+2,y+2,x+174,y+3,0xffeeeeee);slot(g,x+80,y+23);
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)slot(g,x+8+18*col,y+91+18*row);
        for(int col=0;col<9;col++)slot(g,x+8+18*col,y+149);
        g.drawString(font,menu.getSlot(0).hasItem()?"Field active":"Empty",x+103,y+27,0x404040,false);
        g.drawString(font,"Life support",x+8,y+27,0x404040,false);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        renderBackground(g);super.render(g,mx,my,partial);
        var item=menu.getSlot(0).getItem();
        for(int row=0;row<2;row++)for(int col=0;col<8;col++){
            int x=leftPos+10+col*20,y=topPos+45+row*19;
            g.fill(x,y,x+14,y+13,0xff000000|SuitColours.RGB[col]);
            if(!item.isEmpty()&&col==(row==0?SuitColours.primary(item):SuitColours.accent(item)))g.renderOutline(x-1,y-1,16,15,0xffffffff);
        }
        renderTooltip(g,mx,my);
    }
}
