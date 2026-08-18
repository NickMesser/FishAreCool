package com.messer.fisharecool.worldgen;

import com.messer.fisharecool.FishAreCool;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;

public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(FishAreCool.MOD_ID, Registries.FEATURE);

    public static final RegistrySupplier<MiningPoolFeature> MINING_POOL = FEATURES.register("mining_pool",
            () -> new MiningPoolFeature(MiningPoolFeature.MiningPoolConfiguration.CODEC));

    public static void register() {
        FEATURES.register();
    }

    private ModFeatures() {
    }
}
