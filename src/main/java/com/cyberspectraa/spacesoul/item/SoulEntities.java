package com.cyberspectraa.spacesoul.item;
import com.cyberspectraa.spacesoul.SpaceSoul;
import net.minecraft.world.entity.*;
import net.minecraftforge.registries.*;
public final class SoulEntities {
    public static final DeferredRegister<EntityType<?>> TYPES=DeferredRegister.create(ForgeRegistries.ENTITY_TYPES,SpaceSoul.MOD_ID);
    public static final RegistryObject<EntityType<com.cyberspectraa.spacesoul.npc.HumanPilot>> HUMAN_PILOT=TYPES.register("human_pilot",()->EntityType.Builder.<com.cyberspectraa.spacesoul.npc.HumanPilot>of(com.cyberspectraa.spacesoul.npc.HumanPilot::new,MobCategory.MISC).sized(.6f,1.8f).clientTrackingRange(12).updateInterval(2).build("spacesoul:human_pilot"));
    public static final RegistryObject<EntityType<LandingFlare>> LANDING_FLARE=TYPES.register("landing_flare",()->EntityType.Builder.<LandingFlare>of(LandingFlare::new,MobCategory.MISC).sized(.18f,.18f).clientTrackingRange(8).updateInterval(1).build("spacesoul:landing_flare"));
    public static final RegistryObject<EntityType<RockProjectile>> ROCK=TYPES.register("rock",()->EntityType.Builder.<RockProjectile>of(RockProjectile::new,MobCategory.MISC).sized(.20f,.20f).clientTrackingRange(8).updateInterval(1).build("spacesoul:rock"));
    public static final RegistryObject<EntityType<com.cyberspectraa.spacesoul.ship.KestrelEntity>> KESTREL=TYPES.register("kestrel",()->EntityType.Builder.<com.cyberspectraa.spacesoul.ship.KestrelEntity>of(com.cyberspectraa.spacesoul.ship.KestrelEntity::new,MobCategory.MISC).sized(9.5f,3.75f).clientTrackingRange(12).updateInterval(1).build("spacesoul:kestrel"));
    public static final RegistryObject<EntityType<com.cyberspectraa.spacesoul.ship.KestrelEntity>> WAYFARER=TYPES.register("wayfarer",()->EntityType.Builder.<com.cyberspectraa.spacesoul.ship.KestrelEntity>of(com.cyberspectraa.spacesoul.ship.KestrelEntity::new,MobCategory.MISC).sized(9.5f,4.25f).clientTrackingRange(12).updateInterval(1).build("spacesoul:wayfarer"));
    public static final RegistryObject<EntityType<com.cyberspectraa.spacesoul.ship.KestrelEntity>> NOMAD=TYPES.register("nomad",()->EntityType.Builder.<com.cyberspectraa.spacesoul.ship.KestrelEntity>of(com.cyberspectraa.spacesoul.ship.KestrelEntity::new,MobCategory.MISC).sized(15.5f,5f).clientTrackingRange(16).updateInterval(1).build("spacesoul:nomad"));
    public static final RegistryObject<EntityType<com.cyberspectraa.spacesoul.ship.KestrelEntity>> SWIFT=TYPES.register("swift",()->EntityType.Builder.<com.cyberspectraa.spacesoul.ship.KestrelEntity>of(com.cyberspectraa.spacesoul.ship.KestrelEntity::new,MobCategory.MISC).sized(10f,6f).clientTrackingRange(16).updateInterval(1).build("spacesoul:swift"));
}
