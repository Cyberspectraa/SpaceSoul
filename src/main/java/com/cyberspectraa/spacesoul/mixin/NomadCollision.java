package com.cyberspectraa.spacesoul.mixin;
import com.cyberspectraa.spacesoul.ship.NomadInterior;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import java.util.List;

/** Add parked Nomad surfaces to vanilla movement, on both sides. */
@Mixin(Entity.class)
public abstract class NomadCollision {
    @Redirect(method="collide",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/Level;getEntityCollisions(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private List<VoxelShape> spacesoul$parkedHull(Level level,Entity mover,AABB query){
        return NomadInterior.collisions(mover,query,level.getEntityCollisions(mover,query));
    }
}
