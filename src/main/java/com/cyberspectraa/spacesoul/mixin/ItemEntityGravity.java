package com.cyberspectraa.spacesoul.mixin;
import com.cyberspectraa.spacesoul.space.EntityGravity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
@Mixin(ItemEntity.class)
abstract class ItemEntityGravity {
    @ModifyConstant(method="tick",constant=@Constant(doubleValue = 0.04D))
    private double spacesoul$gravity(double original){
        return (double)(original*EntityGravity.factor(((Entity)(Object)this).level()));
    }
}
