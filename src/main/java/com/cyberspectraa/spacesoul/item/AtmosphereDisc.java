package com.cyberspectraa.spacesoul.item;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import java.util.List;
public final class AtmosphereDisc extends Item {
    public AtmosphereDisc(Properties p){super(p);}
    public static boolean equipped(Player player){return AtmosphereEquipment.equipped(player);}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        ItemStack stack=player.getItemInHand(hand);
        if(!level.isClientSide){
            if(player.isShiftKeyDown()&&player instanceof net.minecraft.server.level.ServerPlayer p&&player.getCapability(AtmosphereEquipment.CAP).isPresent()){
                p.openMenu(new net.minecraft.world.SimpleMenuProvider((id,inv,owner)->new AtmosphereMenu(id,inv),Component.literal("Atmosphere")));
                return InteractionResultHolder.success(stack);
            }
            var capability=player.getCapability(AtmosphereEquipment.CAP).resolve();if(capability.isEmpty())return InteractionResultHolder.fail(stack);
            var slot=capability.get();
            if(!slot.getStackInSlot(0).isEmpty()){player.displayClientMessage(Component.literal("Atmosphere slot already occupied."),true);return InteractionResultHolder.fail(stack);}
            slot.setStackInSlot(0,stack.copyWithCount(1));stack.shrink(1);
            if(player instanceof net.minecraft.server.level.ServerPlayer p)AtmosphereEquipment.sync(p,true);
            level.playSound(null,player.getX(),player.getY(),player.getZ(),net.minecraft.sounds.SoundEvents.BEACON_ACTIVATE,net.minecraft.sounds.SoundSource.PLAYERS,.35f,1.6f);
        }
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
    }
    @Override public void appendHoverText(ItemStack stack,Level level,List<Component> tooltip,TooltipFlag flag){
        tooltip.add(Component.literal("Atmosphere Module. Open equipment with the inventory A button or H."));
        tooltip.add(Component.literal("Supplies breathable air and regulates temperature."));
        tooltip.add(Component.literal("Extreme stellar heat can overload the field."));
    }
}
