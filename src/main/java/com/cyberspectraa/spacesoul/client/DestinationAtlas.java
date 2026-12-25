package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.flight.*;
import com.cyberspectraa.spacesoul.space.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import java.util.*;
import static com.cyberspectraa.spacesoul.client.SolarNavigationHud.*;

/** A single native Minecraft screen for travel, landing and optional flight preferences. */
public final class DestinationAtlas extends Screen {
    private final List<String> order=List.of("sun","mercury","venus","earth","moon","mars","phobos","deimos","jupiter","io","europa","ganymede","callisto","saturn","titan","enceladus","uranus","neptune","triton","pluto");
    private int selected,page,rows,left,top,pw,ph,mx,my,mw,mh,infoY;
    private double yaw=.2,tilt=.72,zoom=1;
    private boolean dragging,settings;
    private final Map<String,int[]> marks=new HashMap<>();
    private Button primary,secondary,gear,map;
    public DestinationAtlas(){super(Component.literal("Solar System"));selected=Math.max(0,Math.min(AstroFlight.BODIES.size()-1,AstroNetwork.client().target()));}
    @Override protected void init(){
        pw=Math.min(440,width-12);ph=Math.min(260,height-12);left=(width-pw)/2;top=(height-ph)/2;
        int listWidth=Math.min(100,pw/3);
        mx=left+listWidth+12;my=top+22;mw=pw-listWidth-20;mh=Math.max(30,ph-94);infoY=my+mh+5;
        rows=Math.max(1,(ph-53)/19);
        page=Math.min(page,(order.size()-1)/rows);
        if(settings){
            addRenderableWidget(Button.builder(Component.literal("Back"),b->{settings=false;rebuild();}).bounds(left+8,top+ph-26,70,20).build());
            gear=addRenderableWidget(Button.builder(Component.literal(""),b->AstroNetwork.send(80+(AstroNetwork.client().gear()+1)%AstroFlight.SPEEDS.length)).bounds(left+12,top+34,pw-24,20).build());
            map=addRenderableWidget(Button.builder(Component.literal(""),b->AstroControls.showMinimap=!AstroControls.showMinimap).bounds(left+12,top+59,pw-24,20).build());
            return;
        }
        for(int i=0;i<rows&&page*rows+i<order.size();i++){
            String id=order.get(page*rows+i);
            addRenderableWidget(Button.builder(Component.literal(title(id)),b->{selected=AstroFlight.BODIES.indexOf(id);zoom=1;}).bounds(left+7,top+22+i*19,listWidth-2,18).build());
        }
        addRenderableWidget(Button.builder(Component.literal("<"),b->{if(page>0){page--;rebuild();}}).bounds(left+7,top+ph-27,22,20).build());
        addRenderableWidget(Button.builder(Component.literal(">"),b->{if((page+1)*rows<order.size()){page++;rebuild();}}).bounds(left+listWidth-17,top+ph-27,22,20).build());
        int bw=(mw-6)/2;
        primary=addRenderableWidget(Button.builder(Component.literal("Travel"),b->choosePrimary()).bounds(mx,top+ph-47,bw,20).build());
        secondary=addRenderableWidget(Button.builder(Component.literal("Set target"),b->{
            if(AstroNetwork.client().automatic())AstroNetwork.send(2);
            else AstroNetwork.send(20+selected);
            onClose();
        }).bounds(mx+bw+6,top+ph-47,bw,20).build());
        addRenderableWidget(Button.builder(Component.literal("Options..."),b->{settings=true;rebuild();}).bounds(mx,top+ph-23,bw,18).build());
        addRenderableWidget(Button.builder(Component.literal("Done"),b->onClose()).bounds(mx+bw+6,top+ph-23,bw,18).build());
    }
    private void rebuild(){clearWidgets();init();}
    private double selectedDistance(){
        if(minecraft==null||minecraft.player==null||minecraft.level==null)return Double.POSITIVE_INFINITY;
        return AstroFlight.surfaceDistance(AstroFlight.BODIES.get(selected),minecraft.player.position().add(AstroNetwork.client().offset()),minecraft.level.getDayTime(),0);
    }
    private boolean canLand(){return NaturalTravel.landable(AstroFlight.BODIES.get(selected))&&selectedDistance()<=350000&&!AstroNetwork.client().automatic();}
    private void choosePrimary(){AstroNetwork.send((canLand()?60:40)+selected);onClose();}
    private boolean over(double x,double y){return x>=mx&&x<mx+mw&&y>=my&&y<my+mh;}
    private int[] project(Vec3 v,double range,boolean local){
        double d=v.length();
        double scale=local?1/range:d<1?0:Math.log1p(d/1e8)/Math.log1p(range/1e8)/d;
        Vec3 p=v.scale(scale);double c=Math.cos(yaw),s=Math.sin(yaw);
        double x=p.x*c-p.z*s,z=p.x*s+p.z*c,y=p.y*Math.cos(tilt)+z*Math.sin(tilt);
        double radius=Math.min(mw,mh)*.44*zoom;
        return new int[]{mx+mw/2+(int)Math.round(x*radius),my+mh/2+(int)Math.round(y*radius)};
    }
    private String parent(String id){
        if(id.equals("moon"))return "earth";
        var b=ExtendedBodies.named(id);return b!=null&&b.parent!=null?b.parent.id():null;
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial){
        renderBackground(g);
        // Inventory-like bevel and a recessed map, with native Minecraft buttons.
        g.fill(left,top,left+pw,top+ph,0xffc6c6c6);
        g.fill(left,top,left+pw,top+2,0xffeeeeee);g.fill(left,top,left+2,top+ph,0xffeeeeee);
        g.fill(left,top+ph-2,left+pw,top+ph,0xff555555);g.fill(left+pw-2,top,left+pw,top+ph,0xff555555);
        g.drawString(font,settings?"Flight options":"Solar System",left+8,top+8,0xff404040,false);
        if(settings){
            gear.setMessage(Component.literal("Cosmic speed: "+speed(AstroFlight.SPEEDS[Math.max(0,Math.min(6,AstroNetwork.client().gear()))])));
            gear.active=AstroNetwork.client().eligible();
            map.setMessage(Component.literal("Minimap: "+(AstroControls.showMinimap?"On":"Off")));
            g.drawString(font,"["+AstroControls.flightKey()+"] Toggle cosmic flight / cancel guide",left+12,top+88,0xff404040,false);
            super.render(g,mouseX,mouseY,partial);return;
        }
        if(minecraft!=null&&minecraft.player!=null&&minecraft.level!=null){
            var sample=AstroNetwork.sample(minecraft.level.getDayTime(),partial);
            long day=sample.day();float pt=sample.partial();
            String id=AstroFlight.BODIES.get(selected),parent=parent(id);
            // Selecting a moon automatically zooms to its parent system, rather than piling markers together.
            boolean local=parent!=null;
            Vec3 origin=SolarSystem.bodyCenter(local?parent:"sun",day,pt),pos=minecraft.player.position().add(sample.offset());
            double range=7.7e11;
            if(local){range=1e6;for(String body:order)if(parent.equals(parent(body)))range=Math.max(range,SolarSystem.bodyCenter(body,day,pt).distanceTo(origin)*1.2);}
            g.fill(mx-1,my-1,mx+mw+1,my+mh+1,0xff555555);
            g.fill(mx,my,mx+mw,my+mh,0xff12141a);
            g.enableScissor(mx,my,mx+mw,my+mh);
            marks.clear();
            for(String body:order){
                if(local&&!body.equals(parent)&&!parent.equals(parent(body)))continue;
                if(!local&&parent(body)!=null)continue;
                Vec3 relative=SolarSystem.bodyCenter(body,day,pt).subtract(origin);
                if(relative.length()>1){
                    double radius=relative.length();
                    for(int k=0;k<64;k++){
                        double angle=k*Math.PI*2/64;
                        int[] q=project(new Vec3(radius*Math.cos(angle),0,radius*Math.sin(angle)),range,local);
                        g.fill(q[0],q[1],q[0]+1,q[1]+1,0xff3a3d46);
                    }
                }
                int[] q=project(relative,range,local);marks.put(body,q);
                int radius=body.equals("sun")?4:3;
                if(body.equals(id))g.fill(q[0]-radius-2,q[1]-radius-2,q[0]+radius+3,q[1]+radius+3,0xffeeeeee);
                g.fill(q[0]-radius,q[1]-radius,q[0]+radius+1,q[1]+radius+1,0xff000000|color(body));
                if(body.equals(id)||body.equals(parent)||body.equals("sun"))g.drawString(font,title(body),q[0]+radius+4,q[1]-4,0xffeeeeee,false);
            }
            if(!local||pos.distanceTo(origin)<=range*1.2){
                int[] you=project(pos.subtract(origin),range,local);g.fill(you[0]-1,you[1]-1,you[0]+2,you[1]+2,0xffa7df9a);
            }
            g.disableScissor();
            double remaining=selectedDistance();
            g.drawString(font,title(id)+"  "+distance(remaining),mx,infoY,0xff404040,false);
            g.drawString(font,(NaturalTravel.landable(id)?"Landable":"Flyby only")+"  /  "+(local?title(parent)+" system":"Solar System"),mx,infoY+10,0xff555555,false);
            primary.setMessage(Component.literal(canLand()?"Land":"Travel"));primary.active=AstroNetwork.client().eligible();
            secondary.setMessage(Component.literal(AstroNetwork.client().automatic()?"Cancel flight":"Set target"));
            g.drawString(font,(page+1)+"/"+((order.size()+rows-1)/rows),left+32,top+ph-20,0xff404040,false);
        }
        super.render(g,mouseX,mouseY,partial);
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        if(!settings&&button==0&&over(x,y)){
            dragging=true;double best=81;String hit=null;
            for(var entry:marks.entrySet()){
                int[] q=entry.getValue();double dx=q[0]-x,dy=q[1]-y,d=dx*dx+dy*dy;
                if(d<best){best=d;hit=entry.getKey();}
            }
            if(hit!=null){selected=AstroFlight.BODIES.indexOf(hit);zoom=1;}
            return true;
        }
        return super.mouseClicked(x,y,button);
    }
    @Override public boolean mouseReleased(double x,double y,int button){dragging=false;return super.mouseReleased(x,y,button);}
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){
        if(dragging&&button==0){yaw+=dx*.014;tilt=Math.max(-1.5,Math.min(1.5,tilt+dy*.012));return true;}
        return super.mouseDragged(x,y,button,dx,dy);
    }
    @Override public boolean mouseScrolled(double x,double y,double delta){
        if(!settings&&over(x,y)){zoom=Math.max(.65,Math.min(12,zoom*Math.pow(1.18,delta)));return true;}
        if(!settings&&x>=left&&x<mx&&y>=top+20&&y<top+ph-28){page=Math.max(0,Math.min((order.size()-1)/rows,page+(delta<0?1:-1)));rebuild();return true;}
        return super.mouseScrolled(x,y,delta);
    }
    @Override public boolean isPauseScreen(){return false;}
}
