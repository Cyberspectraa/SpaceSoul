package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.space.SpaceTravel;
import com.cyberspectraa.spacesoul.space.SolarSystem;
import com.cyberspectraa.spacesoul.space.PlanetSurfaces;
import com.cyberspectraa.spacesoul.space.WorldHazards;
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
            var surface=PlanetSurfaces.of(level.dimension());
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
                if(surface.haze>0)drawHaze(view,surface,WorldHazards.active(surface.id,level.getGameTime()));
                if(surface.atmosphereOnly())AtmosphereClouds.render(view,surface,camera.getPosition(),level.getGameTime(),partialTick);
            }else {
                SpaceSkyRenderer.render(view,projection);
                var sample=AstroNetwork.sample(level.getDayTime(),partialTick);
                Vec3 observer=camera.getPosition().add(sample.offset());
                CelestialRenderer.space(view,observer,sample.day(),sample.partial(),ticks+partialTick);
                AsteroidRenderer.render(view,observer,sample.day(),sample.partial(),AstroNetwork.client().speed());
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

    private static void drawHaze(Matrix4f view,PlanetSurfaces surface,WorldHazards.Event weather){
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b=Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        int grid=12;
        for(int f=0;f<6;f++)for(int y=0;y<grid;y++)for(int x=0;x<grid;x++){
            double step=2.0/grid,u=-1+x*step,v=-1+y*step;
            hazeVertex(b,view,face(f,u,v).normalize(),surface,weather);
            hazeVertex(b,view,face(f,u+step,v).normalize(),surface,weather);
            hazeVertex(b,view,face(f,u+step,v+step).normalize(),surface,weather);
            hazeVertex(b,view,face(f,u,v+step).normalize(),surface,weather);
        }
        BufferUploader.drawWithShader(b.end());RenderSystem.disableBlend();
    }
    private static void hazeVertex(BufferBuilder b,Matrix4f view,Vec3 p,PlanetSurfaces surface,WorldHazards.Event weather){
        double horizon=Math.exp(-Math.abs(p.y)*4);
        int c=mix(surface.skyColor,0xe9bd98,horizon*.35);
        boolean storm=weather==WorldHazards.Event.DUST||weather==WorldHazards.Event.GIANT_STORM||weather==WorldHazards.Event.HAZE;
        if(storm)c=mix(c,weather==WorldHazards.Event.GIANT_STORM?surface.skyColor:weather.color,.38);
        int a=channel(255*Math.min(1,surface.haze*(.72+.45*horizon)+(storm?.27:0)));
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
            for(var surface:PlanetSurfaces.values())event.register(new ResourceLocation(SpaceSoul.MOD_ID,surface.id),new SpaceDimensionEffects());
            event.register(new ResourceLocation("minecraft", "overworld"), new EarthSkyEffects());
        }
    }

    @Mod.EventBusSubscriber(modid = SpaceSoul.MOD_ID, value = Dist.CLIENT)
    public static final class Fog {
        private static boolean inSpace(Camera camera) {
            var level = Minecraft.getInstance().level;
            return level != null && SpaceTravel.SPACE.equals(level.dimension())
                    && camera.getFluidInCamera() == FogType.NONE;
        }

        @SubscribeEvent
        public static void color(ViewportEvent.ComputeFogColor event) {
            var level=Minecraft.getInstance().level;
            var surface=level==null?null:PlanetSurfaces.of(level.dimension());
            if(surface!=null&&surface.haze>0&&event.getCamera().getFluidInCamera()==FogType.NONE){var weather=WorldHazards.active(surface.id,level.getGameTime());int c=weather==WorldHazards.Event.NONE?surface.skyColor:mix(surface.skyColor,weather.color,.45);event.setRed(((c>>16)&255)/255f);event.setGreen(((c>>8)&255)/255f);event.setBlue((c&255)/255f);return;}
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
                var weather=WorldHazards.active(surface.id,level.getGameTime());
                if(surface.atmosphereOnly()||weather==WorldHazards.Event.DUST||weather==WorldHazards.Event.HAZE||weather==WorldHazards.Event.METHANE){
                    if(event.getMode()==net.minecraft.client.renderer.FogRenderer.FogMode.FOG_TERRAIN){
                        float far=surface.atmosphereOnly()?Math.max(18,Math.min(130,(float)event.getCamera().getPosition().y*.45f)):weather==WorldHazards.Event.DUST?27:45;
                        event.setNearPlaneDistance(3f);event.setFarPlaneDistance(far);event.setCanceled(true);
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
