package com.cyberspectraa.spacesoul.space;

import com.cyberspectraa.spacesoul.SpaceSoul;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import java.util.*;

/** Shared landing, gravity, sky and atmosphere metadata. Existing Moon dimension is preserved. */
public enum PlanetSurfaces {
    MOON("moon",.165,0x000000,0f,"Vacuum"),
    MERCURY("mercury",.38,0x000000,0f,"Vacuum / extreme temperature"),
    VENUS("venus",.904,0xc58a47,.94f,"Dense hostile atmosphere"),
    MARS("mars",.38,0xb47c63,.52f,"Thin hostile atmosphere"),
    PHOBOS("phobos",0.00059,0x0,0f,"Rocky moon"),
    DEIMOS("deimos",0.00025,0x0,0f,"Rocky moon"),
    IO("io",0.183,0x0,0f,"Volcanic moon"),
    EUROPA("europa",0.134,0x0,0f,"Icy moon"),
    GANYMEDE("ganymede",0.146,0x0,0f,"Rock and ice"),
    CALLISTO("callisto",0.126,0x0,0f,"Cratered moon"),
    TITAN("titan",0.138,0xc39852,0.86f,"Dense nitrogen atmosphere"),
    ENCELADUS("enceladus",0.0115,0x0,0f,"Icy moon"),
    TRITON("triton",0.079,0x0,0f,"Frozen nitrogen terrain"),
    PLUTO("pluto",0.063,0x0,0f,"Dwarf planet"),
    JUPITER("jupiter",2.53,0xa78d73,0.97f,"Giant atmosphere"),
    SATURN("saturn",1.07,0xc7b28b,0.96f,"Giant atmosphere"),
    URANUS("uranus",0.89,0x8fbcc2,0.96f,"Giant atmosphere"),
    NEPTUNE("neptune",1.14,0x5279b1,0.97f,"Giant atmosphere"),
    SUN("sun",27.94,0xffb648,1f,"Solar plasma");

    public final String id,environment;
    public final double gravity;
    public final int skyColor;
    public final float haze;
    public final ResourceKey<Level> dimension;
    PlanetSurfaces(String id,double gravity,int skyColor,float haze,String environment){
        this.id=id;this.gravity=gravity;this.skyColor=skyColor;this.haze=haze;this.environment=environment;
        dimension=ResourceKey.create(Registries.DIMENSION,new ResourceLocation(SpaceSoul.MOD_ID,id));
    }
    public static PlanetSurfaces of(ResourceKey<Level> key){
        for(var s:values())if(s.dimension.equals(key))return s;return null;
    }
    public static PlanetSurfaces named(String id){
        for(var s:values())if(s.id.equals(id))return s;return null;
    }
    public boolean atmosphereOnly(){return this==JUPITER||this==SATURN||this==URANUS||this==NEPTUNE||this==SUN;}
    public static boolean atmosphereOnly(String id){var s=named(id);return s!=null&&s.atmosphereOnly();}
    public String title(){return id.substring(0,1).toUpperCase(Locale.ROOT)+id.substring(1);}
    public double half(){return SolarSystem.half(id);}
    public SolarSystem.Frame frame(long day,float partial){return SolarSystem.frame(id,day,partial);}
    public Vec3 up(long day,float partial){return frame(day,partial).x().scale(-1);}
    public Vec3 observer(long day,float partial,double altitude){
        return SolarSystem.bodyCenter(id,day,partial).add(up(day,partial).scale(half()+altitude));
    }
    public Vec3 direction(Vec3 v,long day,float partial){
        var f=frame(day,partial);
        Vec3 up=f.x().scale(-1),east=f.z(),south=east.cross(up).normalize();
        return new Vec3(east.dot(v),up.dot(v),south.dot(v));
    }
}
