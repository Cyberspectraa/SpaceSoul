package com.cyberspectraa.spacesoul.space;

import net.minecraft.world.phys.Vec3;

/** Double-precision astronomical metres; local space uses one block per metre. */
public final class SolarSystem {
    public static final double EARTH_DIAMETER_KM=12742.0;
    public static final double MOON_DIAMETER_KM=3474.8;
    public static final double SUN_DIAMETER_KM=1391400.0;
    public static final double BLOCKS_PER_KM=1000.0;
    public static final double MOON_HALF_EDGE=MOON_DIAMETER_KM*BLOCKS_PER_KM/2;
    public static final double SUN_HALF_EDGE=SUN_DIAMETER_KM*BLOCKS_PER_KM/2;
    public static final double EARTH_YEAR_DAYS=365.25636;
    public static final double EARTH_SIDEREAL_DAY=23.9345/24.0;
    public static final double LUNAR_ORBIT_DAYS=27.321661;
    public static final double EARTH_AXIS_TILT=Math.toRadians(23.44);
    public static final double LUNAR_INCLINATION=Math.toRadians(5.145);
    // Deliberate artistic override, applied only to the surface sky.
    // Gameplay compression applies to orbital distances only, never body dimensions.
    public static final double PLANET_ORBIT_SCALE=.1;
    public static final double MOON_ORBIT_SCALE=.25;
    public static final double SUN_SKY_MAGNIFICATION=1.0;
    public static final double MOON_SKY_MAGNIFICATION=1.8;
    private static final double TAU=2*Math.PI;
    private SolarSystem(){}

    public static double days(long ticks,float partial){return (ticks+(double)partial)/24000.0;}

    private static Vec3 ellipse(double days,double period,double a,double eccentricity,double phase,double tilt){
        double mean=Math.IEEEremainder(days/period*TAU+phase,TAU);
        double e=mean;
        for(int i=0;i<7;i++)e-=(e-eccentricity*Math.sin(e)-mean)/(1-eccentricity*Math.cos(e));
        double x=a*(Math.cos(e)-eccentricity), z=-a*Math.sqrt(1-eccentricity*eccentricity)*Math.sin(e);
        return new Vec3(x,-z*Math.sin(tilt),z*Math.cos(tilt));
    }

    /** Absolute heliocentric position, with the Sun at the origin. */
    public static Vec3 earthHeliocentric(long ticks,float partial){
        return PlanetCatalog.EARTH.heliocentric(days(ticks,partial));
    }

    /** Translate the inertial model into the Earth-following Minecraft frame. */
    public static Vec3 sunCenter(long ticks,float partial){
        return EarthPlanet.CENTER.subtract(earthHeliocentric(ticks,partial));
    }

    public static Vec3 moonCenter(long ticks,float partial){
        return EarthPlanet.CENTER.add(ellipse(days(ticks,partial),LUNAR_ORBIT_DAYS,
                384400*BLOCKS_PER_KM*MOON_ORBIT_SCALE,.0549,initialMoonLongitude(),LUNAR_INCLINATION));
    }

    private static double initialMoonLongitude(){
        // Deliberately start with a waxing/waning gibbous-like geometry, not
        // a live lunar ephemeris. Day-zero midnight can be tested immediately.
        Vec3 earth=PlanetCatalog.EARTH.heliocentric(0);
        return Math.atan2(-earth.z,earth.x)+.60;
    }

    public static Vec3 sunDirection(long ticks,float partial){
        return sunCenter(ticks,partial).subtract(EarthPlanet.CENTER).normalize();
    }

    public static double earthSpin(long ticks,float partial){
        // Reference equatorial meridian faces the Sun at noon near the epoch.
        Vec3 noonSun=PlanetCatalog.EARTH.heliocentric(.25).scale(-1);
        double noonSpin=Math.atan2(noonSun.y*Math.sin(EARTH_AXIS_TILT)-noonSun.z*Math.cos(EARTH_AXIS_TILT),noonSun.x);
        return Math.IEEEremainder(TAU*(days(ticks,partial)-.25)/EARTH_SIDEREAL_DAY+noonSpin,TAU);
    }

