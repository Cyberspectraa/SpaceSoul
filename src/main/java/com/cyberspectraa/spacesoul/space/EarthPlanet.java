package com.cyberspectraa.spacesoul.space;

import net.minecraft.world.phys.Vec3;

/** Shared server/client prototype planet geometry; not the final astronomical scale. */
public final class EarthPlanet {
    public static final Vec3 CENTER = new Vec3(0.0, 128.0, 192.0);
    public static final double HALF_EDGE = 64.0;
    public static final double LANDING_MARGIN = 6.0;

    private EarthPlanet() {}

    public static boolean isInLandingZone(Vec3 position) {
        Vec3 relative = position.subtract(CENTER);
        double limit = HALF_EDGE + LANDING_MARGIN;
        return Math.abs(relative.x) <= limit
                && Math.abs(relative.y) <= limit
                && Math.abs(relative.z) <= limit;
    }
}
