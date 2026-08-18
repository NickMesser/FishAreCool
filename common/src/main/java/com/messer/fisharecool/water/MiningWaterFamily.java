package com.messer.fisharecool.water;

import com.messer.fisharecool.fluids.ModFluids;
import com.messer.fisharecool.loot.ModLootTables;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.Nullable;

/**
 * The three kinds of mining water and everything that differs between them:
 * loot, stock scaling and the ambient particle used as their stock gauge.
 */
public enum MiningWaterFamily {
    /** Overworld surface pools: common resources. */
    SURFACE(new int[]{4, 3, 2, 1}),
    /** Overworld underground pools: rare resources, glows. */
    GLOWING(new int[]{5, 4, 3, 2}),
    /** Nether pools: quartz, gold and the odd ancient debris. */
    NETHER(new int[]{5, 4, 3, 2});

    /** Fish per block for the tier sizes defined in {@link MiningWaterBody}. */
    private final int[] fishPerBlockTiers;

    MiningWaterFamily(int[] fishPerBlockTiers) {
        this.fishPerBlockTiers = fishPerBlockTiers;
    }

    public int[] fishPerBlockTiers() {
        return fishPerBlockTiers;
    }

    @Nullable
    public static MiningWaterFamily of(FluidState state) {
        if (ModFluids.isMiningWater(state)) {
            return SURFACE;
        }
        if (ModFluids.isGlowingMiningWater(state)) {
            return GLOWING;
        }
        if (ModFluids.isNetherMiningWater(state)) {
            return NETHER;
        }
        return null;
    }

    public boolean matches(FluidState state) {
        return of(state) == this;
    }

    public ResourceKey<LootTable> lootTable() {
        return switch (this) {
            case SURFACE -> ModLootTables.MINING_WATER_FISHING;
            case GLOWING -> ModLootTables.GLOWING_MINING_WATER_FISHING;
            case NETHER -> ModLootTables.NETHER_MINING_WATER_FISHING;
        };
    }

    public SimpleParticleType sparkle() {
        return switch (this) {
            case SURFACE -> ParticleTypes.ENCHANT;
            case GLOWING -> ParticleTypes.GLOW;
            case NETHER -> ParticleTypes.FLAME;
        };
    }

    public String displayName() {
        return switch (this) {
            case SURFACE -> "Mining water pool";
            case GLOWING -> "Glowing mining water pool";
            case NETHER -> "Nether mining water pool";
        };
    }
}
