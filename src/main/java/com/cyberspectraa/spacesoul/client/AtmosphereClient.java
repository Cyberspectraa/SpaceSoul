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
    private static final java.util.Map<net.minecraft.client.gui.screens.Screen,Button> BUTTONS=new java.util.WeakHashMap<>();
    private static boolean inventoryScreen(net.minecraft.client.gui.screens.Screen screen){
        return screen instanceof InventoryScreen||screen instanceof net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
    }
    private static void place(net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen,Button button){
        // Stay outside both vanilla panels and the creative top/bottom tab strips.
        int x=screen.getGuiLeft()+(screen instanceof InventoryScreen?176:195)+4;
        int y=screen.getGuiTop()+6;
        button.setX(x);button.setY(y);
        button.visible=x+20<=screen.width&&y>=0&&y+20<=screen.height;
        button.active=button.visible;
    }
    @SubscribeEvent public static void inventory(ScreenEvent.Init.Post e){
        if(e.getScreen() instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen&&inventoryScreen(screen)){
            Button button=Button.builder(Component.literal("A"),b->AstroNetwork.openAtmosphere())
                .bounds(0,0,20,20).tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Atmosphere equipment ("+SpaceKeys.ATMOSPHERE.getTranslatedKeyMessage().getString()+")"))).build();
            place(screen,button);BUTTONS.put(screen,button);e.addListener(button);
        }
    }
    @SubscribeEvent public static void layout(ScreenEvent.Render.Pre e){
        if(e.getScreen() instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen){
            Button button=BUTTONS.get(screen);if(button!=null)place(screen,button);
        }
    }
    @SubscribeEvent public static void shortcut(ScreenEvent.KeyPressed.Pre e){
        if(inventoryScreen(e.getScreen())&&SpaceKeys.ATMOSPHERE.matches(e.getKeyCode(),e.getScanCode())){
            AstroNetwork.openAtmosphere();e.setCanceled(true);
        }
    }
    @SubscribeEvent public static void tick(net.minecraftforge.event.TickEvent.ClientTickEvent e){
        if(e.phase!=net.minecraftforge.event.TickEvent.Phase.END)return;
        var mc=net.minecraft.client.Minecraft.getInstance();
        while(SpaceKeys.ATMOSPHERE.consumeClick())if(mc.player!=null&&mc.screen==null)AstroNetwork.openAtmosphere();
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){AstroNetwork.clearSuits();AtmosphereLayer.clear();VesselPaintAtlas.clear();}
    @Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
    public static final class Setup {
        @SubscribeEvent public static void setup(FMLClientSetupEvent e){e.enqueueWork(()->{MenuScreens.register(AtmosphereMenu.TYPE.get(),AtmosphereScreen::new);MenuScreens.register(com.cyberspectraa.spacesoul.ship.NavigationMenu.TYPE.get(),DestinationAtlas::new);});}
        @SubscribeEvent public static void layers(EntityRenderersEvent.AddLayers e){
            for(String skin:e.getSkins()){
                net.minecraft.client.renderer.entity.player.PlayerRenderer renderer=e.getSkin(skin);
                if(renderer!=null)renderer.addLayer(new AtmosphereLayer(renderer,"slim".equals(skin)));
            }
        }
        @SubscribeEvent public static void reload(RegisterClientReloadListenersEvent e){e.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener)manager->{AtmosphereLayer.clear();VesselPaintAtlas.clear();});}
    }
}
