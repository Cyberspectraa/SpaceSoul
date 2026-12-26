package com.cyberspectraa.spacesoul.item;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import java.util.List;

/** Low-profile wearable, no armor model or combat protection. */
public final class AtmosphereDisc extends Item {
    public AtmosphereDisc(Properties p){super(p);}
    @Override public EquipmentSlot getEquipmentSlot(ItemStack stack){return EquipmentSlot.CHEST;}
    public static boolean equipped(Player player){return player.getItemBySlot(EquipmentSlot.CHEST).is(SoulItems.ATMOSPHERE_DISC.get());}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        ItemStack stack=player.getItemInHand(hand);
        if(!player.getItemBySlot(EquipmentSlot.CHEST).isEmpty()){
            if(!level.isClientSide)player.displayClientMessage(Component.literal("Clear your chest equipment slot first."),true);
            return InteractionResultHolder.fail(stack);
        }
        if(!level.isClientSide){
            player.setItemSlot(EquipmentSlot.CHEST,stack.copyWithCount(1));
            stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
    }
    @Override public void appendHoverText(ItemStack stack,Level level,List<Component> tooltip,TooltipFlag flag){
        tooltip.add(Component.literal("Wear in the chest slot. Automatically seals hostile air."));
        tooltip.add(Component.literal("Supplies breathable air and regulates temperature."));
        tooltip.add(Component.literal("Extreme stellar heat can overload the field."));
    }
}
