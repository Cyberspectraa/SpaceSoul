package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.*;
import com.cyberspectraa.spacesoul.space.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.Locale;

/** Top-down ecliptic navigation: linear local view or explicitly logarithmic overview. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class SolarNavigationHud {
    private static final int[] COLORS={0x79baff,0xd5d9df,0xffcf65,0xb8a99d,0xf3d7a0,0xd77c55,0xd9b69d,0xe0cca1,0x91dce0,0x7f9de9};
    private SolarNavigationHud(){}
    @SubscribeEvent public static void register(RegisterGuiOverlaysEvent e){
        e.registerAboveAll("solar_navigation",(gui,g,partial,w,h)->render(g,partial,w,h));
    }
    private static void render(GuiGraphics g,float partial,int width,int height){
        Minecraft mc=Minecraft.getInstance();
        if(mc.player==null||mc.level==null||mc.options.hideGui||!SpaceTravel.SPACE.equals(mc.level.dimension())||AstroControls.mapMode==2)return;
        var state=AstroNetwork.client();
        int target=Math.max(0,Math.min(AstroFlight.BODIES.size()-1,state.target()));
        int gear=Math.max(0,Math.min(AstroFlight.SPEEDS.length-1,state.gear()));
        var sample=AstroNetwork.sample(mc.level.getDayTime(),partial);
        Vec3 pos=mc.player.position().add(sample.offset());
        long day=sample.day();partial=sample.partial();
        String id=AstroFlight.BODIES.get(target);
        Vec3 center=SolarSystem.bodyCenter(id,day,partial);
        double dist=AstroFlight.surfaceDistance(id,pos,day,partial);
        int w=Math.min(156,width-16),x=width-w-8,y=8;
        if(w<100||height<155)return;
        int top=y+17,mh=82,cx=x+w/2,cy=top+mh/2;
        g.fill(x,y,x+w,top+mh+62,0xd0111724);
        g.fill(x,y,x+w,y+1,0xff577b9f);
        boolean local=AstroControls.mapMode==0;
        text(g,local?"LOCAL NAVIGATION":"SOLAR SYSTEM / LOG",x+5,y+5,0xffb8d7f1);
        g.fill(x+4,top,x+w-4,top+mh,0xff080d17);
        g.fill(cx,top,cx+1,top+mh,0xff263244);
        g.fill(x+4,cy,x+w-4,cy+1,0xff263244);
        Vec3 origin=local?pos:SolarSystem.sunCenter(day,partial);
        double range=local?Math.max(1000000,Math.hypot(center.x-pos.x,center.z-pos.z)*1.23):5.3e11;
        double radius=Math.min((w-14)/2.0,(mh-10)/2.0);
        for(int i=0;i<AstroFlight.BODIES.size();i++){
            String body=AstroFlight.BODIES.get(i);
            Vec3 p=SolarSystem.bodyCenter(body,day,partial).subtract(origin);
            int[] q=project(p,range,radius,cx,cy,local);
            if(q==null)continue;
            int color=0xff000000|COLORS[i];
            if(i==target){g.fill(q[0]-3,q[1]-3,q[0]+4,q[1]+4,0xfff5f5f5);g.fill(q[0]-2,q[1]-2,q[0]+3,q[1]+3,0xff080d17);}
            g.fill(q[0]-1,q[1]-1,q[0]+2,q[1]+2,color);
            if(local||i==target||body.equals("sun")){
                String label=body.equals("mercury")?"Me":body.equals("mars")?"Ma":body.equals("moon")?"Mo":body.substring(0,1).toUpperCase(Locale.ROOT);
                text(g,label,Math.min(x+w-13,q[0]+4),Math.max(top,q[1]-5),color);
            }
        }
        int[] you=project(pos.subtract(origin),range,radius,cx,cy,local);
        if(you!=null){
            g.fill(you[0]-2,you[1]-1,you[0]+3,you[1]+2,0xff69ffb4);
            g.fill(you[0]-1,you[1]-2,you[0]+2,you[1]+3,0xff69ffb4);
            double yaw=Math.toRadians(mc.player.getYRot());
            int fx=you[0]+(int)Math.round(-Math.sin(yaw)*5),fz=you[1]+(int)Math.round(Math.cos(yaw)*5);
            g.fill(fx-1,fz-1,fx+2,fz+2,0xffffffff);
        }
        int base=top+mh+5;
        String name=id.substring(0,1).toUpperCase(Locale.ROOT)+id.substring(1);
        text(g,name+"  |  "+distance(dist),x+5,base,0xff000000|COLORS[target]);
        Vec3 direction=center.subtract(pos);
        double yaw=Math.toDegrees(Math.atan2(-direction.x,direction.z));
        double delta=net.minecraft.util.Mth.wrapDegrees(yaw-mc.player.getYRot());
        double pitch=-Math.toDegrees(Math.atan2(direction.y,Math.hypot(direction.x,direction.z)));
        text(g,String.format(Locale.ROOT,"Turn %s %.0f / %s %.0f",delta<0?"L":"R",Math.abs(delta),pitch<mc.player.getXRot()?"up":"down",Math.abs(pitch-mc.player.getXRot())),x+5,base+11,0xffc3cbd6);
        text(g,"Speed: "+speed(state.speed()),x+5,base+22,0xffb8d7f1);
        text(g,(state.automatic()?"GUIDED":state.enabled()?"COSMIC ON":"LOCAL")+" | "+speed(AstroFlight.SPEEDS[gear]),x+5,base+33,state.enabled()?0xff75efc0:0xffa9b3c2);
        text(g,"G guide  L land  N target",x+5,base+44,0xff8492a7);
        text(g,"V manual  [ ] gear  M map",x+5,base+54,0xff8492a7);
    }
    private static int[] project(Vec3 v,double range,double radius,int cx,int cy,boolean local){
        double d=Math.hypot(v.x,v.z);
        if(local&&d>range)return null;
        double scale=local?radius/range:d==0?0:radius*Math.log1p(d/1e8)/Math.log1p(range/1e8)/d;
        if(!local&&d>range)scale=radius/d;
        return new int[]{cx+(int)Math.round(v.x*scale),cy+(int)Math.round(v.z*scale)};
    }
    private static String distance(double m){
        if(m>=SolarSystem.MAP_AU_METRES*.5)return String.format(Locale.ROOT,"%.3f sAU",m/SolarSystem.MAP_AU_METRES);
        if(m>=1000)return String.format(Locale.ROOT,"%,.0f km",m/1000);
        return String.format(Locale.ROOT,"%.0f m",m);
    }
    private static String speed(double m){
        if(m>=299792458)return String.format(Locale.ROOT,"%.1fc",m/299792458);
        if(m>=1000)return String.format(Locale.ROOT,"%,.0f km/s",m/1000);
        return String.format(Locale.ROOT,"%.0f m/s",m);
    }
    private static void text(GuiGraphics g,String s,int x,int y,int color){
        g.drawString(Minecraft.getInstance().font,s,x,y,color,false);
    }
}
