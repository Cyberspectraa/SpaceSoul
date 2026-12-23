package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.space.EarthPlanet;
import com.cyberspectraa.spacesoul.space.SpaceTravel;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid = SpaceSoul.MOD_ID, value = Dist.CLIENT)
public final class EarthRenderer {
    private static final int RESOLUTION = 24;
    private static final Vec3[] NORMALS = {
            new Vec3(0, 0, -1), new Vec3(0, 0, 1),
            new Vec3(-1, 0, 0), new Vec3(1, 0, 0),
            new Vec3(0, -1, 0), new Vec3(0, 1, 0)
    };
    private static final int[][][] COLORS = createColors();

    private EarthRenderer() {}

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !SpaceTravel.SPACE.equals(minecraft.level.dimension())) return;

        Vec3 camera = event.getCamera().getPosition();
        Vec3 relative = EarthPlanet.CENTER.subtract(camera);
        double half = EarthPlanet.HALF_EDGE;
        // Project the same physical position and angular size into a sky-safe
        // depth range so small render-distance settings do not clip the planet.
        double scale = Math.min(1.0, 72.0 / (relative.length() + Math.sqrt(3.0) * half));
        Matrix4f matrix = event.getPoseStack().last().pose();
        float oldFogStart = RenderSystem.getShaderFogStart();
        float oldFogEnd = RenderSystem.getShaderFogEnd();
        RenderSystem.setShaderFogStart(10000.0F);
        RenderSystem.setShaderFogEnd(20000.0F);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int face = 0; face < 6; face++) {
            // Only the outward-facing sides can be seen from the current camera.
            if (NORMALS[face].dot(relative.scale(-1)) <= half) continue;
            for (int row = 0; row < RESOLUTION; row++) {
                for (int col = 0; col < RESOLUTION; col++) {
                    double u0 = -1.0 + 2.0 * col / RESOLUTION;
                    double v0 = -1.0 + 2.0 * row / RESOLUTION;
                    double u1 = -1.0 + 2.0 * (col + 1) / RESOLUTION;
                    double v1 = -1.0 + 2.0 * (row + 1) / RESOLUTION;
                    int rgb = COLORS[face][row][col];
                    vertex(buffer, matrix, relative, facePoint(face, u0, v0), scale, rgb);
                    vertex(buffer, matrix, relative, facePoint(face, u1, v0), scale, rgb);
                    vertex(buffer, matrix, relative, facePoint(face, u1, v1), scale, rgb);
                    vertex(buffer, matrix, relative, facePoint(face, u0, v1), scale, rgb);
                }
            }
        }
        BufferUploader.drawWithShader(buffer.end());
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.setShaderFogStart(oldFogStart);
        RenderSystem.setShaderFogEnd(oldFogEnd);
    }

    private static void vertex(BufferBuilder buffer, Matrix4f matrix, Vec3 center,
                               Vec3 point, double scale, int rgb) {
        Vec3 p = center.add(point.scale(EarthPlanet.HALF_EDGE)).scale(scale);
        buffer.vertex(matrix, (float) p.x, (float) p.y, (float) p.z)
                .color((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, 255).endVertex();
    }

    private static Vec3 facePoint(int face, double u, double v) {
        return switch (face) {
            case 0 -> new Vec3(u, v, -1);
            case 1 -> new Vec3(u, v, 1);
            case 2 -> new Vec3(-1, v, u);
            case 3 -> new Vec3(1, v, u);
            case 4 -> new Vec3(u, -1, v);
            default -> new Vec3(u, 1, v);
        };
    }

    private static int[][][] createColors() {
        int[][][] colors = new int[6][RESOLUTION][RESOLUTION];
        for (int face = 0; face < 6; face++) {
            double shade = switch (face) {
                case 0 -> 0.95; case 1 -> 0.78; case 2 -> 0.75;
                case 3 -> 0.85; case 4 -> 0.64; default -> 1.0;
            };
            for (int row = 0; row < RESOLUTION; row++) {
                for (int col = 0; col < RESOLUTION; col++) {
                    Vec3 p = facePoint(face, -1 + (col + 0.5) * 2 / RESOLUTION,
                            -1 + (row + 0.5) * 2 / RESOLUTION).normalize();
                    // A continuous 3D field makes stylized oceans and continents
                    // across the six faces without external textures.
                    double land = Math.sin(p.x * 6 + p.z * 3) * 0.7
                            + Math.cos(p.z * 8 - p.y * 4) * 0.55
                            + Math.sin(p.y * 11 + p.x * 7) * 0.24
                            + Math.cos(p.x * 27 + p.z * 19 + p.y * 17) * 0.10;
                    int rgb;
                    if (Math.abs(p.y) > 0.87 + 0.04 * Math.sin(p.x * 18 + p.z * 12)) rgb = 0xe3edf5;
                    else if (land > 0.22) rgb = land > 0.75 ? 0x527a39 : 0x619d49;
                    else rgb = land > 0.08 ? 0x438eac : 0x255b9d;
                    colors[face][row][col] = ((int)(((rgb >> 16) & 255) * shade) << 16)
                            | ((int)(((rgb >> 8) & 255) * shade) << 8)
                            | (int)((rgb & 255) * shade);
                }
            }
        }
        return colors;
    }
}
