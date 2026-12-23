package com.cyberspectraa.spacesoul.space;

import net.minecraft.world.phys.Vec3;

/** Earth-following inertial frame. Local block coordinates remain near the origin on entry. */
public final class EarthPlanet {
    // Entry at (0,128,0) is outside even the rotating cube's corner radius.
    public static final Vec3 CENTER = new Vec3(0,128,12000000);
    public static final double HALF_EDGE = SolarSystem.EARTH_DIAMETER_KM*SolarSystem.BLOCKS_PER_KM/2;
    public static final double LANDING_MARGIN=100000;
    private EarthPlanet(){}

    public static boolean isInLandingZone(Vec3 position,long dayTime){
        Vec3 local=SolarSystem.earthFrame(dayTime,0).toLocal(position.subtract(CENTER));
        double limit=HALF_EDGE+LANDING_MARGIN;
        return Math.max(Math.abs(local.x),Math.max(Math.abs(local.y),Math.abs(local.z)))<=limit;
    }
}
