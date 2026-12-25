package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.flight.*;
import com.cyberspectraa.spacesoul.space.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import java.util.Locale;

public final class DestinationAtlas extends Screen {
    private static final int[] COLORS={0x79baff,0xd5d9df,0xffcf65,0xb8a99d,0xf3d7a0,0xd77c55,0xd9b69d,0xe0cca1,0x91dce0,0x7f9de9};
    private int selected,mx,my,mw,mh,infoY;
    private double yaw=.2,tilt=.62,zoom=1;
    private final int[][] marks=new int[10][2];
    private Button select,travel;
    public DestinationAtlas(){super(Component.literal("Solar System Atlas"));selected=Math.max(0,Math.min(9,AstroNetwork.client().target()));}
    @Override protected void init(){
        int left=Math.min(104,width/3);
        mx=left+12;my=30;mw=Math.max(40,width-mx-10);mh=Math.max(38,height-my-58);
        infoY=my+mh+4;
        int row=Math.max(10,Math.min(18,(height-35)/10));
        for(int i=0;i<AstroFlight.BODIES.size();i++){
            final int n=i;
            String id=AstroFlight.BODIES.get(i);
            addRenderableWidget(Button.builder(Component.literal(title(id)),button->selected=n).bounds(7,27+i*row,left-9,row-1).build());
        }
        int bw=Math.max(40,(mw-6)/2);
        select=addRenderableWidget(Button.builder(Component.literal("Set target"),button->choose(false)).bounds(mx, height-23,bw,19).build());
        travel=addRenderableWidget(Button.builder(Component.literal("Travel"),button->choose(true)).bounds(mx+bw+6,height-23,bw,19).build());
    }
    private void choose(boolean guide){AstroNetwork.send((guide?40:20)+selected);onClose();}
    private static String title(String id){return id.substring(0,1).toUpperCase(Locale.ROOT)+id.substring(1);}
    private boolean over(double x,double y){return x>=mx&&x<mx+mw&&y>=my&&y<my+mh;}
    private int[] project(Vec3 v){
        double d=v.length();
        double scale=d<1?0:Math.log1p(d/1e8)/Math.log1p(5.3e11/1e8)/d;
        Vec3 p=v.scale(scale);
        double c=Math.cos(yaw),s=Math.sin(yaw);
        double x=p.x*c-p.z*s,z=p.x*s+p.z*c;
        double y=p.y*Math.cos(tilt)+z*Math.sin(tilt);
        double radius=Math.min(mw,mh)*.45*zoom;
        return new int[]{mx+mw/2+(int)Math.round(x*radius),my+mh/2+(int)Math.round(y*radius)};
    }
    private void pixel(GuiGraphics g,int[] q,int color){g.fill(q[0],q[1],q[0]+1,q[1]+1,color);}
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial){
        renderBackground(g);
        g.drawCenteredString(font,title,width/2,8,0xffb8ddff);
        g.drawString(font,"Drag to rotate | Scroll to zoom",mx,19,0xffaebfd1,false);
        if(minecraft!=null&&minecraft.player!=null&&minecraft.level!=null){
            var sample=AstroNetwork.sample(minecraft.level.getDayTime(),partial);
            long day=sample.day();float pt=sample.partial();
            Vec3 sun=SolarSystem.sunCenter(day,pt),pos=minecraft.player.position().add(sample.offset());
            g.fill(mx,my,mx+mw,my+mh,0xff080e19);
            g.enableScissor(mx,my,mx+mw,my+mh);
            for(PlanetCatalog planet:PlanetCatalog.values()){
                double radius=planet.center(day,pt).subtract(sun).length();
                for(int k=0;k<144;k++){
                    double angle=k*Math.PI*2/144;
                    pixel(g,project(new Vec3(radius*Math.cos(angle),0,radius*Math.sin(angle))),0xff28374a);
                }
            }
            for(int i=0;i<AstroFlight.BODIES.size();i++){
                String id=AstroFlight.BODIES.get(i);
                int[] q=project(SolarSystem.bodyCenter(id,day,pt).subtract(sun));marks[i]=q;
                int r=i==2?4:2;
                if(i==selected)g.fill(q[0]-r-2,q[1]-r-2,q[0]+r+3,q[1]+r+3,0xfff2f4fc);
                g.fill(q[0]-r,q[1]-r,q[0]+r+1,q[1]+r+1,0xff000000|COLORS[i]);
                if(i==selected||i==2)g.drawString(font,title(id),q[0]+r+4,q[1]-4,0xffe1e9f3,false);
            }
            int[] you=project(pos.subtract(sun));g.fill(you[0]-2,you[1]-2,you[0]+3,you[1]+3,0xff60f9ab);
            g.disableScissor();
            String id=AstroFlight.BODIES.get(selected);
            double km=AstroFlight.surfaceDistance(id,pos,day,pt)/1000;
            String d=km>=1e6?String.format(Locale.ROOT,"%.2fM km",km/1e6):String.format(Locale.ROOT,"%,.0f km",km);
            boolean land=NaturalTravel.landable(id);
            g.drawString(font,title(id)+" | "+d,mx,infoY,0xffe3ebf4,false);
            g.drawString(font,(land?"Landable":"Flyby only")+" | Log scale",mx,infoY+10,0xffa0b8d0,false);
            travel.active=AstroNetwork.client().eligible();
        }
        super.render(g,mouseX,mouseY,partial);
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        if(button==0&&over(x,y)){
            double best=100;int hit=-1;
            for(int i=0;i<marks.length;i++){double dx=marks[i][0]-x,dy=marks[i][1]-y,d=dx*dx+dy*dy;if(d<best){best=d;hit=i;}}
            if(hit>=0)selected=hit;return true;
        }
        return super.mouseClicked(x,y,button);
    }
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){
        if(button==0&&over(x,y)){yaw+=dx*.014;tilt=Math.max(-1.5,Math.min(1.5,tilt+dy*.012));return true;}
        return super.mouseDragged(x,y,button,dx,dy);
    }
    @Override public boolean mouseScrolled(double x,double y,double delta){
        if(over(x,y)){zoom=Math.max(.65,Math.min(12,zoom*Math.pow(1.18,delta)));return true;}
        return super.mouseScrolled(x,y,delta);
    }
    @Override public boolean isPauseScreen(){return false;}
}
