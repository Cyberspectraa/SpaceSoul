package com.cyberspectraa.spacesoul.worldgen;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraftforge.registries.DeferredRegister;
public final class SoulDensity {
    public static final DeferredRegister<Codec<? extends DensityFunction>> TYPES=DeferredRegister.create(Registries.DENSITY_FUNCTION_TYPE,SpaceSoul.MOD_ID);
    static {TYPES.register("impact",()->ImpactDensity.CODEC);}
}
