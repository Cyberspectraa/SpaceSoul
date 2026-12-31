package com.cyberspectraa.spacesoul.mixin;
import com.cyberspectraa.spacesoul.ship.ShipPicking;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import java.util.function.Predicate;
/** Keep empty corners of a spacecraft's broadphase box from consuming block clicks. */
@Mixin(GameRenderer.class)
public abstract class ShipSelection {
    @Redirect(method="pick",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/projectile/ProjectileUtil;getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;"),require=0)
    private EntityHitResult spacesoul$select(Entity viewer,Vec3 start,Vec3 end,AABB query,Predicate<Entity> filter,double max){
        return ShipPicking.pick(viewer,start,end,query,filter,max);
    }
}
