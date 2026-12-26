package com.cyberspectraa.spacesoul.mixin;
import com.cyberspectraa.spacesoul.space.EntityGravity;
import net.minecraft.world.entity.projectile.ThrownExperienceBottle;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
@Mixin(ThrownExperienceBottle.class)
abstract class ExperienceBottleGravity {
    @ModifyConstant(method="getGravity",constant=@Constant(floatValue = 0.07F))
    private float spacesoul$gravity(float original){
        return (float)(original*EntityGravity.factor(((Entity)(Object)this).level()));
    }
}
