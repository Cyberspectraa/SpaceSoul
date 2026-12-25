package com.cyberspectraa.spacesoul.space;

import net.minecraft.world.phys.Vec3;
import java.util.Locale;

/** Approximate parent-relative Kepler orbits. Synthetic epoch and simplified planes. */
public enum ExtendedBodies {
    PHOBOS(PlanetCatalog.MARS,11.08,9375,0.3187,0.015,1.1,20,0x81766d),
    DEIMOS(PlanetCatalog.MARS,6.2,23458,1.26244,0.0003,1.8,170,0x95897d),
    IO(PlanetCatalog.JUPITER,1821.49,421800,1.762732,0.004,0.1,35,0xc9a94c),
    EUROPA(PlanetCatalog.JUPITER,1560.8,671100,3.525463,0.009,0.5,100,0xc9c2ad),
    GANYMEDE(PlanetCatalog.JUPITER,2631.2,1070400,7.155588,0.001,0.2,220,0x888780),
    CALLISTO(PlanetCatalog.JUPITER,2410.3,1882700,16.69044,0.007,0.3,290,0x645d56),
    TITAN(PlanetCatalog.SATURN,2574.76,1221900,15.945448,0.029,0.3,80,0xc39852),
    ENCELADUS(PlanetCatalog.SATURN,252.1,238400,1.370218,0.005,0.1,240,0xd6e2e7),
    TRITON(PlanetCatalog.NEPTUNE,1352.6,354800,5.8792,0,157.3,135,0xb6aaa9),
    PLUTO(null,1188.3,5906380000.0,90560,0.249,17.16,110,0xb4a49b);
    public final PlanetCatalog parent;
    public final double halfEdge,orbitRadius,period,eccentricity,inclination,phase;
    public final int tint;
    ExtendedBodies(PlanetCatalog parent,double radius,double distance,double period,double e,double inclination,double phase,int tint){
        this.parent=parent;halfEdge=radius*1000;
        // Keep satellite distances large enough to clear the parent cube, including its corners.
        orbitRadius=distance*1000*(parent==null?SolarSystem.PLANET_ORBIT_SCALE:.75);
        this.period=period;eccentricity=e;
        this.inclination=Math.toRadians(inclination+(parent==null?0:parent.tilt*180/Math.PI));
        this.phase=Math.toRadians(phase);this.tint=tint;
    }
    public String id(){return name().toLowerCase(Locale.ROOT);}
    public static ExtendedBodies named(String id){for(var body:values())if(body.id().equals(id))return body;return null;}
    public Vec3 origin(long day,float partial){return parent==null?SolarSystem.sunCenter(day,partial):parent.center(day,partial);}
    public Vec3 center(long day,float partial){
        double m=Math.IEEEremainder(SolarSystem.days(day,partial)*2*Math.PI/period+phase,2*Math.PI),e=m;
        for(int i=0;i<7;i++)e-=(e-eccentricity*Math.sin(e)-m)/(1-eccentricity*Math.cos(e));
        double x=orbitRadius*(Math.cos(e)-eccentricity),z=-orbitRadius*Math.sqrt(1-eccentricity*eccentricity)*Math.sin(e);
        return origin(day,partial).add(x,-z*Math.sin(inclination),z*Math.cos(inclination));
    }
    public SolarSystem.Frame frame(long day,float partial){
        if(parent==null){
            double a=SolarSystem.days(day,partial)*2*Math.PI/-6.387;
            return new SolarSystem.Frame(new Vec3(Math.cos(a),0,-Math.sin(a)),new Vec3(0,1,0),new Vec3(Math.sin(a),0,Math.cos(a)));
        }
        Vec3 x=center(day,partial).subtract(origin(day,partial)).normalize();
        Vec3 normal=new Vec3(0,Math.cos(inclination),Math.sin(inclination));
        Vec3 z=x.cross(normal).normalize();
        return new SolarSystem.Frame(x,z.cross(x).normalize(),z);
    }
}
