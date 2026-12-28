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
        // Keep the old registry entry so existing worlds load; evacuate legacy solar visitors.
        if(surface==PlanetSurfaces.SUN){
            try{
                if(SoulCoreFlight.canEnter(p)){
                    if(SpaceTravel.enterNatural(p.createCommandSourceStack(),null)!=0)
                        p.displayClientMessage(Component.literal("Solar exploration now takes place directly in space."),false);
                }else SpaceTravel.leave(p.createCommandSourceStack());
            }catch(com.mojang.brigadier.exceptions.CommandSyntaxException ignored){}
            return;
        }
        double boundary=8;
        if(p.getY()<boundary){
            if(SoulCoreFlight.canEnter(p)){
                p.connection.teleport(p.getX(),160,p.getZ(),p.getYRot(),p.getXRot());
                SoulCoreFlight.arriveInSpace(p);
                p.displayClientMessage(Component.literal("Core emergency ascent: deep pressure limit reached."),true);
            }else try{SpaceTravel.leave(p.createCommandSourceStack());}catch(com.mojang.brigadier.exceptions.CommandSyntaxException ignored){}
        }else if(p.getY()<85&&p.tickCount%60==0)p.displayClientMessage(Component.literal("Deep pressure layer — ascend to escape"),true);
        p.fallDistance=0;
    }
}
