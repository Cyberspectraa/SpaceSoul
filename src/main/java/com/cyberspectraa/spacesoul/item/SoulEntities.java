package com.cyberspectraa.spacesoul.item;
import com.cyberspectraa.spacesoul.SpaceSoul;
import net.minecraft.world.entity.*;
import net.minecraftforge.registries.*;
public final class SoulEntities {
    public static final DeferredRegister<EntityType<?>> TYPES=DeferredRegister.create(ForgeRegistries.ENTITY_TYPES,SpaceSoul.MOD_ID);
    public static final RegistryObject<EntityType<RockProjectile>> ROCK=TYPES.register("rock",()->EntityType.Builder.<RockProjectile>of(RockProjectile::new,MobCategory.MISC).sized(.20f,.20f).clientTrackingRange(8).updateInterval(1).build("spacesoul:rock"));
}
