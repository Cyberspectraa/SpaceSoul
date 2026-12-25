package com.cyberspectraa.spacesoul.item;
import net.minecraft.world.item.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class SkippingRock extends Item {
    public SkippingRock(Properties p){super(p);}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        ItemStack stack=player.getItemInHand(hand);
        if(!level.isClientSide){
            RockProjectile rock=new RockProjectile(level,player);
            rock.setItem(stack);
            rock.shootFromRotation(player,player.getXRot(),player.getYRot(),0,1.8f,.35f);
            level.addFreshEntity(rock);
            level.playSound(null,player.getX(),player.getY(),player.getZ(),SoundEvents.SNOWBALL_THROW,SoundSource.PLAYERS,.45f,.8f);
            if(!player.getAbilities().instabuild)stack.shrink(1);
        }
        player.getCooldowns().addCooldown(this,8);
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
    }
}
