package com.cyberspectraa.spacesoul.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.Random;

import static com.cyberspectraa.spacesoul.client.SpaceVisualMath.*;

/** Camera-centred, stationary sky dome, cached on GPU once. No external textures. */
final class SpaceSkyRenderer {
    private static final int GRID = 64;
    private static final double RADIUS = 32.0;
    private static final Vec3 GALACTIC_NORMAL = new Vec3(.28, .83, .48).normalize();
    private static VertexBuffer sky;
    private static VertexBuffer stars;

    private SpaceSkyRenderer() {}

    static void render(Matrix4f view, Matrix4f projection) {
        if (sky == null) build();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferUploader.reset();
        sky.bind();
        sky.drawWithShader(view, projection, GameRenderer.getPositionColorShader());
        stars.bind();
        stars.drawWithShader(view, projection, GameRenderer.getPositionColorShader());
        VertexBuffer.unbind();
        BufferUploader.reset();
    }

    static void renderStars(Matrix4f view, Matrix4f projection) {
        if (sky == null) build();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferUploader.reset();
        stars.bind();
        stars.drawWithShader(view, projection, GameRenderer.getPositionColorShader());
        VertexBuffer.unbind();
        BufferUploader.reset();
    }

    private static void build() {
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int face = 0; face < 6; face++) {
            for (int row = 0; row < GRID; row++) for (int col = 0; col < GRID; col++) {
                double u = -1 + 2.0 * col / GRID, v = -1 + 2.0 * row / GRID, step = 2.0 / GRID;
                skyVertex(buffer, face(face, u, v).normalize());
                skyVertex(buffer, face(face, u + step, v).normalize());
                skyVertex(buffer, face(face, u + step, v + step).normalize());
                skyVertex(buffer, face(face, u, v + step).normalize());
            }
        }
        sky = new VertexBuffer(VertexBuffer.Usage.STATIC);
        sky.bind();
        sky.upload(buffer.end());
        VertexBuffer.unbind();

        Random rng = new Random(0x5350414345534F55L);
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < 7800; i++) {
            double y = rng.nextDouble()*2-1;
            double az = rng.nextDouble()*Math.PI*2;
            double xz = Math.sqrt(1-y*y);
            Vec3 dir = new Vec3(Math.cos(az)*xz, y, Math.sin(az)*xz);
            double band = Math.exp(-Math.pow(dir.dot(GALACTIC_NORMAL)*5, 2));
            if (i >= 4200 && rng.nextDouble() > band) continue;
            double brightness = Math.pow(rng.nextDouble(), 2.4);
            double size = .009 + brightness * .055 + (i % 113 == 0 ? .04 : 0);
            int tint = switch (rng.nextInt(8)) {
                case 0 -> 0xa5c8ff;
                case 1 -> 0xffd3ac;
                case 2 -> 0xd5e3ff;
                default -> 0xf6f7ff;
            };
            star(buffer, dir, size, shade(tint, .28 + .72 * brightness));
        }
        stars = new VertexBuffer(VertexBuffer.Usage.STATIC);
        stars.bind();
        stars.upload(buffer.end());
        VertexBuffer.unbind();
        BufferUploader.reset();
    }

    private static void skyVertex(BufferBuilder buffer, Vec3 p) {
        double latitude = p.dot(GALACTIC_NORMAL);
        double band = Math.exp(-latitude*latitude*27);
        double dust = fractal(p, 9, 153);
        double structure = smooth(.25, .78, dust);
        double lane = 1 - .62 * Math.exp(-Math.pow((latitude + (field(p, 8, 3)-.5)*.12)*35, 2));
        double glow = band * lane * (.12 + .88*structure);
        double nebula = smooth(.52, .79, fractal(p, 4, 17))*band;
        int color = rgb(1 + glow*23 + nebula*31, 2 + glow*28 + nebula*9, 5 + glow*49 + nebula*42);
        put(buffer, p.scale(RADIUS), color);
    }

    private static void star(BufferBuilder buffer, Vec3 dir, double size, int color) {
        Vec3 center = dir.scale(RADIUS-2);
        Vec3 up = Math.abs(dir.y) > .95 ? new Vec3(1,0,0) : new Vec3(0,1,0);
        Vec3 right = dir.cross(up).normalize().scale(size);
        Vec3 top = right.cross(dir).normalize().scale(size);
        put(buffer, center.subtract(right).subtract(top), color);
        put(buffer, center.add(right).subtract(top), color);
        put(buffer, center.add(right).add(top), color);
        put(buffer, center.subtract(right).add(top), color);
    }

    private static void put(BufferBuilder b, Vec3 p, int color) {
        b.vertex(p.x, p.y, p.z).color((color >> 16)&255, (color >> 8)&255, color&255, 255).endVertex();
    }
}
