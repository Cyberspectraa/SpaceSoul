package com.cyberspectraa.spacesoul.space;

import net.minecraft.world.phys.Vec3;

/** Earth-centred prototype. Size and distance ratios use a single test-scale conversion. */
public final class SolarSystem {
    public static final double EARTH_DIAMETER_KM = 12742.0;
    public static final double MOON_DIAMETER_KM = 3474.8;
    public static final double SUN_DIAMETER_KM = 1391400.0;
    public static final double MOON_DISTANCE_KM = 384400.0;
    public static final double SUN_DISTANCE_KM = 149597870.7;
    public static final double BLOCKS_PER_KM = 2 * EarthPlanet.HALF_EDGE / EARTH_DIAMETER_KM;
    public static final double MOON_HALF_EDGE = MOON_DIAMETER_KM * BLOCKS_PER_KM / 2;
    public static final double SUN_HALF_EDGE = SUN_DIAMETER_KM * BLOCKS_PER_KM / 2;
    public static final double LUNAR_PHASE_DAYS = 29.53059;
    public static final Vec3 SUN_DIRECTION = new Vec3(-.54,.62,-.57).normalize();
    public static final Vec3 ORBIT_TANGENT = new Vec3(0,1,0).cross(SUN_DIRECTION).normalize();
    public static final Vec3 ORBIT_NORMAL = SUN_DIRECTION.cross(ORBIT_TANGENT).normalize();

    private SolarSystem() {}

    public static Vec3 sunCenter() {
        return EarthPlanet.CENTER.add(SUN_DIRECTION.scale(SUN_DISTANCE_KM * BLOCKS_PER_KM));
    }

    public static Vec3 moonCenter(long dayTime, float partialTick) {
        // Fixed solar reference: synodic rather than sidereal period, with a
        // circular inclined orbit. One Minecraft day represents one Earth day.
        double day = (dayTime + (double)partialTick) / 24000.0;
        double angle = 2*Math.PI*((day/LUNAR_PHASE_DAYS + .27)%1);
        double inclination = Math.toRadians(5.145);
        Vec3 direction = SUN_DIRECTION.scale(Math.cos(angle))
                .add(ORBIT_TANGENT.scale(Math.sin(angle)*Math.cos(inclination)))
                .add(ORBIT_NORMAL.scale(Math.sin(angle)*Math.sin(inclination)));
        return EarthPlanet.CENTER.add(direction.scale(MOON_DISTANCE_KM * BLOCKS_PER_KM));
    }
}
