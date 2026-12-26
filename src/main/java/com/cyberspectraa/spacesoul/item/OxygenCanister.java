package com.cyberspectraa.spacesoul.item;
import com.cyberspectraa.spacesoul.space.LifeSupport;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import java.util.List;

public final class OxygenCanister extends Item {
    public OxygenCanister(Properties properties){super(properties);}
    private static boolean filled(ItemStack stack){return stack.hasTag()&&stack.getTag().getBoolean("filled");}
    @Override public boolean isFoil(ItemStack stack){return filled(stack);}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        ItemStack stack=player.getItemInHand(hand);
        if(player instanceof ServerPlayer p){
            if(LifeSupport.breathable(p)){
                stack.getOrCreateTag().putBoolean("filled",true);
                p.displayClientMessage(Component.literal("Oxygen canister filled."),true);
            }else if(filled(stack)&&LifeSupport.refill(p)){
                stack.getOrCreateTag().putBoolean("filled",false);
                p.displayClientMessage(Component.literal("Oxygen reserve replenished."),true);
            }else{
                p.displayClientMessage(Component.literal(filled(stack)?"Oxygen reserve already full.":"Empty canister. Refill in breathable air."),true);
                return InteractionResultHolder.fail(stack);
            }
            player.getCooldowns().addCooldown(this,12);
        }
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
    }
    @Override public void appendHoverText(ItemStack stack,Level level,List<Component> tooltip,TooltipFlag flag){
        tooltip.add(Component.literal(filled(stack)?"Filled | Restores up to 25% oxygen":"Empty | Use on Earth to fill"));
        tooltip.add(Component.literal("Reusable; right-click to use."));
    }
}
