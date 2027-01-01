package com.cyberspectraa.spacesoul.npc;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
/** Human pilot entity; current test-patrol controller supplies navigation. */
public final class HumanPilot extends PathfinderMob {
    public HumanPilot(EntityType<? extends HumanPilot> type,Level level){super(type,level);}
    public static AttributeSupplier.Builder attributes(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,20).add(Attributes.MOVEMENT_SPEED,.23);}
    private java.util.UUID rememberedShip;
    private int journeyEpoch;
    public java.util.UUID rememberedShip(){return rememberedShip;}
    public int journeyEpoch(){return journeyEpoch;}
    public void journeyEpoch(int value){journeyEpoch=Math.max(0,value);}
    public void rememberShip(java.util.UUID id){rememberedShip=id;}
    public boolean remembers(java.util.UUID id){return id.equals(rememberedShip);}
    @Override public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag){super.addAdditionalSaveData(tag);if(rememberedShip!=null)tag.putUUID("RememberedShip",rememberedShip);tag.putInt("JourneyEpoch",journeyEpoch);}
    @Override public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag){super.readAdditionalSaveData(tag);rememberedShip=tag.hasUUID("RememberedShip")?tag.getUUID("RememberedShip"):null;journeyEpoch=Math.max(0,tag.getInt("JourneyEpoch"));}
    public PilotAppearance appearance(){return PilotAppearance.of(getUUID());}
    @Override public boolean removeWhenFarAway(double distance){return false;}
}
