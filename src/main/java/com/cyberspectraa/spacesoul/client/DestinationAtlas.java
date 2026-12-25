package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.flight.*;
import com.cyberspectraa.spacesoul.space.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import java.util.*;
import static com.cyberspectraa.spacesoul.client.SolarNavigationHud.*;

/** A single native Minecraft screen for travel, landing and optional flight preferences. */
public final class DestinationAtlas extends Screen {
    private final List<String> order=List.of("sun","mercury","venus","earth","moon","mars","phobos","deimos","jupiter","io","europa","ganymede","callisto","saturn","titan","enceladus","uranus","neptune","triton","pluto","minor_carbon","minor_metal","minor_ice","minor_comet","minor_belt");
    private int selected,page,rows,left,top,pw,ph,mx,my,mw,mh,infoY;
    private double yaw=.2,tilt=1.45,zoom=1;
    private boolean dragging,settings,listOpen=true,layoutInitialized;
    private final Map<String,int[]> marks=new HashMap<>();
    private final Map<String,Double> hitRadii=new HashMap<>();
    private final Map<String,List<Vec3>> paths=new HashMap<>();
    private final List<int[]> beltMarks=new ArrayList<>();
    private long pathDay=Long.MIN_VALUE;
    private Button primary,secondary,gear,map,arrival;
    public DestinationAtlas(){super(Component.literal("Solar System"));selected=Math.max(0,Math.min(AstroFlight.BODIES.size()-1,AstroNetwork.client().target()));}
    @Override protected void init(){
        pw=width-12;ph=height-12;left=(width-pw)/2;top=(height-ph)/2;
        if(!layoutInitialized){listOpen=width>=420&&height>=240;layoutInitialized=true;}
        int listWidth=listOpen?Math.min(144,Math.max(86,pw/4)):0;
        mx=left+(listOpen?listWidth+16:10);my=top+30;mw=pw-(mx-left)-10;mh=Math.max(24,ph-103);infoY=my+mh+5;
        rows=Math.max(1,(ph-64)/23);
        page=Math.min(page,(order.size()-1)/rows);
        if(settings){
            addRenderableWidget(Button.builder(Component.literal("Back"),b->{settings=false;rebuild();}).bounds(left+8,top+ph-26,70,20).build());
            gear=addRenderableWidget(Button.builder(Component.literal(""),b->AstroNetwork.send(TravelIntent.gear((AstroNetwork.client().gear()+1)%AstroFlight.SPEEDS.length))).bounds(left+12,top+34,pw-24,20).build());
            map=addRenderableWidget(Button.builder(Component.literal(""),b->AstroControls.showMinimap=!AstroControls.showMinimap).bounds(left+12,top+59,pw-24,20).build());
            addRenderableWidget(new BodySizeSlider(left+12,top+84,pw-24,20));
            arrival=addRenderableWidget(Button.builder(Component.literal(""),button->AstroControls.autoEntry=!AstroControls.autoEntry).bounds(left+12,top+109,pw-24,20).build());
            return;
        }
        if(listOpen){
        for(int i=0;i<rows&&page*rows+i<order.size();i++){
            String id=order.get(page*rows+i);
            addRenderableWidget(Button.builder(Component.literal(font.plainSubstrByWidth(title(id),Math.max(20,listWidth-24))),b->{String previous=parent(AstroFlight.BODIES.get(selected));selected=AstroFlight.BODIES.indexOf(id);if(!Objects.equals(previous,parent(id)))zoom=1;}).bounds(left+7,top+30+i*23,listWidth-16,20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("<"),b->{if(page>0){page--;rebuild();}}).bounds(left+7,top+ph-27,22,20).build());
        addRenderableWidget(Button.builder(Component.literal(">"),b->{if((page+1)*rows<order.size()){page++;rebuild();}}).bounds(left+listWidth-17,top+ph-27,22,20).build());
        }
        int bw=(mw-6)/2;
        primary=addRenderableWidget(Button.builder(Component.literal("Travel"),b->choosePrimary()).bounds(mx,top+ph-27,bw,20).build());
        secondary=addRenderableWidget(Button.builder(Component.literal("Set target"),b->{
            if(AstroNetwork.client().automatic())AstroNetwork.send(TravelIntent.control(TravelIntent.Kind.TOGGLE));
            else AstroNetwork.send(TravelIntent.target(TravelIntent.Kind.TARGET,AstroFlight.BODIES.get(selected)));
            onClose();
        }).bounds(mx+bw+6,top+ph-27,bw,20).build());
        addRenderableWidget(Button.builder(Component.literal(listOpen?"Hide list":"Destinations"),b->{listOpen=!listOpen;rebuild();}).bounds(left+pw-190,top+5,82,19).build());
        addRenderableWidget(Button.builder(Component.literal("Options..."),b->{settings=true;rebuild();}).bounds(left+pw-104,top+5,60,19).build());
        addRenderableWidget(Button.builder(Component.literal("Done"),b->onClose()).bounds(left+pw-40,top+5,34,19).build());
    }
    private static final class BodySizeSlider extends AbstractSliderButton{
        BodySizeSlider(int x,int y,int w,int h){super(x,y,w,h,Component.empty(),(AstroControls.atlasBodyScale-.35)/1.65);updateMessage();}
        @Override protected void updateMessage(){setMessage(Component.literal("Planet model size: "+Math.round((.35+value*1.65)*100)+"%"));}
        @Override protected void applyValue(){AstroControls.atlasBodyScale=.35+value*1.65;}
    }
    private void rebuild(){clearWidgets();init();}
    private double selectedDistance(){
        if(minecraft==null||minecraft.player==null||minecraft.level==null)return Double.POSITIVE_INFINITY;
        return AstroFlight.surfaceDistance(AstroFlight.BODIES.get(selected),minecraft.player.position().add(AstroNetwork.client().offset()),minecraft.level.getDayTime(),0);
    }
    private boolean canLand(){return NaturalTravel.landable(AstroFlight.BODIES.get(selected))&&selectedDistance()<=NaturalTravel.entryRange(AstroFlight.BODIES.get(selected))&&!AstroNetwork.client().automatic();}
    private void choosePrimary(){String id=AstroFlight.BODIES.get(selected);AstroNetwork.send(TravelIntent.target(canLand()?TravelIntent.Kind.ENTER:AstroControls.autoEntry&&NaturalTravel.landable(id)?TravelIntent.Kind.GUIDE_ENTER:TravelIntent.Kind.GUIDE,id));onClose();}
    private boolean over(double x,double y){return x>=mx&&x<mx+mw&&y>=my&&y<my+mh;}
    private int[] project(Vec3 v,double range,boolean local){
        double d=v.length();
        double scale=local?1/range:d<1?0:AtlasProjection.radial(d,range)/d;
        Vec3 p=v.scale(scale);double c=Math.cos(yaw),s=Math.sin(yaw);
        double x=p.x*c-p.z*s,z=p.x*s+p.z*c,y=p.y*Math.cos(tilt)+z*Math.sin(tilt);
        double radius=Math.min(mw,mh)*.47*zoom;
        return new int[]{mx+mw/2+(int)Math.round(x*radius),my+mh/2+(int)Math.round(y*radius)};
    }
    private List<Vec3> orbit(String id,long day){
        long bucket=Math.floorDiv(day,24000);
        if(bucket!=pathDay){paths.clear();pathDay=bucket;}
        return paths.computeIfAbsent(id,key->{
            var extra=ExtendedBodies.named(key);
            var minor=MinorBodies.named(key);
            double period=minor!=null?minor.period:extra!=null?extra.period:key.equals("moon")?SolarSystem.LUNAR_ORBIT_DAYS:
                switch(key){case "mercury"->87.969;case "venus"->224.701;case "earth"->365.256;case "mars"->686.98;case "jupiter"->4332.59;case "saturn"->10759.22;case "uranus"->30688.5;default->60182;};
            String host=parent(key);if(host==null)host="sun";
            List<Vec3> points=new ArrayList<>();
            for(int k=0;k<=128;k++){
                long when=day+Math.round(period*24000*k/128.0);
                points.add(SolarSystem.bodyCenter(key,when,0).subtract(SolarSystem.bodyCenter(host,when,0)));
            }
            return points;
        });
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
            gear.setMessage(Component.literal("Maximum cruise speed: "+speed(AstroFlight.SPEEDS[Math.max(0,Math.min(6,AstroNetwork.client().gear()))])));
            gear.active=AstroNetwork.client().eligible();
            map.setMessage(Component.literal("Minimap: "+(AstroControls.showMinimap?"On":"Off")));
            arrival.setMessage(Component.literal("On arrival: "+(AstroControls.autoEntry?"Enter destination":"Hold in orbit")));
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
            marks.clear();hitRadii.clear();beltMarks.clear();
            if(!local){
                for(int k=0;k<128;k++){
                    double angle=k*2*Math.PI/128,rad=AsteroidBelt.INNER+(AsteroidBelt.OUTER-AsteroidBelt.INNER)*((k*47%127)/126.0);
                    int[] q=project(new Vec3(rad*Math.cos(angle),0,rad*Math.sin(angle)),range,false);
                    beltMarks.add(q);
                    g.fill(q[0],q[1],q[0]+1,q[1]+1,id.equals("minor_belt")?0xffc2ad83:0xff68635c);
                }
            }
            List<String> visible=new ArrayList<>();
            for(String body:order){
                if(local&&!body.equals(parent)&&!parent.equals(parent(body)))continue;
                if(!local&&parent(body)!=null)continue;
                visible.add(body);
                if(body.equals(local?parent:"sun")||body.equals("minor_belt"))continue;
                for(Vec3 v:orbit(body,day)){
                    int[] q=project(v,range,local);
                    g.fill(q[0],q[1],q[0]+1,q[1]+1,0xff3a3d46);
                }
            }
            visible.sort((a,b)->Double.compare(AtlasModels.rotate(SolarSystem.bodyCenter(b,day,pt).subtract(origin),yaw,tilt).z,
                    AtlasModels.rotate(SolarSystem.bodyCenter(a,day,pt).subtract(origin),yaw,tilt).z));
            for(String body:visible)marks.put(body,project((body.equals("minor_belt")?AsteroidBelt.nearest(pos,day,pt):SolarSystem.bodyCenter(body,day,pt)).subtract(origin),range,local));
            for(String body:visible){
                int[] q=marks.get(body);
                double unit=Math.max(3,Math.min(7,Math.min(mw,mh)/45.0));
                double relative=Math.max(.42,Math.min(2.15,Math.pow(SolarSystem.half(body)/SolarSystem.half("earth"),.23)));
                double radius=Math.max(1.3,unit*relative*AstroControls.atlasBodyScale);
                double outer=1.8;
                for(var band:RingSystems.bands(body))outer=Math.max(outer,band.outer()/SolarSystem.half(body)*1.42);
                double nearest=Double.POSITIVE_INFINITY;
                for(String other:visible)if(!other.equals(body)){
                    int[] o=marks.get(other);nearest=Math.min(nearest,Math.hypot(o[0]-q[0],o[1]-q[1]));
                }
                radius=AtlasProjection.fit(radius,outer,nearest);
                hitRadii.put(body,Math.max(3,radius*outer));
                if(body.equals(id)){
                    int n=(int)Math.ceil(radius*outer+2);
                    for(int sx:new int[]{-1,1})for(int sy:new int[]{-1,1}){
                        int x=q[0]+sx*n,y=q[1]+sy*n,dx=x-sx*3,dy=y-sy*3;
                        g.fill(Math.min(x,dx),y,Math.max(x,dx)+1,y+1,0xffc4c4c4);
                        g.fill(x,Math.min(y,dy),x+1,Math.max(y,dy)+1,0xffc4c4c4);
                    }
                }
                if(body.equals("minor_comet")){
                    Vec3 v=SolarSystem.bodyCenter(body,day,pt).subtract(origin);
                    int[] tip=project(v.scale(1.30),range,local);
                    double dx=tip[0]-q[0],dy=tip[1]-q[1],length=Math.hypot(dx,dy);
                    if(length>.1)for(int k=1;k<=12;k++){
                        int x=q[0]+(int)Math.round(dx/length*k),y=q[1]+(int)Math.round(dy/length*k);
                        g.fill(x,y,x+1,y+1,((180-k*10)<<24)|0x91cddd);
                    }
                }
                AtlasModels.draw(g,body,q[0],q[1],radius,day,pt,yaw,tilt);
                if(body.equals(id)||body.equals(parent)||body.equals("sun"))g.drawString(font,title(body),q[0]+(int)(radius*outer)+4,q[1]-4,0xffeeeeee,false);
            }
            if(!local||pos.distanceTo(origin)<=range*1.2){
                int[] you=project(pos.subtract(origin),range,local);g.fill(you[0]-1,you[1]-1,you[0]+2,you[1]+2,0xffa7df9a);
            }
            g.disableScissor();
            double remaining=selectedDistance();
            g.drawString(font,title(id)+"  "+distance(remaining),mx,infoY,0xff404040,false);
            g.drawString(font,(MinorBodies.named(id)!=null?(id.equals("minor_belt")?"72 shared mining regions":MinorBodies.named(id).mineable()?"Shared mineable asteroid":"Comet flyby"):id.equals("sun")?"Fly through in space":PlanetSurfaces.atmosphereOnly(id)?"Atmosphere exploration":NaturalTravel.landable(id)?"Landable":"Flyby only")+"  /  "+(local?title(parent)+" system":GalacticAddress.SOL.region()),mx,infoY+10,0xff555555,false);
            var risk=WorldHazards.of(id);
            String warning=risk.risk().label+" - "+risk.reason();
            g.drawString(font,font.plainSubstrByWidth(warning,mw),mx,infoY+20,0xff404040,false);
            if(listOpen)for(int i=0;i<rows&&page*rows+i<order.size();i++){
                var level=WorldHazards.of(order.get(page*rows+i)).risk();
                int xx=mx-25,yy=top+30+i*23+5;
                g.fill(xx,yy,xx+9,yy+9,0xff404040);
                g.fill(xx+1,yy+1,xx+8,yy+8,0xff000000|level.color);
                g.drawCenteredString(font,level==WorldHazards.Risk.LOW?"1":level==WorldHazards.Risk.HIGH?"2":"3",xx+4,yy+1,0xff202020);
            }
            primary.setMessage(Component.literal(canLand()?(PlanetSurfaces.atmosphereOnly(id)?"Enter atmosphere":"Land"):id.equals("minor_belt")?"Visit field":"Travel"));primary.active=AstroNetwork.client().eligible();
            secondary.setMessage(Component.literal(AstroNetwork.client().automatic()?"Cancel flight":"Set target"));
            if(listOpen)g.drawString(font,(page+1)+"/"+((order.size()+rows-1)/rows),left+32,top+ph-20,0xff404040,false);
        }
        super.render(g,mouseX,mouseY,partial);
        if(!settings){
            if(listOpen)for(int i=0;i<rows&&page*rows+i<order.size();i++){
                int xx=mx-25,yy=top+30+i*23+5;
                if(mouseX>=xx-2&&mouseX<xx+11&&mouseY>=yy-2&&mouseY<yy+11){
                    var risk=WorldHazards.of(order.get(page*rows+i));
                    g.renderTooltip(font,Component.literal(risk.risk().label+": "+risk.reason()),mouseX,mouseY);
                    return;
                }
            }
            if(mouseX>=mx&&mouseX<mx+mw&&mouseY>=infoY+18&&mouseY<infoY+30){
                var risk=WorldHazards.of(AstroFlight.BODIES.get(selected));
                g.renderTooltip(font,Component.literal(risk.risk().label+": "+risk.reason()),mouseX,mouseY);
            }
        }
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        if(!settings&&button==0&&over(x,y)){
            dragging=true;double best=Double.POSITIVE_INFINITY;String hit=null;
            for(var entry:marks.entrySet()){
                int[] q=entry.getValue();double dx=q[0]-x,dy=q[1]-y,d=dx*dx+dy*dy;
                double radius=hitRadii.getOrDefault(entry.getKey(),5.0);
                if(d<=radius*radius&&d<best){best=d;hit=entry.getKey();}
            }
            if(hit==null)for(int[] q:beltMarks)if(Math.hypot(q[0]-x,q[1]-y)<=4){hit="minor_belt";break;}
            if(hit!=null){String oldParent=parent(AstroFlight.BODIES.get(selected));selected=AstroFlight.BODIES.indexOf(hit);if(!Objects.equals(oldParent,parent(hit)))zoom=1;}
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
        if(!settings&&listOpen&&x>=left&&x<mx&&y>=top+20&&y<top+ph-28){page=Math.max(0,Math.min((order.size()-1)/rows,page+(delta<0?1:-1)));rebuild();return true;}
        return super.mouseScrolled(x,y,delta);
    }
    @Override public boolean isPauseScreen(){return false;}
}
