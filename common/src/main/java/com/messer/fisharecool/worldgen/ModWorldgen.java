package com.messer.fisharecool.worldgen;

import com.messer.fisharecool.FishAreCool;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * Keys for the data-driven mining pool features (data/fisharecool/worldgen).
 * Biome injection is done per loader with the native mechanism: the Fabric
 * module calls Fabric API's BiomeModifications, the NeoForge module ships a
 * neoforge:add_features biome modifier JSON.
 */
public final class ModWorldgen {
    public static final ResourceKey<PlacedFeature> SURFACE_MINING_POOL =
            ResourceKey.create(Registries.PLACED_FEATURE, FishAreCool.id("surface_mining_pool"));
    public static final ResourceKey<PlacedFeature> GLOWING_MINING_POOL =
            ResourceKey.create(Registries.PLACED_FEATURE, FishAreCool.id("glowing_mining_pool"));
    public static final ResourceKey<PlacedFeature> NETHER_MINING_POOL =
            ResourceKey.create(Registries.PLACED_FEATURE, FishAreCool.id("nether_mining_pool"));

    private ModWorldgen() {
    }
}
