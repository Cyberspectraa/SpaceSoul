package com.cyberspectraa.spacesoul.client;

import net.minecraft.world.phys.Vec3;

/** Original shared continuous directional fields; consistent across cube seams. */
final class SpaceVisualMath {
    static final Vec3 SUN = com.cyberspectraa.spacesoul.space.SolarSystem.SUN_DIRECTION;
    private SpaceVisualMath() {}

    static double clamp(double n, double min, double max) {
        return Math.max(min, Math.min(max, n));
    }

    static double smooth(double a, double b, double n) {
        double t = clamp((n - a) / (b - a), 0, 1);
        return t * t * (3 - 2 * t);
    }

    static Vec3 face(int face, double u, double v) {
        return switch (face) {
            case 0 -> new Vec3(u, v, -1);
            case 1 -> new Vec3(u, v, 1);
            case 2 -> new Vec3(-1, v, u);
            case 3 -> new Vec3(1, v, u);
            case 4 -> new Vec3(u, -1, v);
            default -> new Vec3(u, 1, v);
        };
    }

    static double field(Vec3 p, double scale, int seed) {
        double x = p.x * scale, y = p.y * scale, z = p.z * scale;
        int ix = (int)Math.floor(x), iy = (int)Math.floor(y), iz = (int)Math.floor(z);
        double fx = smooth(0, 1, x - ix), fy = smooth(0, 1, y - iy), fz = smooth(0, 1, z - iz);
        double result = 0;
        for (int dx = 0; dx <= 1; dx++) for (int dy = 0; dy <= 1; dy++) for (int dz = 0; dz <= 1; dz++) {
            result += hash(ix + dx, iy + dy, iz + dz, seed)
                    * (dx == 0 ? 1 - fx : fx) * (dy == 0 ? 1 - fy : fy) * (dz == 0 ? 1 - fz : fz);
        }
        return result;
    }

    static double fractal(Vec3 p, double scale, int seed) {
        return field(p, scale, seed) * .57 + field(p, scale * 2.1, seed + 13) * .27
                + field(p, scale * 4.3, seed + 37) * .12 + field(p, scale * 9, seed + 73) * .04;
    }

    private static double hash(int x, int y, int z, int seed) {
        long n = x * 73428767L ^ y * 912931L ^ z * 19349663L ^ seed * 83492791L;
        n ^= n >>> 33;
        n *= 0xff51afd7ed558ccdL;
        n ^= n >>> 33;
        n *= 0xc4ceb9fe1a85ec53L;
        n ^= n >>> 33;
        return (n >>> 11) * 0x1.0p-53;
    }

    static int channel(double n) {
        return (int)clamp(Math.round(n), 0, 255);
    }

    static int rgb(double r, double g, double b) {
        return channel(r) << 16 | channel(g) << 8 | channel(b);
    }

    static int mix(int a, int b, double t) {
        t = clamp(t, 0, 1);
        return rgb(((a >> 16) & 255) * (1-t) + ((b >> 16) & 255)*t,
                ((a >> 8) & 255) * (1-t) + ((b >> 8) & 255)*t,
                (a & 255) * (1-t) + (b & 255)*t);
    }

    static int shade(int color, double light) {
        return rgb(((color >> 16) & 255)*light, ((color >> 8) & 255)*light, (color & 255)*light);
    }
}
