package com.cyberspectraa.spacesoul.npc;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.item.SoulEntities;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class PilotRegistration {
    @SubscribeEvent public static void attributes(EntityAttributeCreationEvent e){e.put(SoulEntities.HUMAN_PILOT.get(),HumanPilot.attributes().build());}
}
