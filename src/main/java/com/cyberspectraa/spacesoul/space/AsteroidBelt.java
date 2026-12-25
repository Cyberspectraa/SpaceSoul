package com.cyberspectraa.spacesoul.space;
import net.minecraft.world.phys.Vec3;
/** Stable annulus at 2.1–3.3 scaled AU around the Sun, not one orbiting object. */
public final class AsteroidBelt {
    public static final double INNER=2.1*PlanetCatalog.AU_METRES*SolarSystem.PLANET_ORBIT_SCALE;
    public static final double OUTER=3.3*PlanetCatalog.AU_METRES*SolarSystem.PLANET_ORBIT_SCALE;
    public static final double HEIGHT=1.5e9;
    public static boolean contains(Vec3 pos,long day,float partial){
        Vec3 p=pos.subtract(SolarSystem.sunCenter(day,partial));
        return BeltLayout.contains(p.x,p.y,p.z,INNER,OUTER,HEIGHT);
    }
    public static int cell(Vec3 pos,long day,float partial){
        Vec3 p=pos.subtract(SolarSystem.sunCenter(day,partial));return BeltLayout.cell(p.x,p.z,INNER,OUTER);
    }
    public static Vec3 center(int cell,long day,float partial){
        double r=BeltLayout.radius(cell,INNER,OUTER),a=BeltLayout.angle(cell);
        return SolarSystem.sunCenter(day,partial).add(Math.cos(a)*r,0,Math.sin(a)*r);
    }
    public static Vec3 nearest(Vec3 pos,long day,float partial){return center(cell(pos,day,partial),day,partial);}
    public static double distance(Vec3 pos,long day,float partial){
        Vec3 q=pos.subtract(SolarSystem.sunCenter(day,partial));double r=Math.hypot(q.x,q.z);
        return Math.hypot(Math.max(0,Math.max(INNER-r,r-OUTER)),Math.max(0,Math.abs(q.y)-HEIGHT));
    }
    public static int encounter(Vec3 start,Vec3 step,long day){
        Vec3 q=start.subtract(SolarSystem.sunCenter(day,0));
        double t=BeltLayout.entry(q.x,q.y,q.z,step.x,step.y,step.z,INNER,OUTER,HEIGHT);
        return t<0?-1:cell(start.add(step.scale(t)),day,0);
    }
    private AsteroidBelt(){}
}
