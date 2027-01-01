package com.cyberspectraa.spacesoul;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import com.cyberspectraa.spacesoul.item.SoulItems;
import com.cyberspectraa.spacesoul.block.LunarBlocks;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;

@Mod(SpaceSoul.MOD_ID)
public final class SpaceSoul {
    public static final String MOD_ID = "spacesoul";
    public SpaceSoul(){ com.cyberspectraa.spacesoul.item.SurfaceStones.init(); LunarBlocks.BLOCKS.register(FMLJavaModLoadingContext.get().getModEventBus()); SoulItems.ITEMS.register(FMLJavaModLoadingContext.get().getModEventBus()); com.cyberspectraa.spacesoul.item.SoulTabs.TABS.register(FMLJavaModLoadingContext.get().getModEventBus()); com.cyberspectraa.spacesoul.item.SoulEntities.TYPES.register(FMLJavaModLoadingContext.get().getModEventBus()); com.cyberspectraa.spacesoul.worldgen.SoulDensity.TYPES.register(FMLJavaModLoadingContext.get().getModEventBus()); com.cyberspectraa.spacesoul.item.AtmosphereMenu.TYPES.register(FMLJavaModLoadingContext.get().getModEventBus()); com.cyberspectraa.spacesoul.ship.NavigationMenu.TYPES.register(FMLJavaModLoadingContext.get().getModEventBus()); AstroNetwork.register(); }
}
