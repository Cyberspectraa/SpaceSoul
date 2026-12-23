package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.space.SpaceTravel;
import com.cyberspectraa.spacesoul.space.SolarSystem;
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
            SpaceSkyRenderer.render(view, projection);
            if(SpaceTravel.MOON.equals(level.dimension())){
                var frame=SolarSystem.moonFrame(level.getDayTime(),partialTick);
                Vec3 up=frame.x().scale(-1),east=frame.z(),south=east.cross(up).normalize();
                Matrix4f local=new Matrix4f().m00((float)east.x).m10((float)east.y).m20((float)east.z)
                    .m01((float)up.x).m11((float)up.y).m21((float)up.z)
                    .m02((float)south.x).m12((float)south.y).m22((float)south.z);
                Vec3 observer=SolarSystem.moonCenter(level.getDayTime(),partialTick).add(up.scale(SolarSystem.MOON_HALF_EDGE-1));
                CelestialRenderer.space(new Matrix4f(view).mul(local),observer,level.getDayTime(),partialTick,ticks+partialTick);
            }else {
                var sample=AstroNetwork.sample(level.getDayTime(),partialTick);
                CelestialRenderer.space(view,camera.getPosition().add(sample.offset()),sample.day(),sample.partial(),ticks+partialTick);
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
            event.register(new ResourceLocation(SpaceSoul.MOD_ID, "moon"), new SpaceDimensionEffects());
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
            if (!inSpace(event.getCamera())) return;
            event.setRed(0);
            event.setGreen(0);
            event.setBlue(0);
        }

        @SubscribeEvent
        public static void distance(ViewportEvent.RenderFog event) {
            if (!inSpace(event.getCamera())) return;
            event.setNearPlaneDistance(10000f);
            event.setFarPlaneDistance(20000f);
            event.setCanceled(true);
        }
    }
}
