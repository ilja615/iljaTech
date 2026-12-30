package com.github.ilja615.iljatech.particles;

import com.github.ilja615.iljatech.init.ModParticles;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;

public record FluidDropParticleOptions(ResourceLocation fluidId, ResourceLocation maskId) implements ParticleOptions {
    public static final MapCodec<FluidDropParticleOptions> CODEC =
            RecordCodecBuilder.mapCodec(instance ->
                    instance.group(
                            ResourceLocation.CODEC.fieldOf("fluid").forGetter(FluidDropParticleOptions::fluidId),
                            ResourceLocation.CODEC.fieldOf("mask").forGetter(FluidDropParticleOptions::maskId)
                    ).apply(instance, FluidDropParticleOptions::new)
            );

    public static final StreamCodec<RegistryFriendlyByteBuf, FluidDropParticleOptions> STREAM_CODEC =
            StreamCodec.composite(
                    ResourceLocation.STREAM_CODEC,
                    FluidDropParticleOptions::fluidId,
                    ResourceLocation.STREAM_CODEC,
                    FluidDropParticleOptions::maskId,
                    FluidDropParticleOptions::new
            );

    public static FluidDropParticleOptions of(Fluid fluid, ResourceLocation mask) {
        return new FluidDropParticleOptions(BuiltInRegistries.FLUID.getKey(fluid), mask);
    }

    @Override
    public ParticleType<?> getType() {
        return ModParticles.FLUID_DROP;
    }
}
