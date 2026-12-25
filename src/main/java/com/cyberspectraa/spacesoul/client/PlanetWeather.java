package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.space.*;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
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
import net.minecraft.resources.ResourceLocation;
import java.util.*;
import static com.cyberspectraa.spacesoul.client.SpaceVisualMath.*;

/** Original blocky weather meshes, client-only and depth-tested. No vanilla weather particles. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT)
public final class PlanetWeather {
    private static final int MAX=192;
    private static final ResourceLocation TEXTURE=new ResourceLocation(SpaceSoul.MOD_ID,"textures/effect/weather.png");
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
                    size=.8+random.nextDouble()*2.4;life=55+random.nextInt(35);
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
                    size=.45+random.nextDouble()*1.1;life=60+random.nextInt(35);
                    velocity=new Vec3(vx*.055,.15+random.nextDouble()*.14,vz*.055);
                }
                case METHANE ->{
                    y=p.getY()+5+random.nextDouble()*15;size=.28+random.nextDouble()*.35;life=36+random.nextInt(20);
                    velocity=new Vec3(vx*.13,-.42,vz*.13);
                }
                case IMPACTS ->{
                    y=p.getY()+9+random.nextDouble()*17;size=.36+random.nextDouble()*.50;life=22+random.nextInt(16);
                    velocity=new Vec3(vx*.8,-.42,vz*.8);
                }
                case SOLAR ->{
                    size=.14+random.nextDouble()*.28;life=25+random.nextInt(25);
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
        Matrix4f view=e.getPoseStack().last().pose();
        effects.sort((a,b)->Double.compare(b.pos.distanceToSqr(eye),a.pos.distanceToSqr(eye)));
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0,TEXTURE);
        RenderSystem.setShaderColor(1,1,1,1);
        BufferBuilder buffer=Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
        try{
            for(Effect fx:effects){
                if(fx.kind!=weather.event())continue;
                double t=(fx.age+e.getPartialTick())/fx.life;
                double opacity=weather.strength()*smooth(0,.15,t)*(1-smooth(.65,1,t));
                Vec3 center=fx.previous.lerp(fx.pos,e.getPartialTick()).subtract(eye);
                double distance=center.length(),size=fx.size;
                // Fade out large shapes before their edges intersect the near plane.
                opacity*=smooth(Math.max(.5,size*.8),Math.max(2,size*2.8),distance)*(1-smooth(32,65,distance));
                if(!space){
                    double far=RenderSystem.getShaderFogEnd();
                    if(far>1&&far<65)opacity*=1-smooth(far*.60,far,distance);
                }
                if(storm(fx.kind))opacity*=1-smooth(13,38,distance);
                if(opacity<.008)continue;
                // World-aligned basis: only velocity determines orientation, never camera yaw/pitch.
                Vec3 axis=fx.velocity.normalize();
                if(axis.lengthSqr()<.5)axis=new Vec3(0,1,0);
                Vec3 reference=Math.abs(axis.y)>.90?new Vec3(1,0,0):new Vec3(0,1,0);
                Vec3 side=axis.cross(reference).normalize(),vertical=side.cross(axis).normalize();
                Vec3 eyeDirection=center.normalize();
                if(storm(fx.kind)){
                    // Soft, anisotropic dust volume approximation. End cap fills the view along the wind.
                    volume(buffer,view,center,axis,side,vertical,size*2.25,size*.90,size*.48,fx.color,opacity*.30,0,eyeDirection);
                    volume(buffer,view,center.subtract(axis.scale(size*.55)).add(vertical.scale(size*.12)),
                            axis,side,vertical,size*1.2,size*.62,size*.31,mix(fx.color,0xe7c2a0,.12),opacity*.19,0,eyeDirection);
                }else if(plume(fx.kind)){
                    double spread=size*(.55+t*1.35);
                    volume(buffer,view,center,axis,side,vertical,spread*1.5,spread*.75,spread*.75,
                            mix(fx.color,0xdedbd2,t*.28),opacity*.57,1,eyeDirection);
                }else if(fx.kind==WorldHazards.Event.METHANE){
                    volume(buffer,view,center,axis,side,vertical,size*1.25,.035,.035,0xc3ad82,opacity*.78,2,eyeDirection);
                }else if(fx.kind==WorldHazards.Event.IMPACTS){
                    volume(buffer,view,center.subtract(axis.scale(size)),axis,side,vertical,size*2.1,size*.10,size*.10,
                            0xffbc7b,opacity*.85,2,eyeDirection);
                    volume(buffer,view,center,axis,side,vertical,size*.18,size*.18,size*.18,0xffeed6,opacity*.9,3,eyeDirection);
                }else if(fx.kind==WorldHazards.Event.SOLAR){
                    // A sparse, restrained stylized glint, not literal visible radiation.
                    volume(buffer,view,center,axis,side,vertical,size*.9,size*.12,size*.12,0xffcb8a,opacity*.40,2,eyeDirection);
                }else{
                    volume(buffer,view,center,axis,side,vertical,size*.45,size*.45,size*.45,0xc5dce5,opacity*.76,3,eyeDirection);
                }
            }
            var rendered=buffer.endOrDiscardIfEmpty();
            if(rendered!=null)BufferUploader.drawWithShader(rendered);
        }finally{
            RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1,1,1,1);
        }
    }
    /**
     * Three intersecting textured sections approximate a soft volume. Squared view weights
     * sum to one; the geometry is fixed, so viewing along an axis never flips a streak.
     */
    private static void volume(BufferBuilder b,Matrix4f view,Vec3 center,Vec3 a,Vec3 u,Vec3 v,
                               double length,double width,double height,int color,double alpha,int tile,Vec3 eye){
        double wa=eye.dot(a),wu=eye.dot(u),wv=eye.dot(v);
        section(b,view,center,a,u,length,width,color,alpha*wv*wv,tile);
        section(b,view,center,a,v,length,height,color,alpha*wu*wu,tile);
        // End cap remains round/compact, not a stretched streak when viewed head-on.
        section(b,view,center,u,v,width,height,color,alpha*wa*wa,tile==2?3:tile);
    }
    private static void section(BufferBuilder b,Matrix4f view,Vec3 center,Vec3 x,Vec3 y,double w,double h,int color,double opacity,int tile){
        int alpha=channel(opacity*255);
        if(alpha==0)return;
        Vec3 u=x.scale(w),v=y.scale(h);
        // 4 tiles of 32x32 with a transparent border, half-texel inset to prevent bleed.
        float left=(tile*32+.5f)/128f,right=(tile*32+31.5f)/128f,top=.5f/32f,bottom=31.5f/32f;
        vertex(b,view,center.subtract(u).subtract(v),left,bottom,color,alpha);
        vertex(b,view,center.add(u).subtract(v),right,bottom,color,alpha);
        vertex(b,view,center.add(u).add(v),right,top,color,alpha);
        vertex(b,view,center.subtract(u).add(v),left,top,color,alpha);
    }
    private static void vertex(BufferBuilder b,Matrix4f view,Vec3 p,float u,float v,int c,int a){
        b.vertex(view,(float)p.x,(float)p.y,(float)p.z).uv(u,v).color((c>>16)&255,(c>>8)&255,c&255,a).endVertex();
    }
}
