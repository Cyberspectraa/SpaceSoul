package com.cyberspectraa.spacesoul.item;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import java.util.List;
/** Legacy registry entry retained for inventories and old saves. */
public final class OxygenCanister extends Item{
    public OxygenCanister(Properties p){super(p);}
    @Override public void appendHoverText(ItemStack stack,Level level,List<Component> tooltip,TooltipFlag flag){
        tooltip.add(Component.literal("Retired: craft an Atmosphere Disc instead."));
    }
}