    public record Frame(Vec3 x,Vec3 y,Vec3 z) {
        public Vec3 toSpace(Vec3 p){return x.scale(p.x).add(y.scale(p.y)).add(z.scale(p.z));}
        public Vec3 toLocal(Vec3 p){return new Vec3(x.dot(p),y.dot(p),z.dot(p));}
    }

    public static Frame earthFrame(long ticks,float partial){
        double a=earthSpin(ticks,partial), ca=Math.cos(a),sa=Math.sin(a);
        double ct=Math.cos(EARTH_AXIS_TILT),st=Math.sin(EARTH_AXIS_TILT);
        return new Frame(new Vec3(ca,sa*st,-sa*ct),new Vec3(0,ct,st),new Vec3(sa,-ca*st,ca*ct));
    }

    public static Frame moonFrame(long ticks,float partial){
        Vec3 outward=moonCenter(ticks,partial).subtract(EarthPlanet.CENTER).normalize();
        Vec3 normal=new Vec3(0,Math.cos(LUNAR_INCLINATION),Math.sin(LUNAR_INCLINATION));
        Vec3 side=outward.cross(normal).normalize();
        return new Frame(outward,side.cross(outward).normalize(),side);
    }

    /** Flat Overworld approximates a reference equatorial meridian on the +X face. */
    public static Vec3 surfaceObserver(long ticks,float partial){
        return EarthPlanet.CENTER.add(earthFrame(ticks,partial).x().scale(EarthPlanet.HALF_EDGE));
    }

    public static Vec3 surfaceDirection(Vec3 p,long ticks,float partial){
        Vec3 q=earthFrame(ticks,partial).toLocal(p);
        return new Vec3(-q.z,q.x,-q.y);
    }

    public static Vec3 bodyCenter(String body,long ticks,float partial){
        if(body.equals("sun"))return sunCenter(ticks,partial);
        if(body.equals("moon"))return moonCenter(ticks,partial);
        MinorBodies minor=MinorBodies.named(body);if(minor!=null)return minor.center(ticks,partial);
        ExtendedBodies extra=ExtendedBodies.named(body);
        if(extra!=null)return extra.center(ticks,partial);
        return PlanetCatalog.valueOf(body.toUpperCase(java.util.Locale.ROOT)).center(ticks,partial);
    }

    public static double half(String body){
        if(body.equals("earth"))return EarthPlanet.HALF_EDGE;
        if(body.equals("moon"))return MOON_HALF_EDGE;
        if(body.equals("sun"))return SUN_HALF_EDGE;
        MinorBodies minor=MinorBodies.named(body);if(minor!=null)return minor.half;
        ExtendedBodies extra=ExtendedBodies.named(body);
        return extra!=null?extra.halfEdge:PlanetCatalog.valueOf(body.toUpperCase(java.util.Locale.ROOT)).halfEdge;
    }
    public static Frame frame(String body,long day,float partial){
        if(body.equals("earth"))return earthFrame(day,partial);
        if(body.equals("moon"))return moonFrame(day,partial);
        if(MinorBodies.named(body)!=null)return MinorBodies.frame();
        if(body.equals("sun"))return new Frame(new Vec3(1,0,0),new Vec3(0,1,0),new Vec3(0,0,1));
        ExtendedBodies extra=ExtendedBodies.named(body);
        return extra!=null?extra.frame(day,partial):PlanetCatalog.valueOf(body.toUpperCase(java.util.Locale.ROOT)).frame(day,partial);
    }
    public static double moonIlluminatedFraction(long ticks,float partial){
        Vec3 moon=moonCenter(ticks,partial);
        Vec3 toSun=sunCenter(ticks,partial).subtract(moon).normalize();
        Vec3 toEarth=EarthPlanet.CENTER.subtract(moon).normalize();
        return (1+toSun.dot(toEarth))*.5;
    }

    public static Vec3 surfaceSun(long ticks,float partial){
        return surfaceDirection(sunCenter(ticks,partial).subtract(surfaceObserver(ticks,partial)),ticks,partial).normalize();
    }
}
