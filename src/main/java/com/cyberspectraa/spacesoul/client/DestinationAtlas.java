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

/** Responsive instrument panel; live map and independent rotating material preview. */
public final class DestinationAtlas extends Screen {
    private final List<String> order=List.of("sun","mercury","venus","earth","moon","mars","phobos","deimos","jupiter","io","europa","ganymede","callisto","saturn","titan","enceladus","uranus","neptune","triton","pluto");
    private final Map<String,int[]> marks=new HashMap<>();
    private final Map<String,AtlasButton> listButtons=new HashMap<>();
    private final Map<String,Double> hitRadii=new HashMap<>();
    private final Map<String,List<Vec3>> paths=new HashMap<>();
    private final long opened=System.nanoTime();
    private long pathDay=Long.MIN_VALUE;
    private int selected,page,rows,left,top,pw,ph,mx,my,mw,mh,ix,iy,iw,ih,listWidth;
    private double yaw=.2,tilt=1.40,zoom=1;
    private boolean dragging,settings,listOpen=true,layoutInitialized,wide;
    private Button primary,secondary,gear,map,arrival;
    public DestinationAtlas(){super(Component.literal("Navigation atlas"));selected=Math.max(0,Math.min(AstroFlight.BODIES.size()-1,AstroNetwork.client().target()));}
    private Button button(String label,int x,int y,int w,int h,Button.OnPress press,boolean accent,int icon){
        return addRenderableWidget(new AtlasButton(x,y,Math.max(12,w),h,Component.literal(label),press,accent,icon));
    }
    @Override protected void init(){
        listButtons.clear();left=6;top=6;pw=width-12;ph=height-12;
        if(!layoutInitialized){listOpen=width>=410;layoutInitialized=true;}
        if(pw<220)listOpen=false;
        listWidth=listOpen?Math.min(132,Math.max(90,pw/5)):0;
        wide=pw>=490&&ph>=215;
        mx=left+8+(listOpen?listWidth+8:0);my=top+32;
        int bottom=top+ph-31;
        if(wide){
            iw=Math.min(166,Math.max(136,pw/4));ix=left+pw-iw-8;iy=my;ih=bottom-my-4;
            mw=ix-mx-8;mh=ih;
        }else{
            mw=left+pw-8-mx;
            ih=Math.max(45,Math.min(72,(ph-65)/3));iy=bottom-ih-4;ix=mx;iw=mw;mh=Math.max(20,iy-my-6);
        }
        rows=Math.max(1,(ph-70)/21);page=Math.max(0,Math.min(page,(order.size()-1)/rows));
        if(settings){
            int step=Math.min(26,Math.max(19,(ph-65)/4)),y=top+34,w=pw-24,x=left+12;
            gear=button("",x,y,w,18,b->AstroControls.aimAssist=!AstroControls.aimAssist,false,0);
            map=button("",x,y+step,w,18,b->AstroControls.showMinimap=!AstroControls.showMinimap,false,0);
            addRenderableWidget(new BodySizeSlider(x,y+step*2,w,18));
            arrival=button("",x,y+step*3,w,18,b->AstroControls.autoEntry=!AstroControls.autoEntry,false,0);
            button("Back",left+8,top+ph-25,70,18,b->{settings=false;rebuild();},false,0);return;
        }
        if(listOpen){
            for(int i=0;i<rows&&page*rows+i<order.size();i++){
                String id=order.get(page*rows+i);
                listButtons.put(id,(AtlasButton)button(title(id),left+9,my+2+i*21,listWidth-2,19,b->select(id),false,0xff000000|WorldHazards.of(id).risk().color));
            }
            button("<",left+9,bottom+3,22,19,b->{if(page>0){page--;rebuild();}},false,0);
            button(">",left+listWidth-13,bottom+3,22,19,b->{if((page+1)*rows<order.size()){page++;rebuild();}},false,0);
        }
        int actionWidth=(left+pw-8-mx-6)/2;
        primary=button("Travel",mx,bottom+3,actionWidth,20,b->choosePrimary(),true,0);
        secondary=button("Aim at target",mx+actionWidth+6,bottom+3,actionWidth,20,b->{
            if(AstroNetwork.client().automatic())AstroNetwork.send(TravelIntent.control(TravelIntent.Kind.TOGGLE));
            else {AstroNetwork.send(TravelIntent.target(TravelIntent.Kind.TARGET,id()));faceTarget();}
            onClose();
        },false,0);
        int right=left+pw-8;
        button("Done",right-36,top+6,36,19,b->onClose(),false,0);
        button("Options",right-94,top+6,54,19,b->{settings=true;rebuild();},false,0);
        if(pw>=220)button(listOpen?"Hide list":"Bodies",right-152,top+6,54,19,b->{listOpen=!listOpen;rebuild();},false,0);
    }
    private static final class BodySizeSlider extends AbstractSliderButton{
        BodySizeSlider(int x,int y,int w,int h){super(x,y,w,h,Component.empty(),(AstroControls.atlasBodyScale-.35)/1.65);updateMessage();}
        @Override protected void updateMessage(){setMessage(Component.literal("Map model size: "+Math.round((.35+value*1.65)*100)+"%"));}
        @Override protected void applyValue(){AstroControls.atlasBodyScale=.35+value*1.65;}
    }
    private void rebuild(){clearWidgets();init();}
    private String id(){return AstroFlight.BODIES.get(selected);}
    private void select(String body){String old=parent(id());selected=AstroFlight.BODIES.indexOf(body);if(!Objects.equals(old,parent(body)))zoom=1;int next=order.indexOf(body)/rows;if(listOpen&&page!=next){page=next;rebuild();}}
    private String parent(String body){if(body.equals("moon"))return "earth";var extra=ExtendedBodies.named(body);return extra!=null&&extra.parent!=null?extra.parent.id():null;}
    private double selectedDistance(){return minecraft==null||minecraft.player==null||minecraft.level==null?Double.POSITIVE_INFINITY:NavigationSpace.gap(id(),minecraft.player.position().add(NavigationSpace.offset(AstroNetwork.client().offset())),minecraft.level.getDayTime(),0);}
    private boolean canLand(){return NaturalTravel.landable(id())&&selectedDistance()<=NavigationSpace.entry(id())&&!AstroNetwork.client().automatic();}
    private void faceTarget(){
        if(minecraft==null||minecraft.player==null||minecraft.level==null)return;
        var sample=AstroNetwork.sample(minecraft.level.getDayTime(),0);
        Vec3 d=NavigationSpace.center(id(),sample.day(),sample.partial()).subtract(minecraft.player.getEyePosition().add(NavigationSpace.offset(sample.offset())));
        if(d.lengthSqr()<1)return;
        minecraft.player.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));
        minecraft.player.setXRot((float)-Math.toDegrees(Math.atan2(d.y,Math.hypot(d.x,d.z))));
    }
    private void choosePrimary(){AstroNetwork.send(TravelIntent.target(canLand()?TravelIntent.Kind.ENTER:AstroControls.autoEntry&&NaturalTravel.landable(id())?TravelIntent.Kind.GUIDE_ENTER:TravelIntent.Kind.GUIDE,id()));onClose();}
    private boolean over(double x,double y){return x>=mx&&x<mx+mw&&y>=my&&y<my+mh;}
    private int[] project(Vec3 v,double range,boolean local){
        double d=v.length(),scale=local?1/range:d<1?0:(NavigationSpace.compressed()?AtlasProjection.compressedRadial(d,range):AtlasProjection.radial(d,range))/d;
        Vec3 p=AtlasModels.rotate(v.scale(scale),yaw,NavigationSpace.compressed()?AtlasProjection.mapTilt(tilt):tilt);
        double depth=NavigationSpace.compressed()?1:1/(1+Math.max(-.8,Math.min(.8,p.z))*.22);
        double r=Math.min(mw,mh)*.45*zoom;
        return new int[]{mx+mw/2+(int)Math.round(p.x*r*depth),my+mh/2+(int)Math.round(p.y*r*depth)};
    }
    private List<Vec3> orbit(String id,long day){
        if(NavigationSpace.compressed())return java.util.List.of();
        long bucket=Math.floorDiv(day,24000);if(bucket!=pathDay){paths.clear();pathDay=bucket;}
        return paths.computeIfAbsent(id,key->{
            var extra=ExtendedBodies.named(key);
            double period=extra!=null?extra.period:key.equals("moon")?SolarSystem.LUNAR_ORBIT_DAYS:
                switch(key){case "mercury"->87.969;case "venus"->224.701;case "earth"->365.256;case "mars"->686.98;case "jupiter"->4332.59;case "saturn"->10759.22;case "uranus"->30688.5;case "pluto"->90560;default->60182;};
            String host=parent(key);if(host==null)host="sun";
            List<Vec3> points=new ArrayList<>();
            for(int k=0;k<=160;k++){long when=day+Math.round(period*24000*k/160.0);points.add(NavigationSpace.center(key,when,0).subtract(NavigationSpace.center(host,when,0)));}
            return points;
        });
    }
    private void panel(GuiGraphics g,int x,int y,int w,int h){
        g.fill(x-1,y-1,x+w+1,y+h+1,0xff0a1118);g.fillGradient(x,y,x+w,y+h,0xff202e3a,0xff111b24);
        g.fill(x,y,x+w,y+1,0xff506678);g.fill(x,y,x+1,y+h,0xff384b5b);g.fill(x,y+h-1,x+w,y+h,0xff0d141c);
    }
    private void line(GuiGraphics g,String s,int x,int y,int w,int color){g.drawString(font,font.plainSubstrByWidth(s,Math.max(0,w)),x,y,color,false);}
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial){
        renderBackground(g);
        g.fill(left+2,top+3,left+pw+2,top+ph+3,0xb0000000);
        g.fillGradient(left,top,left+pw,top+ph,0xff374957,0xff1b2935);
        g.fill(left,top,left+pw,top+2,0xff8095a2);g.fill(left,top,left+2,top+ph,0xff526879);
        g.fill(left,top+ph-2,left+pw,top+ph,0xff101921);g.fill(left+pw-2,top,left+pw,top+ph,0xff101921);
        int headerSpace=pw-(pw>=220?164:106);
        line(g,settings?"Flight options":"NAV / Solar System",left+9,top+8,headerSpace,0xffe8f1f7);
        if(headerSpace>96)line(g,"Milky Way / Orion Spur",left+9,top+19,headerSpace,0xff9bb4c5);
        if(settings){
            gear.setMessage(Component.literal("Cruise aim assist: "+(AstroControls.aimAssist?"On":"Off")));
            map.setMessage(Component.literal("Minimap: "+(AstroControls.showMinimap?"On":"Off")));
            arrival.setMessage(Component.literal("Arrival: "+(AstroControls.autoEntry?"Enter destination":"Hold in orbit")));
            super.render(g,mouseX,mouseY,partial);return;
        }
        if(listOpen){panel(g,left+8,my,listWidth,top+ph-33-my);line(g,(page+1)+"/"+((order.size()+rows-1)/rows),left+37,top+ph-21,listWidth-40,0xffb7c7d2);}
        panel(g,mx,my,mw,mh);panel(g,ix,iy,iw,ih);
        if(minecraft!=null&&minecraft.player!=null&&minecraft.level!=null){
            var sample=AstroNetwork.sample(minecraft.level.getDayTime(),partial);long day=sample.day();float pt=sample.partial();
            String id=id(),parent=parent(id);boolean local=parent!=null;
            Vec3 origin=NavigationSpace.center(local?parent:"sun",day,pt),pos=minecraft.player.position().add(NavigationSpace.offset(sample.offset()));
            double range=NavigationSpace.compressed()?26000:7.7e11;if(local){range=NavigationSpace.compressed()?100:1e6;for(String body:order)if(parent.equals(parent(body)))range=Math.max(range,NavigationSpace.center(body,day,pt).distanceTo(origin)*1.25);}
            g.enableScissor(mx+1,my+1,mx+mw-1,my+mh-1);
            g.fillGradient(mx+1,my+1,mx+mw-1,my+mh-1,0xff0a1320,0xff101e2b);
            for(int i=0;i<100;i++){
                int x=mx+Math.floorMod(i*137+31,Math.max(1,mw)),y=my+Math.floorMod(i*79+17,Math.max(1,mh));
                g.fill(x,y,x+1,y+1,i%11==0?0xff5a7186:0xff26384a);
            }
            marks.clear();hitRadii.clear();
            List<String> visible=new ArrayList<>();
            for(String body:order){
                if(local&&!body.equals(parent)&&!parent.equals(parent(body)))continue;
                if(!local&&parent(body)!=null)continue;
                visible.add(body);
                if(body.equals(local?parent:"sun"))continue;
                int[] last=null;int n=0;
                for(Vec3 v:orbit(body,day)){
                    int[] q=project(v,range,local);
                    int c=body.equals(id)?0xff739fb2:0xff334c61;
                    if(last!=null&&n%4!=0)trace(g,last,q,c);
                    last=q;n++;
                }
            }
            visible.sort((a,b)->Double.compare(AtlasModels.rotate(NavigationSpace.center(b,day,pt).subtract(origin),yaw,tilt).z,AtlasModels.rotate(NavigationSpace.center(a,day,pt).subtract(origin),yaw,tilt).z));
            for(String body:visible)marks.put(body,project(NavigationSpace.center(body,day,pt).subtract(origin),range,local));
            for(String body:visible){
                int[] q=marks.get(body);
                double unit=Math.max(3.5,Math.min(8,Math.min(mw,mh)/30.0));
                double relative=Math.max(.42,Math.min(2.15,Math.pow(NavigationSpace.half(body)/NavigationSpace.half("earth"),.23)));
                double radius=Math.max(1.3,unit*relative*AstroControls.atlasBodyScale),outer=1.8;
                for(var band:RingSystems.bands(body))outer=Math.max(outer,band.outer()/SolarSystem.half(body)*1.42);
                double nearest=Double.POSITIVE_INFINITY;for(String other:visible)if(!other.equals(body)){int[] o=marks.get(other);nearest=Math.min(nearest,Math.hypot(o[0]-q[0],o[1]-q[1]));}
                radius=AtlasProjection.fit(radius,outer,nearest);hitRadii.put(body,Math.max(4,radius*outer));
                if(radius<2.2){
                    int c=0xff000000|color(body);g.fill(q[0]-1,q[1]-1,q[0]+2,q[1]+2,c);
                }else AtlasModels.draw(g,body,q[0],q[1],radius,day,pt,NavigationSpace.compressed()?.65:yaw,NavigationSpace.compressed()?.65:tilt);
            }
            if(!local||pos.distanceTo(origin)<=range*1.2){int[] you=project(pos.subtract(origin),range,local);g.fill(you[0]-2,you[1]-1,you[0]+3,you[1]+2,0xff89d3a5);g.fill(you[0]-1,you[1]-2,you[0]+2,you[1]+3,0xff89d3a5);}
            // Draw the selected label and marker last, never beneath another planet.
            int[] selectedMark=marks.get(id);
            if(selectedMark!=null&&over(selectedMark[0],selectedMark[1])){
                int n=(int)Math.ceil(hitRadii.getOrDefault(id,4.0)+2);
                corners(g,selectedMark[0],selectedMark[1],n,0xff92dce6);
                String label=title(id);int tw=Math.min(font.width(label),Math.max(0,mw-12));
                int tx=AtlasProjection.labelX(selectedMark[0]+n+3,tw+4,mx+4,mx+mw-4);
                int ty=Math.max(my+18,Math.min(my+mh-25,selectedMark[1]-4));
                if(tx<selectedMark[0]+n+3)ty=Math.max(my+18,selectedMark[1]-n-11);
                g.fill(tx-2,ty-2,tx+tw+2,ty+10,0xd00a1320);
                line(g,label,tx,ty,tw,0xffe0eff7);
            }
            String mapTitle=local?title(parent)+" system":NavigationSpace.compressed()?"Shared Sol / schematic":"Live orbital map";
            line(g,mapTitle,mx+6,my+5,mw-12,0xffafc9da);
            if(mh>45)line(g,"Drag / scroll to explore",mx+6,my+mh-13,mw-12,0xff7490a6);
            g.disableScissor();
            drawProfile(g,id,day,pt);
            primary.setMessage(Component.literal(canLand()?(PlanetSurfaces.atmosphereOnly(id)?"Enter atmosphere":"Land"):"Travel"));
            primary.active=AstroNetwork.client().eligible()&&!AstroNetwork.client().automatic();
            secondary.setMessage(Component.literal(AstroNetwork.client().automatic()?"Cancel flight":"Aim at target"));
        }
        listButtons.forEach((id,widget)->widget.selected(id.equals(id())));
        super.render(g,mouseX,mouseY,partial);
        if(listOpen&&!settings){
            int index=(mouseY-my-2)/21+page*rows;
            if(mouseX>=left+9&&mouseX<left+9+listWidth&&mouseY>=my+2&&mouseY<my+2+rows*21&&index>=0&&index<order.size()){
                var risk=WorldHazards.of(order.get(index));g.renderTooltip(font,Component.literal(risk.risk().label+": "+risk.reason()),mouseX,mouseY);
            }
        }
    }
    private void drawProfile(GuiGraphics g,String id,long day,float pt){
        var profile=PlanetIdentity.of(id);var surface=PlanetSurfaces.named(id);var risk=WorldHazards.of(id).risk();
        int x=ix+7,y=iy+6,w=iw-14;
        g.enableScissor(ix+1,iy+1,ix+iw-1,iy+ih-1);
        line(g,title(id)+" / "+profile.type(),x,y,w,0xffe8f4fa);
        double spin=.4+(System.nanoTime()-opened)/1e9*.22;
        if(wide){
            int height=Math.max(25,Math.min(88,ih-102));int center=iy+22+height/2;
            double extent=1.8;for(var band:RingSystems.bands(id))extent=Math.max(extent,band.outer()/SolarSystem.half(id)*1.55);
            double size=Math.min((height-4)/3.2,(iw-14)/(2*extent+1));
            AtlasModels.preview(g,id,ix+iw/2,center,Math.max(5,size),day,pt,spin);
            y=iy+22+height;
        }else{
            int size=Math.max(5,Math.min(13,(ih-17)/4));
            AtlasModels.preview(g,id,ix+iw-27,iy+ih/2+3,size,day,pt,spin);
            y+=12;w=Math.max(24,w-55);
        }
        line(g,risk.label+" | "+distance(selectedDistance()),x,y,w,0xff000000|risk.color);y+=11;
        line(g,"Gravity  "+String.format(Locale.ROOT,"%.3g g",surface==null?1:surface.gravity),x,y,w,0xffc9dce9);y+=10;
        line(g,"Air  "+profile.air(),x,y,w,0xffc9dce9);y+=10;
        line(g,"Temp  "+profile.temperatureLabel(),x,y,w,0xffc9dce9);y+=10;
        if(wide){
            line(g,"Pressure  "+profile.pressureLabel(),x,y,w,0xffc9dce9);y+=10;
            line(g,profile.breathable()?"Breathable":"Life support required",x,y,w,profile.breathable()?0xff9bdfad:0xffe8b77b);y+=10;
            line(g,profile.feature(),x,y,w,0xff9bb4c5);y+=10;
            if(y+8<iy+ih)line(g,"Event: "+WorldHazards.of(id).event().label,x,y,w,0xff9bb4c5);
        }
        g.disableScissor();
    }
    private void trace(GuiGraphics g,int[] a,int[] b,int color){
        int dx=b[0]-a[0],dy=b[1]-a[1],steps=Math.max(Math.abs(dx),Math.abs(dy));
        if(steps>160)return;
        for(int i=0;i<=steps;i++){double t=steps==0?0:i/(double)steps;int x=a[0]+(int)Math.round(dx*t),y=a[1]+(int)Math.round(dy*t);if(over(x,y))g.fill(x,y,x+1,y+1,color);}
    }
    private void corners(GuiGraphics g,int x,int y,int n,int c){
        for(int sx:new int[]{-1,1})for(int sy:new int[]{-1,1}){int a=x+sx*n,b=y+sy*n,d=a-sx*4,e=b-sy*4;g.fill(Math.min(a,d),b,Math.max(a,d)+1,b+1,c);g.fill(a,Math.min(b,e),a+1,Math.max(b,e)+1,c);}
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        if(!settings&&button==0&&over(x,y)){dragging=true;double best=Double.POSITIVE_INFINITY;String hit=null;
            for(var e:marks.entrySet()){int[] q=e.getValue();double d=Math.hypot(x-q[0],y-q[1]);if(d<=hitRadii.getOrDefault(e.getKey(),4.0)&&d<best){best=d;hit=e.getKey();}}
            if(hit!=null)select(hit);return true;}
        return super.mouseClicked(x,y,button);
    }
    @Override public boolean mouseReleased(double x,double y,int button){dragging=false;return super.mouseReleased(x,y,button);}
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){if(dragging&&button==0){yaw+=dx*.014;tilt=NavigationSpace.compressed()?AtlasProjection.mapTilt(tilt+dy*.012):Math.max(-1.5,Math.min(1.5,tilt+dy*.012));return true;}return super.mouseDragged(x,y,button,dx,dy);}
    @Override public boolean mouseScrolled(double x,double y,double delta){if(!settings&&over(x,y)){zoom=Math.max(.65,Math.min(12,zoom*Math.pow(1.18,delta)));return true;}if(!settings&&listOpen&&x>=left&&x<mx&&y>=my&&y<top+ph-33){page=Math.max(0,Math.min((order.size()-1)/rows,page+(delta<0?1:-1)));rebuild();return true;}return super.mouseScrolled(x,y,delta);}
    @Override public boolean isPauseScreen(){return false;}
}
