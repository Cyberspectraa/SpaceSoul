package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.space.SpaceTravel;
import com.cyberspectraa.spacesoul.space.SolarSystem;
import com.cyberspectraa.spacesoul.space.PlanetSurfaces;
import com.cyberspectraa.spacesoul.space.WorldHazards;
import com.cyberspectraa.spacesoul.space.InteriorProfile;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.GameRenderer;
import static com.cyberspectraa.spacesoul.client.SpaceVisualMath.*;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/** Replaces vanilla sky and weather exclusively for the space dimension. */
public final class SpaceDimensionEffects extends DimensionSpecialEffects {
    public SpaceDimensionEffects() {
        super(Float.NaN, false, SkyType.NORMAL, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float brightness) {
        return Vec3.ZERO;
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }

    @Override
    public boolean renderSky(ClientLevel level, int ticks, float partialTick, PoseStack poses,
                             Camera camera, Matrix4f projection, boolean foggy, Runnable setupFog) {
        setupFog.run();
        float oldStart = RenderSystem.getShaderFogStart();
        float oldEnd = RenderSystem.getShaderFogEnd();
        try {
            RenderSystem.setShaderFogStart(10000f);
            RenderSystem.setShaderFogEnd(20000f);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.disableBlend();
            Matrix4f view = poses.last().pose();
            CloseBodyRenderer.configure(projection);
            if(com.cyberspectraa.spacesoul.space.DeepSpace.is(level)){SpaceSkyRenderer.render(view,projection);return true;}
            if(com.cyberspectraa.spacesoul.space.CompressedSol.is(level)){
                SpaceSkyRenderer.render(view,projection);
                CelestialRenderer.compressed(view,camera.getPosition());
                return true;
            }
            var surface=PlanetSurfaces.of(level.dimension());
            if(surface!=null&&surface.atmosphereOnly()){
                InteriorRenderer.render(view,surface,camera.getPosition(),level.getGameTime(),partialTick);
                return true;
            }
            if(surface!=null){
                var frame=surface.frame(level.getDayTime(),partialTick);
                Vec3 up=frame.x().scale(-1),east=frame.z(),south=east.cross(up).normalize();
                Matrix4f local=new Matrix4f().m00((float)east.x).m10((float)east.y).m20((float)east.z)
                    .m01((float)up.x).m11((float)up.y).m21((float)up.z)
                    .m02((float)south.x).m12((float)south.y).m22((float)south.z);
                Vec3 observer=surface.observer(level.getDayTime(),partialTick,-1);
                Matrix4f worldView=new Matrix4f(view).mul(local);
                SpaceSkyRenderer.render(worldView,projection);
                CelestialRenderer.space(worldView,observer,level.getDayTime(),partialTick,ticks+partialTick);
                if(surface.haze>0)drawHaze(view,surface,WorldHazards.sample(surface.id,level.getGameTime(),partialTick),level.getGameTime()+partialTick,daylight(surface,level.getDayTime(),partialTick));

            }else {
                var sample=AstroNetwork.sample(level.getDayTime(),partialTick);
                Vec3 observer=camera.getPosition().add(sample.offset());
                // Sun is a traversable space body; giant overlap fallback remains visual only.
                for(var body:PlanetSurfaces.values()){
                    if(!body.atmosphereOnly())continue;
                    Vec3 local=body.frame(sample.day(),sample.partial()).toLocal(observer.subtract(SolarSystem.bodyCenter(body.id,sample.day(),sample.partial())));
                    if(Math.max(Math.abs(local.x),Math.max(Math.abs(local.y),Math.abs(local.z)))<=body.half()){
                        double gap=body.half()-Math.max(Math.abs(local.x),Math.max(Math.abs(local.y),Math.abs(local.z)));
                        // Use astronomical coordinates so travel actually moves through plasma.
                        Vec3 interior=body==PlanetSurfaces.SUN?new Vec3(local.x/100000,320-300*Math.min(1,gap/(body.half()*.16)),local.z/100000):new Vec3(camera.getPosition().x,280,camera.getPosition().z);
                        InteriorRenderer.render(view,body,interior,level.getGameTime(),partialTick);
                        return true;
                    }
                }
                SpaceSkyRenderer.render(view,projection);
                CelestialRenderer.space(view,observer,sample.day(),sample.partial(),ticks+partialTick);
            }
        } finally {
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            RenderSystem.setShaderFogStart(oldStart);
            RenderSystem.setShaderFogEnd(oldEnd);
        }
        return true;
    }

    private static double daylight(PlanetSurfaces surface,long day,float partial){
        Vec3 light=SolarSystem.sunCenter(day,partial).subtract(SolarSystem.bodyCenter(surface.id,day,partial)).normalize();
        return smooth(-.22,.18,surface.up(day,partial).dot(light));
    }
    private static void drawHaze(Matrix4f view,PlanetSurfaces surface,WorldHazards.Weather weather,double time,double daylight){
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b=Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        int grid=12;
        for(int f=0;f<6;f++)for(int y=0;y<grid;y++)for(int x=0;x<grid;x++){
            double step=2.0/grid,u=-1+x*step,v=-1+y*step;
            hazeVertex(b,view,face(f,u,v).normalize(),surface,weather,time,daylight);
            hazeVertex(b,view,face(f,u+step,v).normalize(),surface,weather,time,daylight);
            hazeVertex(b,view,face(f,u+step,v+step).normalize(),surface,weather,time,daylight);
            hazeVertex(b,view,face(f,u,v+step).normalize(),surface,weather,time,daylight);
        }
        BufferUploader.drawWithShader(b.end());RenderSystem.disableBlend();
    }
    private static void hazeVertex(BufferBuilder b,Matrix4f view,Vec3 p,PlanetSurfaces surface,WorldHazards.Weather weather,double time,double daylight){
        double horizon=Math.exp(-Math.abs(p.y)*4);
        int c=shade(mix(surface.skyColor,0xe9bd98,horizon*.35),.19+.81*daylight);
        var kind=weather.event();
        boolean storm=kind==WorldHazards.Event.DUST||kind==WorldHazards.Event.GIANT_STORM||kind==WorldHazards.Event.HAZE||kind==WorldHazards.Event.METHANE;
        double intensity=storm?weather.strength():0;
        double bands=field(new Vec3(p.x+time*.0015,p.y*5,p.z),3,928+surface.ordinal());
        c=mix(c,shade(kind.color,.23+.55*daylight),intensity*(.24+.48*bands));
        if(surface==PlanetSurfaces.VENUS){double glow=Math.pow(Math.max(0,Math.sin(time*.022+bands*5)),16)*intensity*.16;c=mix(c,0xe6d6b7,glow);}
        int a=channel(255*Math.min(1,surface.haze*(.72+.45*horizon)+intensity*(.18+.28*bands)));
        Vec3 q=p.scale(32);
        b.vertex(view,(float)q.x,(float)q.y,(float)q.z).color((c>>16)&255,(c>>8)&255,c&255,a).endVertex();
    }

    @Override
    public boolean renderClouds(ClientLevel level, int ticks, float partialTick, PoseStack poses,
                                double x, double y, double z, Matrix4f projection) {
        return true;
    }

    @Override
    public boolean renderSnowAndRain(ClientLevel level, int ticks, float partialTick,
                                    LightTexture light, double x, double y, double z) {
        return true;
    }

    @Override
    public boolean tickRain(ClientLevel level, int ticks, Camera camera) {
        return true;
    }

    @Mod.EventBusSubscriber(modid = SpaceSoul.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        @SubscribeEvent
        public static void register(RegisterDimensionSpecialEffectsEvent event) {
            event.register(new ResourceLocation(SpaceSoul.MOD_ID, "space"), new SpaceDimensionEffects());
            event.register(new ResourceLocation(SpaceSoul.MOD_ID,"sol_test"),new SpaceDimensionEffects());
            event.register(new ResourceLocation(SpaceSoul.MOD_ID,"deep_space"),new SpaceDimensionEffects());
            for(var surface:PlanetSurfaces.values())event.register(new ResourceLocation(SpaceSoul.MOD_ID,surface.id),new SpaceDimensionEffects());
            event.register(new ResourceLocation("minecraft", "overworld"), new EarthSkyEffects());
        }
    }

    @Mod.EventBusSubscriber(modid = SpaceSoul.MOD_ID, value = Dist.CLIENT)
    public static final class Fog {
        private static boolean inSpace(Camera camera) {
            var level = Minecraft.getInstance().level;
            return com.cyberspectraa.spacesoul.space.CompressedSol.vacuum(level)
                    && camera.getFluidInCamera() == FogType.NONE;
        }

        @SubscribeEvent
        public static void color(ViewportEvent.ComputeFogColor event) {
            var level=Minecraft.getInstance().level;
            var surface=level==null?null:PlanetSurfaces.of(level.dimension());
            if(surface!=null&&surface.haze>0&&event.getCamera().getFluidInCamera()==FogType.NONE){var weather=WorldHazards.sample(surface.id,level.getGameTime(),0);int base=surface.atmosphereOnly()?InteriorProfile.color(surface.id,event.getCamera().getPosition().y):shade(surface.skyColor,.19+.81*daylight(surface,level.getDayTime(),0));int c=mix(base,weather.event()==WorldHazards.Event.GIANT_STORM?shade(base,.62):weather.event().color,.30*weather.strength());event.setRed(((c>>16)&255)/255f);event.setGreen(((c>>8)&255)/255f);event.setBlue((c&255)/255f);return;}
            if (!inSpace(event.getCamera())) return;
            event.setRed(0);
            event.setGreen(0);
            event.setBlue(0);
        }

        @SubscribeEvent
        public static void distance(ViewportEvent.RenderFog event) {
            var level=Minecraft.getInstance().level;
            var surface=level==null?null:PlanetSurfaces.of(level.dimension());
            if(surface!=null&&event.getCamera().getFluidInCamera()==FogType.NONE){
                var weather=WorldHazards.sample(surface.id,level.getGameTime(),0);
                var kind=weather.event();
                double strength=weather.strength();
                if(surface.atmosphereOnly()||surface.haze>.2f){
                    if(event.getMode()==net.minecraft.client.renderer.FogRenderer.FogMode.FOG_TERRAIN){
                        float clear=surface.atmosphereOnly()?Math.max(18,Math.min(130,(float)event.getCamera().getPosition().y*.45f)):Math.min(event.getFarPlaneDistance(),surface==PlanetSurfaces.VENUS?64:surface==PlanetSurfaces.TITAN?100:240);
                        float storm=kind==WorldHazards.Event.DUST?24:kind==WorldHazards.Event.GIANT_STORM?20:42;
                        if(kind!=WorldHazards.Event.DUST&&kind!=WorldHazards.Event.HAZE&&kind!=WorldHazards.Event.METHANE&&kind!=WorldHazards.Event.GIANT_STORM)strength=0;
                        float far=(float)(clear+(Math.min(clear,storm)-clear)*strength);
                        float near=surface.atmosphereOnly()?3:(float)(event.getNearPlaneDistance()+(Math.min(3,far*.25)-event.getNearPlaneDistance())*strength);
                        event.setNearPlaneDistance(Math.min(near,far*.8f));event.setFarPlaneDistance(far);event.setCanceled(true);
                    }
                    return;
                }
            }
            if (!inSpace(event.getCamera())) return;
            event.setNearPlaneDistance(10000f);
            event.setFarPlaneDistance(20000f);
            event.setCanceled(true);
        }
    }
}
