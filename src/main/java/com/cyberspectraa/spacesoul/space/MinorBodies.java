package com.cyberspectraa.spacesoul.space;
import net.minecraft.world.phys.Vec3;
import java.util.Locale;
/** Fictional small bodies, metre-sized nuclei and compressed Kepler-style orbits. */
public enum MinorBodies {
    CARBON("Carbon asteroid",14,2.35,.08,1315,.60,.06,0x716965),
    METAL("Metal asteroid",18,2.78,.10,1693,2.45,.10,0x9a9286),
    ICE("Ice asteroid",12,3.17,.07,2060,4.80,.13,0xa3c4d0),
    COMET("Comet Ember",8,5.1,.78,4207,1.2,.35,0xc0d5d8),
    BELT("Asteroid Belt",110,2.65,.02,1576,3.65,.01,0x999087);
    public final String title;
    public final int half,tint;
    public final double au,eccentricity,period,phase,tilt;
    MinorBodies(String title,int half,double au,double eccentricity,double period,double phase,double tilt,int tint){
        this.title=title;this.half=half;this.au=au;this.eccentricity=eccentricity;this.period=period;this.phase=phase;this.tilt=tilt;this.tint=tint;
    }
    public String id(){return "minor_"+name().toLowerCase(Locale.ROOT);}
    public boolean mineable(){return this!=COMET;}
    public static MinorBodies named(String id){for(var b:values())if(b.id().equals(id))return b;return null;}
    public Vec3 center(long day,float partial){
        if(this==BELT)return AsteroidBelt.center(BeltLayout.LEGACY,day,partial);
        double mean=Math.IEEEremainder(SolarSystem.days(day,partial)/period*2*Math.PI+phase,2*Math.PI);
        double e=mean;for(int i=0;i<12;i++)e-=(e-eccentricity*Math.sin(e)-mean)/(1-eccentricity*Math.cos(e));
        double a=au*PlanetCatalog.AU_METRES*SolarSystem.PLANET_ORBIT_SCALE;
        double x=a*(Math.cos(e)-eccentricity),z=a*Math.sqrt(1-eccentricity*eccentricity)*Math.sin(e);
        return SolarSystem.sunCenter(day,partial).add(x,z*Math.sin(tilt),z*Math.cos(tilt));
    }
    public static SolarSystem.Frame frame(){return new SolarSystem.Frame(new Vec3(1,0,0),new Vec3(0,1,0),new Vec3(0,0,1));}
}
