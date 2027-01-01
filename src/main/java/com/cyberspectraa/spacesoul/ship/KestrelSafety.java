package com.cyberspectraa.spacesoul.ship;
import com.cyberspectraa.spacesoul.SpaceSoul;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
/** Prevent ordinary sneak-exit in vacuum. Death, administrative transfers and our transfer path remain possible. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID)
public final class KestrelSafety {
    @SubscribeEvent public static void dismount(EntityMountEvent e){
        if(e.isDismounting()&&e.getEntityMounting() instanceof ServerPlayer p&&p.isAlive()&&p.isShiftKeyDown()
                &&e.getEntityBeingMounted() instanceof KestrelEntity ship&&(ship.space()||ship.modern()&&!ship.onGround())&&!ship.transferring()){
            if(ship.nomad()&&ship.space()&&CabinTravel.begin(p,ship))return;
            e.setCanceled(true);
            if(p.tickCount%20==0)p.displayClientMessage(Component.literal("Stop completely in HOLD before leaving the Nomad seat, or land on a planet."),true);
        }
    }
}
