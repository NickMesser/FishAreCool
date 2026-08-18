package com.messer.fisharecool.loot;

import com.messer.fisharecool.FishAreCool;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

public final class ModLootTables {
    public static final ResourceKey<LootTable> MINING_WATER_FISHING =
            ResourceKey.create(Registries.LOOT_TABLE, FishAreCool.id("fishing/mining_water"));
    public static final ResourceKey<LootTable> GLOWING_MINING_WATER_FISHING =
            ResourceKey.create(Registries.LOOT_TABLE, FishAreCool.id("fishing/glowing_mining_water"));
    public static final ResourceKey<LootTable> NETHER_MINING_WATER_FISHING =
            ResourceKey.create(Registries.LOOT_TABLE, FishAreCool.id("fishing/nether_mining_water"));

    private ModLootTables() {
    }
}
