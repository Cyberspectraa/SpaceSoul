package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.item.AtmosphereMenu;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT)
public final class AtmosphereClient {
    @SubscribeEvent public static void inventory(ScreenEvent.Init.Post e){
        if(e.getScreen() instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen&&(screen instanceof InventoryScreen||screen instanceof net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen))e.addListener(Button.builder(Component.literal("Atmosphere"),b->AstroNetwork.openAtmosphere()).bounds(screen.getGuiLeft()+77,Math.max(0,screen.getGuiTop()-20),91,18).build());
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){AstroNetwork.clearSuits();AtmosphereLayer.clear();}
    @Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
    public static final class Setup {
        @SubscribeEvent public static void setup(FMLClientSetupEvent e){e.enqueueWork(()->MenuScreens.register(AtmosphereMenu.TYPE.get(),AtmosphereScreen::new));}
        @SubscribeEvent public static void layers(EntityRenderersEvent.AddLayers e){
            for(String skin:e.getSkins()){
                net.minecraft.client.renderer.entity.player.PlayerRenderer renderer=e.getSkin(skin);
                if(renderer!=null)renderer.addLayer(new AtmosphereLayer(renderer,"slim".equals(skin)));
            }
        }
        @SubscribeEvent public static void reload(RegisterClientReloadListenersEvent e){e.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener)manager->AtmosphereLayer.clear());}
    }
}
