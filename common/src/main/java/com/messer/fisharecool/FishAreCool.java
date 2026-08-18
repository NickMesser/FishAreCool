package com.messer.fisharecool;

import com.messer.fisharecool.commands.FindPoolCommand;
import com.messer.fisharecool.fluids.ModFluids;
import com.messer.fisharecool.items.ModCreativeTabs;
import com.messer.fisharecool.items.ModItems;
import com.messer.fisharecool.water.MiningWaterEffects;
import com.messer.fisharecool.water.MiningWaterParticles;
import com.messer.fisharecool.worldgen.ModFeatures;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FishAreCool {
    public static final String MOD_ID = "fisharecool";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static void init() {
        ModFluids.register();
        ModCreativeTabs.register();
        ModItems.register();
        ModFeatures.register();
        MiningWaterEffects.register();
        MiningWaterParticles.register();
        FindPoolCommand.register();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
