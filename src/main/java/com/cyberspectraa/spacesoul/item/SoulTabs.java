package com.cyberspectraa.spacesoul.item;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.block.LunarBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class SoulTabs {
    public static final DeferredRegister<CreativeModeTab> TABS=DeferredRegister.create(Registries.CREATIVE_MODE_TAB,SpaceSoul.MOD_ID);
    private static boolean construction(String id){
        return id.startsWith("polished_")||id.startsWith("habitat_")||id.equals("lunar_bricks")||id.equals("titanium_block");
    }
    private static boolean ore(String id){return id.endsWith("_ore");}
    public static final RegistryObject<CreativeModeTab> PLANETARY=TABS.register("planetary_blocks",()->CreativeModeTab.builder()
        .title(Component.translatable("tab.spacesoul.planetary_blocks"))
        .icon(()->new ItemStack(LunarBlocks.REGOLITH.get()))
        .displayItems((parameters,output)->LunarBlocks.acceptItems(id->!construction(id)&&!ore(id),output)).build());
    public static final RegistryObject<CreativeModeTab> CONSTRUCTION=TABS.register("construction",()->CreativeModeTab.builder()
        .title(Component.translatable("tab.spacesoul.construction"))
        .icon(()->new ItemStack(LunarBlocks.HABITAT_PANEL.get()))
        .displayItems((parameters,output)->LunarBlocks.acceptItems(SoulTabs::construction,output)).build());
    public static final RegistryObject<CreativeModeTab> EQUIPMENT=TABS.register("equipment",()->CreativeModeTab.builder()
        .title(Component.translatable("tab.spacesoul.equipment"))
        .icon(()->new ItemStack(SoulItems.SOUL_CORE.get()))
        .displayItems((parameters,output)->{
            output.accept(SoulItems.NOMAD.get());
            output.accept(SoulItems.WAYFARER.get());
            output.accept(SoulItems.KESTREL.get());
            output.accept(SoulItems.SOUL_CORE.get());
            output.accept(SoulItems.ATMOSPHERE_DISC.get());
            output.accept(SoulItems.ROCK.get());
            output.accept(SoulItems.RAW_ILMENITE.get());
            output.accept(SoulItems.TITANIUM_INGOT.get());
            LunarBlocks.acceptItems(SoulTabs::ore,output);
        }).build());
    private SoulTabs(){}
}
