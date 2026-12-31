package com.cyberspectraa.spacesoul.npc;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
/** Human pilot entity; current test-patrol controller supplies navigation. */
public final class HumanPilot extends PathfinderMob {
    public HumanPilot(EntityType<? extends HumanPilot> type,Level level){super(type,level);}
    public static AttributeSupplier.Builder attributes(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,20).add(Attributes.MOVEMENT_SPEED,.23);}
    public PilotAppearance appearance(){return PilotAppearance.of(getUUID());}
    @Override public boolean removeWhenFarAway(double distance){return false;}
}
