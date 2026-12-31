package com.cyberspectraa.spacesoul.mixin;
import com.cyberspectraa.spacesoul.ship.KestrelEntity;
import com.cyberspectraa.spacesoul.ship.ShipCameraPolicy;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
/** Enlarge vanilla's existing collision-clipped third-person camera boom only when seated.
 * First person, ordinary player views and vanilla wall clipping remain unchanged. */
@Mixin(Camera.class)
public abstract class ShipCamera {
    @Shadow private Entity entity;
    @ModifyArg(method="setup",at=@At(value="INVOKE",target="Lnet/minecraft/client/Camera;getMaxZoom(D)D"),index=0)
    private double spacesoul$shipZoom(double original){
        if(entity!=null&&entity.getVehicle() instanceof KestrelEntity ship&&ship.modern())
            return Math.max(original,ShipCameraPolicy.distance(ship.swift()));
        return original;
    }
}
