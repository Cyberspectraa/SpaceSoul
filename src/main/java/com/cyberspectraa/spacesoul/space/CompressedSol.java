package com.cyberspectraa.spacesoul.space;
import com.cyberspectraa.spacesoul.SpaceSoul;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
/** The opt-in physical Sol test dimension; old space remains unchanged. */
public final class CompressedSol {
    public static final ResourceKey<Level> DIMENSION=ResourceKey.create(Registries.DIMENSION,new ResourceLocation(SpaceSoul.MOD_ID,"sol_test"));
    public static boolean is(Level level){return level!=null&&DIMENSION.equals(level.dimension());}
    public static boolean physical(Level level){return is(level)||DeepSpace.is(level);}
    public static boolean vacuum(Level level){return level!=null&&(physical(level)||SpaceTravel.SPACE.equals(level.dimension()));}
    public static Vec3 vec(CompressedSolLayout.Point p){return new Vec3(p.x(),p.y(),p.z());}
    public static CompressedSolLayout.Point point(Vec3 v){return new CompressedSolLayout.Point(v.x,v.y,v.z);}
    public static Vec3 center(String id){return vec(CompressedSolLayout.body(id).center());}
    public static double half(String id){return CompressedSolLayout.body(id).half();}
    public static double gap(String id,Vec3 pos){return CompressedSolLayout.gap(CompressedSolLayout.body(id),point(pos));}
    public static boolean clear(Vec3 from,Vec3 to){return CompressedSolLayout.clear(point(from),point(to));}
    private CompressedSol(){}
}
