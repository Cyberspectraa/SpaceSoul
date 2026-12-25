package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.space.*;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import java.util.*;
import static com.cyberspectraa.spacesoul.client.SpaceVisualMath.*;

/** Original blocky weather meshes, client-only and depth-tested. No vanilla weather particles. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT)
public final class PlanetWeather {
    private static final int MAX=192;
    private static final List<Effect> effects=new ArrayList<>();
    private static ClientLevel lastLevel;
    private static final class Effect{
        final WorldHazards.Event kind;
        final int color,life;
        final double size;
        Vec3 pos,previous,velocity;
        int age;
        Effect(WorldHazards.Event kind,int color,int life,double size,Vec3 pos,Vec3 velocity){
            this.kind=kind;this.color=color;this.life=life;this.size=size;this.pos=pos;previous=pos;this.velocity=velocity;
        }
    }
    private static boolean storm(WorldHazards.Event e){
        return e==WorldHazards.Event.DUST||e==WorldHazards.Event.HAZE||e==WorldHazards.Event.GIANT_STORM;
    }
    private static boolean plume(WorldHazards.Event e){
        return e==WorldHazards.Event.ICE||e==WorldHazards.Event.NITROGEN||e==WorldHazards.Event.VOLCANIC;
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        var mc=Minecraft.getInstance();var level=mc.level;var p=mc.player;
        if(level!=lastLevel){effects.clear();lastLevel=level;}
        if(level==null||p==null||mc.isPaused())return;
        var surface=PlanetSurfaces.of(level.dimension());
        boolean space=SpaceTravel.SPACE.equals(level.dimension());
        if(surface==null&&!space){effects.clear();return;}
        if(space&&AstroNetwork.client().speed()>20000000){effects.clear();return;}
        for(var it=effects.iterator();it.hasNext();){
            var fx=it.next();fx.previous=fx.pos;fx.pos=fx.pos.add(fx.velocity);fx.age++;
            if(fx.age>=fx.life||fx.pos.distanceToSqr(p.position())>75*75){it.remove();continue;}
            if(fx.age%4==0&&!space&&!level.getBlockState(BlockPos.containing(fx.pos)).getCollisionShape(level,BlockPos.containing(fx.pos)).isEmpty())it.remove();
        }
        var weather=WorldHazards.sample(space?"space":surface.id,level.getGameTime(),0);
        var kind=weather.event();
        if(weather.strength()<.005||!space&&!level.canSeeSky(p.blockPosition()))return;
        int cap=switch(mc.options.particles().get()){case MINIMAL->36;case DECREASED->96;default->MAX;};
        int rate=storm(kind)?5:kind==WorldHazards.Event.METHANE?5:plume(kind)?2:1;
        rate=Math.min(rate,cap==36?1:cap==96?3:5);
        var random=p.getRandom();
        double wind=level.getGameTime()*.00055;
        for(int i=0;i<rate&&effects.size()<cap;i++){
            if(random.nextDouble()>weather.strength())continue;
            double x=p.getX()+(random.nextDouble()-.5)*46,z=p.getZ()+(random.nextDouble()-.5)*46;
            double y=p.getY()+(random.nextDouble()-.24)*22;
            double vx=Math.cos(wind),vz=Math.sin(wind);
            double size;int life;Vec3 velocity;
            int color=kind==WorldHazards.Event.GIANT_STORM?surface.skyColor:kind.color;
            switch(kind){
                case DUST,HAZE,GIANT_STORM ->{
                    size=1.4+random.nextDouble()*3.4;life=38+random.nextInt(35);
                    double speed=kind==WorldHazards.Event.HAZE?.13:.38+random.nextDouble()*.30;
                    velocity=new Vec3(vx*speed,.012+random.nextDouble()*.035,vz*speed);
                    color=shade(color,.65+random.nextDouble()*.36);
                }
                case VOLCANIC,ICE,NITROGEN ->{
                    if(!space){
                        int bx=(int)Math.floor(x),bz=(int)Math.floor(z);
                        if(!level.hasChunkAt(new BlockPos(bx,p.getBlockY(),bz)))continue;
                        y=level.getHeight(Heightmap.Types.MOTION_BLOCKING,bx,bz)+.15;
                        if(Math.abs(y-p.getY())>30)continue;
                    }
                    size=.6+random.nextDouble()*1.5;life=60+random.nextInt(35);
                    velocity=new Vec3(vx*.055,.15+random.nextDouble()*.14,vz*.055);
                }
                case METHANE ->{
                    y=p.getY()+5+random.nextDouble()*15;size=.40+random.nextDouble()*.45;life=36+random.nextInt(20);
                    velocity=new Vec3(vx*.13,-.42,vz*.13);
                }
                case IMPACTS ->{
                    y=p.getY()+9+random.nextDouble()*17;size=.36+random.nextDouble()*.50;life=22+random.nextInt(16);
                    velocity=new Vec3(vx*.8,-.42,vz*.8);
                }
                case SOLAR ->{
                    size=.40+random.nextDouble()*.8;life=30+random.nextInt(25);
                    velocity=new Vec3(vx*.55,.07,vz*.55);
                }
                case FROST ->{
                    size=.18+random.nextDouble()*.32;life=45+random.nextInt(35);
                    velocity=new Vec3(vx*.10,-.04,vz*.10);
                }
                default ->{continue;}
            }
            Vec3 start=new Vec3(x,y,z);
            if(!space&&(!level.hasChunkAt(BlockPos.containing(start))||!level.canSeeSky(BlockPos.containing(start))))continue;
            effects.add(new Effect(kind,color,life,size,start,velocity));
        }
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES||effects.isEmpty())return;
        var mc=Minecraft.getInstance();
        if(mc.level==null||mc.level!=lastLevel||e.getCamera().getFluidInCamera()!=FogType.NONE)return;
        var camera=e.getCamera();Vec3 eye=camera.getPosition();
        var surface=PlanetSurfaces.of(mc.level.dimension());
        boolean space=SpaceTravel.SPACE.equals(mc.level.dimension());
        if(surface==null&&!space)return;
        var weather=WorldHazards.sample(space?"space":surface.id,mc.level.getGameTime(),e.getPartialTick());
        if(weather.strength()<.001)return;
        if(!space&&mc.player!=null&&!mc.level.canSeeSky(mc.player.blockPosition()))return;
        Vector3f rr=new Vector3f(1,0,0).rotate(camera.rotation()),uu=new Vector3f(0,1,0).rotate(camera.rotation());
        Vec3 right=new Vec3(rr.x,rr.y,rr.z),up=new Vec3(uu.x,uu.y,uu.z);
        Matrix4f view=e.getPoseStack().last().pose();
        effects.sort((a,b)->Double.compare(b.pos.distanceToSqr(eye),a.pos.distanceToSqr(eye)));
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.setShaderColor(1,1,1,1);
        BufferBuilder buffer=Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        int count=0;
        try{
            for(Effect fx:effects){
                if(fx.kind!=weather.event())continue;
                double t=(fx.age+e.getPartialTick())/fx.life;
                double opacity=weather.strength()*smooth(0,.15,t)*(1-smooth(.65,1,t));
                Vec3 center=fx.previous.lerp(fx.pos,e.getPartialTick()).subtract(eye);
                opacity*=smooth(.7,3,center.length())*(1-smooth(35,70,center.length()));
                if(opacity<.012)continue;
                // Project motion into the billboard plane for aligned streaks.
                double vx=fx.velocity.dot(right),vy=fx.velocity.dot(up),length=Math.hypot(vx,vy);
                Vec3 along=length>.0001?right.scale(vx/length).add(up.scale(vy/length)):up;
                Vec3 across=length>.0001?right.scale(-vy/length).add(up.scale(vx/length)):right;
                double s=fx.size;
                if(storm(fx.kind)){
                    // Three stepped translucent bands, darker center and feathered edges.
                    band(buffer,view,center,along,across,s*1.75,s*.44,fx.color,channel(opacity*43));
                    band(buffer,view,center,along,across,s*1.25,s*.26,shade(fx.color,.82),channel(opacity*78));
                    band(buffer,view,center.add(along.scale(s*.42)),along,across,s*.85,s*.10,mix(fx.color,0xeed3b4,.22),channel(opacity*85));
                }else if(plume(fx.kind)){
                    double spread=s*(.35+t*.8);
                    for(int i=0;i<3;i++){
                        Vec3 q=center.add(new Vec3((i-1)*spread*.27,i*spread*.42,0));
                        band(buffer,view,q,right,up,spread*(.52+i*.19),spread*.44,mix(fx.color,0xf2f2e9,i*.14),channel(opacity*(120-i*21)));
                    }
                }else if(fx.kind==WorldHazards.Event.METHANE){
                    band(buffer,view,center,along,across,s*1.15,s*.075,0xb9a270,channel(opacity*165));
                    band(buffer,view,center.add(along.scale(s*.82)),along,across,s*.18,s*.13,0xd3c4a3,channel(opacity*130));
                }else if(fx.kind==WorldHazards.Event.IMPACTS||fx.kind==WorldHazards.Event.SOLAR){
                    int bright=fx.kind==WorldHazards.Event.SOLAR?0xffdca1:0xf7b974;
                    band(buffer,view,center.subtract(along.scale(s*1.3)),along,across,s*1.8,s*.12,shade(bright,.64),channel(opacity*105));
                    band(buffer,view,center.subtract(along.scale(s*.45)),along,across,s*.9,s*.16,bright,channel(opacity*190));
                    band(buffer,view,center,along,across,s*.25,s*.20,0xffeed3,channel(opacity*230));
                }else{
                    band(buffer,view,center,right,up,s*.13,s*.58,0xd1e4e8,channel(opacity*180));
                    band(buffer,view,center,right,up,s*.58,s*.13,0xb8cdd7,channel(opacity*155));
                }
                count++;
            }
            if(count>0)BufferUploader.drawWithShader(buffer.end());else buffer.end().release();
        }finally{
            RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1,1,1,1);
        }
    }
    private static void band(BufferBuilder b,Matrix4f view,Vec3 center,Vec3 x,Vec3 y,double w,double h,int color,int alpha){
        Vec3 u=x.scale(w),v=y.scale(h);
        vertex(b,view,center.subtract(u).subtract(v),color,alpha);
        vertex(b,view,center.add(u).subtract(v),color,alpha);
        vertex(b,view,center.add(u).add(v),color,alpha);
        vertex(b,view,center.subtract(u).add(v),color,alpha);
    }
    private static void vertex(BufferBuilder b,Matrix4f view,Vec3 p,int c,int a){
        b.vertex(view,(float)p.x,(float)p.y,(float)p.z).color((c>>16)&255,(c>>8)&255,c&255,a).endVertex();
    }
}
