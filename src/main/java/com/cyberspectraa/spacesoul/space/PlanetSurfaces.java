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
    MARS("mars",.38,0xb47c63,.52f,"Thin hostile atmosphere");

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
    public String title(){return id.substring(0,1).toUpperCase(Locale.ROOT)+id.substring(1);}
    public double half(){return this==MOON?SolarSystem.MOON_HALF_EDGE:PlanetCatalog.valueOf(name()).halfEdge;}
    public SolarSystem.Frame frame(long day,float partial){return this==MOON?SolarSystem.moonFrame(day,partial):PlanetCatalog.valueOf(name()).frame(day,partial);}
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
