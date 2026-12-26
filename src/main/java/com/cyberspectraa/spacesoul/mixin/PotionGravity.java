package com.cyberspectraa.spacesoul.mixin;
import com.cyberspectraa.spacesoul.space.EntityGravity;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
@Mixin(ThrownPotion.class)
abstract class PotionGravity {
    @ModifyConstant(method="getGravity",constant=@Constant(floatValue = 0.05F))
    private float spacesoul$gravity(float original){
        return (float)(original*EntityGravity.factor(((Entity)(Object)this).level()));
    }
}
