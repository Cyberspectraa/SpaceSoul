package com.cyberspectraa.spacesoul.space;
import net.minecraft.world.level.Level;
public final class EntityGravity {
    public static double factor(Level level){
        if(SpaceTravel.SPACE.equals(level.dimension()))return 0;
        var surface=PlanetSurfaces.of(level.dimension());
        return surface==null?1:surface.gravity;
    }
    private EntityGravity(){}
}
