package com.cyberspectraa.spacesoul.space;
import net.minecraft.world.phys.Vec3;
/** A sparse encounter region at 2.1–3.3 scaled AU, not a solid ring. */
public final class AsteroidBelt {
    public static final double INNER=2.1*PlanetCatalog.AU_METRES*SolarSystem.PLANET_ORBIT_SCALE;
    public static final double OUTER=3.3*PlanetCatalog.AU_METRES*SolarSystem.PLANET_ORBIT_SCALE;
    public static boolean contains(Vec3 pos,long day,float partial){
        Vec3 p=pos.subtract(SolarSystem.sunCenter(day,partial));
        double r=Math.hypot(p.x,p.z);
        return r>=INNER&&r<=OUTER&&Math.abs(p.y)<1.5e9;
    }
    private AsteroidBelt(){}
}
