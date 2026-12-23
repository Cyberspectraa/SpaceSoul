package com.cyberspectraa.spacesoul.space;
import com.cyberspectraa.spacesoul.SpaceSoul;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.UUID;
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID)
public final class MoonEnvironment {
    private static final UUID GRAVITY=UUID.fromString("da286729-93c4-45c1-b4e9-105d1a9d1a40");
    @SubscribeEvent public static void gravity(TickEvent.PlayerTickEvent e){
        if(e.phase!=TickEvent.Phase.END||e.player.level().isClientSide)return;
        var a=e.player.getAttribute(ForgeMod.ENTITY_GRAVITY.get());
        if(a==null)return;
        boolean moon=SpaceTravel.MOON.equals(e.player.level().dimension());
        if(moon&&a.getModifier(GRAVITY)==null)a.addTransientModifier(new AttributeModifier(GRAVITY,"Lunar gravity",-.835,AttributeModifier.Operation.MULTIPLY_TOTAL));
        else if(!moon&&a.getModifier(GRAVITY)!=null)a.removeModifier(GRAVITY);
    }
}
