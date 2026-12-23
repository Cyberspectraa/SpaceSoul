package com.cyberspectraa.spacesoul.item;

import com.cyberspectraa.spacesoul.SpaceSoul;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.*;
import java.util.List;

@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class SoulItems {
    public static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,SpaceSoul.MOD_ID);
    public static final RegistryObject<Item> SOUL_CORE=ITEMS.register("soul_core",()->new Item(
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)){
        @Override public boolean isFoil(ItemStack stack){return true;}
        @Override public void appendHoverText(ItemStack stack,Level level,List<Component> tooltip,TooltipFlag flag){
            tooltip.add(Component.translatable("item.spacesoul.soul_core.desc").withStyle(ChatFormatting.AQUA));
            tooltip.add(Component.translatable("item.spacesoul.soul_core.controls").withStyle(ChatFormatting.GRAY));
        }
    });
    private SoulItems(){}
    @SubscribeEvent public static void creativeTab(BuildCreativeModeTabContentsEvent event){
        if(event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) event.accept(SOUL_CORE.get());
    }
}
