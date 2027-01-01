package com.cyberspectraa.spacesoul.space;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.SoulCoreFlight;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
/** Flight-only atmospheric layers with a recoverable deep-pressure boundary. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID)
public final class GiantAtmosphere {
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){
        if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p)||!p.isAlive()||p.isSpectator())return;
        var surface=PlanetSurfaces.of(p.level().dimension());
        if(surface==null||!surface.atmosphereOnly())return;
        // Pressure is a hazard, not a rescue teleport. Legacy solar visitors
        // can also depart by normal altitude flight; death uses the normal spawn.
        if(p.getY()<8&&!p.isCreative()){
            if(p.tickCount%20==0)p.hurt(p.damageSources().magic(),4);
            if(p.tickCount%60==0)p.displayClientMessage(Component.literal("Extreme pressure — ascend to escape."),true);
        }else if(p.getY()<85&&p.tickCount%60==0)p.displayClientMessage(Component.literal("Deep pressure layer — ascend to escape"),true);
        p.fallDistance=0;
    }
}
