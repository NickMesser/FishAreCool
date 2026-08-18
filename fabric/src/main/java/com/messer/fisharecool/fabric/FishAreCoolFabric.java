package com.messer.fisharecool.fabric;

import com.messer.fisharecool.FishAreCool;
import com.messer.fisharecool.worldgen.ModWorldgen;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.world.level.levelgen.GenerationStep;

public final class FishAreCoolFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        FishAreCool.init();

        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(),
                GenerationStep.Decoration.LAKES, ModWorldgen.SURFACE_MINING_POOL);
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(),
                GenerationStep.Decoration.LAKES, ModWorldgen.GLOWING_MINING_POOL);
        BiomeModifications.addFeature(BiomeSelectors.foundInTheNether(),
                GenerationStep.Decoration.LAKES, ModWorldgen.NETHER_MINING_POOL);
    }
}
