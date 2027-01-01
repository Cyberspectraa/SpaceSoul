package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.SpaceSoul;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/** One registration owner. Keep existing mapping IDs so saved bindings survive updates. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class SpaceKeys {
    private static final String CAT="key.categories.spacesoul";
    static final KeyMapping ATLAS=new KeyMapping("key.spacesoul.atlas",GLFW.GLFW_KEY_B,CAT);
    static final KeyMapping TOGGLE=new KeyMapping("key.spacesoul.cosmic",GLFW.GLFW_KEY_V,CAT);
    static final KeyMapping COMMS=new KeyMapping("key.spacesoul.comms",GLFW.GLFW_KEY_C,CAT);
    static final KeyMapping MOUSE=new KeyMapping("key.spacesoul.mouse_helm",GLFW.GLFW_KEY_R,CAT);
    static final KeyMapping ATMOSPHERE=new KeyMapping("key.spacesoul.atmosphere",GLFW.GLFW_KEY_H,CAT);
    private static boolean registered;
    @SubscribeEvent public static void register(RegisterKeyMappingsEvent e){
        if(registered)return;
        registered=true;
        e.register(ATLAS);e.register(TOGGLE);e.register(COMMS);e.register(MOUSE);e.register(ATMOSPHERE);
    }
    private SpaceKeys(){}
}
