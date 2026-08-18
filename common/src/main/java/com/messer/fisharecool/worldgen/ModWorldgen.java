package com.messer.fisharecool.worldgen;

import com.messer.fisharecool.FishAreCool;
import dev.architectury.registry.level.biome.BiomeModifications;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * Sprinkles mining water pools through every overworld biome: ordinary pools on
 * the surface and glowing pools tucked away underground. The features
 * themselves are data driven (see data/fisharecool/worldgen).
 */
public final class ModWorldgen {
    public static final ResourceKey<PlacedFeature> SURFACE_MINING_POOL =
            ResourceKey.create(Registries.PLACED_FEATURE, FishAreCool.id("surface_mining_pool"));
    public static final ResourceKey<PlacedFeature> GLOWING_MINING_POOL =
            ResourceKey.create(Registries.PLACED_FEATURE, FishAreCool.id("glowing_mining_pool"));

    public static void register() {
        BiomeModifications.addProperties(
                context -> context.hasTag(BiomeTags.IS_OVERWORLD),
                (context, properties) -> {
                    properties.getGenerationProperties().addFeature(GenerationStep.Decoration.LAKES, SURFACE_MINING_POOL);
                    properties.getGenerationProperties().addFeature(GenerationStep.Decoration.LAKES, GLOWING_MINING_POOL);
                });
    }

    private ModWorldgen() {
    }
}
