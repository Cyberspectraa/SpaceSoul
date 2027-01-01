package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.flight.*;
import com.cyberspectraa.spacesoul.ship.*;
import com.cyberspectraa.spacesoul.space.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.phys.Vec3;
import java.util.*;
/** The approved CRT: schematic XZ chart, no rotating tiny 3D models. */
public final class DestinationAtlas extends AbstractContainerScreen<NavigationMenu>{
    private static final int SCREEN=0xff000000|ShipStyle.SCREEN,TEXT=0xff000000|ShipStyle.TEXT,HOT=0xff000000|ShipStyle.HOT,SCAN=0xff000000|ShipStyle.SCAN,LINE=0xff3b5134;
    private static final List<String> ORDER=List.of("sun","mercury","venus","earth","moon","mars","phobos","deimos","jupiter","io","europa","ganymede","callisto","saturn","titan","enceladus","uranus","neptune","triton","pluto");
    private final Map<String,int[]> marks=new LinkedHashMap<>();
    private final Map<String,AtlasButton> destinationButtons=new LinkedHashMap<>();
    private boolean firstLayout=true;
    private String selected=AstroFlight.BODIES.get(Math.max(0,Math.min(AstroFlight.BODIES.size()-1,AstroNetwork.client().target()))),group="";
    private int turns,page,rows,l,t,w,h,mx,my,mw,mh,lw,infoY;
    private int confirm=-1;
    private AtlasButton target,guide,land,cancel,local;
    private boolean wide;
    public DestinationAtlas(NavigationMenu menu,Inventory inv,Component title){super(menu,inv,title);}
    private AtlasButton button(String label,int x,int y,int width,int height,Runnable action){
        return addRenderableWidget(new AtlasButton(x,y,Math.max(12,width),height,Component.literal(label),b->action.run(),false,0));
    }
    private String parent(String id){var body=CompressedSolLayout.body(id);return body==null?"":body.parent();}
    private List<String> visibleBodies(){return ORDER.stream().filter(id->group.isEmpty()?parent(id).isEmpty()||parent(id).equals("sun"):id.equals(group)||parent(id).equals(group)).toList();}
    private String localGroup(){String parent=parent(selected);return !parent.isEmpty()&&!parent.equals("sun")?parent:selected;}
    private void rebuild(){confirm=-1;marks.clear();clearWidgets();init();}
    private void select(String id){selected=id;confirm=-1;}
    @Override protected void init(){
        imageWidth=Math.min(width-10,550);imageHeight=Math.min(height-10,330);super.init();
        l=leftPos;t=topPos;w=imageWidth;h=imageHeight;wide=w>=430;
        lw=Math.max(70,Math.min(112,w/4));mx=l+lw+12;my=t+43;mw=w-lw-22-(wide?130:0);mh=Math.max(22,h-113-(wide?0:34));infoY=wide?my:my+mh+4;
        rows=Math.max(1,(mh-22)/15);
        if(firstLayout){String parent=parent(selected);if(!parent.isEmpty()&&!parent.equals("sun"))group=parent;page=Math.max(0,visibleBodies().indexOf(selected))/rows;firstLayout=false;}
        var ids=visibleBodies();page=Math.max(0,Math.min(page,(ids.size()-1)/rows));destinationButtons.clear();
        for(int n=0;n<rows&&page*rows+n<ids.size();n++){String id=ids.get(page*rows+n);destinationButtons.put(id,button(SolarNavigationHud.title(id),l+7,my+n*15,lw,14,()->select(id)));}
        button("<",l+7,my+mh-17,(lw-4)/2,15,()->{if(page>0){page--;rebuild();}});
        button(">",l+7+lw/2+2,my+mh-17,lw/2-2,15,()->{if((page+1)*rows<ids.size()){page++;rebuild();}});
        int topW=(w-20)/4;
        button("SOL",l+7,t+22,topW,16,()->{if(!group.isEmpty())select(group);group="";page=0;rebuild();});
        local=button("LOCAL",l+9+topW,t+22,topW,16,()->{group=localGroup();page=0;rebuild();});
        button("ROT 90",l+11+topW*2,t+22,topW,16,()->{turns=(turns+1)%4;marks.clear();confirm=-1;});
        button("EXIT",l+13+topW*3,t+22,topW,16,this::onClose);
        int actionW=(w-22)/4,y=t+h-23;
        target=button("TARGET",l+7,y,actionW,16,()->send(NavPolicy.TARGET,false));
        guide=button("GUIDE",l+9+actionW,y,actionW,16,()->send(NavPolicy.GUIDE,true));
        land=button("LAND",l+11+actionW*2,y,actionW,16,()->send(NavPolicy.LAND,true));
        cancel=button("CANCEL",l+13+actionW*3,y,actionW,16,()->{confirm=-1;click(NavPolicy.CANCEL);});
    }
    private void click(int action){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,action);}
    private void send(int action,boolean confirmation){
        int i=AstroFlight.BODIES.indexOf(selected);if(i<0)return;
        int code=action*NavPolicy.COUNT+i;
        if(confirmation&&confirm!=code){confirm=code;return;}
        confirm=-1;click(code);
        if(action==NavPolicy.LAND||action==NavPolicy.GUIDE)onClose();
    }
    private boolean solid(){return NaturalTravel.landable(selected)&&!PlanetSurfaces.atmosphereOnly(selected);}
    private double gap(){if(minecraft==null||minecraft.player==null||minecraft.level==null)return Double.POSITIVE_INFINITY;
        var sample=AstroNetwork.sample(minecraft.level.getDayTime(),0);
        return NavigationSpace.gap(selected,minecraft.player.position().add(NavigationSpace.offset(sample.offset())),sample.day(),sample.partial());
    }
    @Override protected void containerTick(){
        if(minecraft==null||minecraft.player==null||!menu.stillValid(minecraft.player)){onClose();return;}
        var state=AstroNetwork.client();boolean ready=!state.automatic()&&!state.enabled()&&Math.abs(state.speed())<.5;
        target.active=guide.active=ready;land.active=ready&&solid()&&gap()<=NavigationSpace.entry(selected);
        cancel.active=state.enabled()||state.automatic()||Math.abs(state.speed())>=.5;
        local.active=visibleLocal();destinationButtons.forEach((id,b)->b.selected(id.equals(selected)));
        guide.setMessage(Component.literal(confirm==NavPolicy.GUIDE*NavPolicy.COUNT+AstroFlight.BODIES.indexOf(selected)?"CONFIRM":"GUIDE"));
        land.setMessage(Component.literal(confirm==NavPolicy.LAND*NavPolicy.COUNT+AstroFlight.BODIES.indexOf(selected)?"CONFIRM":"LAND"));
    }
    private boolean visibleLocal(){String id=localGroup();return ORDER.stream().anyMatch(b->!b.equals(id)&&parent(b).equals(id))&&!id.equals("sun");}
    private void text(GuiGraphics g,String s,int x,int y,int max,int color){g.drawString(font,font.plainSubstrByWidth(s,Math.max(0,max)),x,y,color,false);}
    private void chart(GuiGraphics g){
        marks.clear();g.fill(mx,my,mx+mw,my+mh,0xff111b11);
        g.renderOutline(mx,my,mw,mh,LINE);
        for(int x=mx+8;x<mx+mw;x+=16)g.fill(x,my+1,x+1,my+mh-1,SCAN);
        for(int y=my+8;y<my+mh;y+=16)g.fill(mx+1,y,mx+mw-1,y+1,SCAN);
        if(minecraft==null||minecraft.level==null||minecraft.player==null)return;
        long day=minecraft.level.getDayTime();var origin=group.isEmpty()?NavigationSpace.center("sun",day,0):NavigationSpace.center(group,day,0);
        var ids=visibleBodies();double range=1;
        for(String id:ids){Vec3 d=NavigationSpace.center(id,day,0).subtract(origin);range=Math.max(range,Math.max(Math.abs(d.x),Math.abs(d.z)));}
        double scale=Math.max(1,Math.min(mw,mh)/2.0-13)/range;
        int cx=mx+mw/2,cy=my+mh/2;
        for(String id:ids){
            Vec3 d=NavigationSpace.center(id,day,0).subtract(origin);var rot=NavPolicy.rotate(d.x,d.z,turns);
            int x=cx+(int)Math.round(rot[0]*scale),y=cy+(int)Math.round(rot[1]*scale);marks.put(id,new int[]{x,y});
            int sz=id.equals("sun")?3:parent(id).equals("sun")?2:1;
            g.renderOutline(x-sz,y-sz,sz*2+1,sz*2+1,id.equals(selected)?HOT:TEXT);
            if(id.equals("saturn")||id.equals("uranus")||id.equals("neptune")||id.equals("jupiter"))g.fill(x-4,y,x+5,y+1,TEXT);
        }
        // Selected mark and label are always rendered last.
        int[] pos=marks.get(selected);if(pos!=null){
            int x=pos[0],y=pos[1];g.renderOutline(x-6,y-6,13,13,HOT);
            String label=SolarNavigationHud.title(selected);int tw=Math.min(font.width(label),mw-6);
            int tx=Math.max(mx+3,Math.min(mx+mw-tw-3,x+8)),ty=Math.max(my+3,Math.min(my+mh-11,y-12));
            g.fill(tx-1,ty-1,tx+tw+1,ty+9,SCREEN);text(g,label,tx,ty,tw,HOT);
        }
        var sample=AstroNetwork.sample(day,0);Vec3 at=minecraft.player.position().add(NavigationSpace.offset(sample.offset())).subtract(origin);var rotated=NavPolicy.rotate(at.x,at.z,turns);
        double px0=cx+rotated[0]*scale,py0=cy+rotated[1]*scale;
        if(px0>mx+3&&px0<mx+mw-3&&py0>my+3&&py0<my+mh-3){int px=(int)Math.round(px0),py=(int)Math.round(py0);g.fill(px-2,py,px+3,py+1,0xffe0c17e);g.fill(px,py-2,px+1,py+3,0xffe0c17e);}
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mouseX,int mouseY){
        g.fill(l,t,l+w,t+h,0xff3b4038);g.fill(l+3,t+3,l+w-3,t+h-3,SCREEN);g.renderOutline(l+4,t+4,w-8,h-8,LINE);
        for(int y=t+5;y<t+h-4;y+=3)g.fill(l+5,y,l+w-5,y+1,SCAN);
        var state=AstroNetwork.client();String mode=state.automatic()?"GUIDE":state.enabled()?"CRUISE":Math.abs(state.speed())>=.5?"BRAKING":"HOLD";
        text(g,"NAV / "+(group.isEmpty()?"SOL":SolarNavigationHud.title(group).toUpperCase(Locale.ROOT)),l+8,t+9,w-85,HOT);
        text(g,mode,l+w-73,t+9,65,0xffe0c17e);
        chart(g);
        int x=wide?mx+mw+8:mx,max=wide?120:mw;
        var body=PlanetSurfaces.named(selected);double gravity=body==null?1:body.gravity;
        String atmosphere=body==null?"Breathable":body.environment;
        String destination=SolarNavigationHud.title(selected)+" / "+SolarNavigationHud.distance(gap());
        text(g,destination,x,infoY,max,HOT);
        text(g,"Gravity "+String.format(Locale.ROOT,"%.4g",gravity)+"g",x,infoY+11,max,TEXT);
        text(g,atmosphere,x,infoY+22,max,TEXT);
        String targetId=AstroFlight.BODIES.get(Math.max(0,Math.min(AstroFlight.BODIES.size()-1,state.target())));
        if(wide){text(g,solid()?gap()<=NavigationSpace.entry(selected)?"ENTRY READY":"APPROACH REQUIRED":"ENTRY RESTRICTED",x,infoY+33,max,HOT);text(g,"TARGET: "+SolarNavigationHud.title(targetId),x,infoY+48,max,TEXT);text(g,"SPD "+SolarNavigationHud.speed(state.speed()),x,infoY+59,max,TEXT);}
        text(g,confirm>=0?"Confirm selected command.":"Target: "+SolarNavigationHud.title(targetId)+" | "+(solid()?gap()<=NavigationSpace.entry(selected)?"Entry ready":"Approach":"Entry restricted"),l+8,t+h-35,w-16,TEXT);
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y){}
    @Override public boolean mouseClicked(double x,double y,int button){
        if(button==0&&x>=mx&&x<mx+mw&&y>=my&&y<my+mh){String nearest=null;double best=81;
            for(var m:marks.entrySet()){double d=Math.pow(m.getValue()[0]-x,2)+Math.pow(m.getValue()[1]-y,2);if(d<best){nearest=m.getKey();best=d;}}
            if(nearest!=null){select(nearest);return true;}
        }return super.mouseClicked(x,y,button);
    }
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(SpaceKeys.TOGGLE.matches(key,scan)){confirm=-1;click(NavPolicy.CANCEL);return true;}
        return super.keyPressed(key,scan,mods);
    }
    @Override public void render(GuiGraphics g,int x,int y,float partial){renderBackground(g);super.render(g,x,y,partial);renderTooltip(g,x,y);}
    @Override public boolean isPauseScreen(){return false;}
}
