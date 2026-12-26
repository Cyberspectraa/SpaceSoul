package com.cyberspectraa.spacesoul.mixin;
import com.cyberspectraa.spacesoul.space.EntityGravity;
import net.minecraft.world.entity.projectile.ThrownExperienceBottle;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ThrownExperienceBottle.class)
abstract class ExperienceBottleGravity {
    @Inject(method="getGravity",at=@At("RETURN"),cancellable=true)
    private void spacesoul$gravity(CallbackInfoReturnable<Float> result){
        result.setReturnValue((float)(result.getReturnValue()*EntityGravity.factor(((Entity)(Object)this).level())));
    }
}
