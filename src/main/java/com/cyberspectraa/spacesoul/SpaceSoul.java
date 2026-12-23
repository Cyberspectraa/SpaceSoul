package com.cyberspectraa.spacesoul;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import com.cyberspectraa.spacesoul.item.SoulItems;

@Mod(SpaceSoul.MOD_ID)
public final class SpaceSoul {
    public static final String MOD_ID = "spacesoul";
    public SpaceSoul(){ SoulItems.ITEMS.register(FMLJavaModLoadingContext.get().getModEventBus()); }
}
