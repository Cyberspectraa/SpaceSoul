package com.cyberspectraa.spacesoul.mixin;
import com.cyberspectraa.spacesoul.space.EntityGravity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Group;
@Mixin(ItemEntity.class)
abstract class ItemEntityGravity {
    @Group(name="gravity",min=1,max=1)
    @ModifyConstant(method="tick",constant=@Constant(doubleValue=0.04D),require=0)
    private double spacesoul$gravity0(double original){return original*EntityGravity.factor(((Entity)(Object)this).level());}
    @Group(name="gravity",min=1,max=1)
    @ModifyConstant(method="tick",constant=@Constant(doubleValue=-0.04D),require=0)
    private double spacesoul$gravity1(double original){return original*EntityGravity.factor(((Entity)(Object)this).level());}

}
