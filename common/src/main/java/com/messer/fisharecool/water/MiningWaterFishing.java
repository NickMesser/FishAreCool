package com.messer.fisharecool.water;

import com.messer.fisharecool.fluids.ModFluids;
import com.messer.fisharecool.loot.ModLootTables;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.Nullable;

/**
 * Handles what happens when a fishing bobber reels in a catch while floating in
 * mining water: swaps the loot table for the matching resource table and burns
 * one charge from the nearest source block. A source block that runs out of
 * charges reverts to plain water with a little fizzle.
 */
public final class MiningWaterFishing {
    /** How far around the bobber we look for a mining water source block. */
    private static final int SEARCH_RADIUS = 2;

    /** Catches available per surface mining water source block: 2-4. */
    private static final int SURFACE_MIN_CHARGES = 2;
    private static final int SURFACE_MAX_CHARGES = 4;
    /** Catches available per glowing (underground) source block: 4-7. */
    private static final int GLOWING_MIN_CHARGES = 4;
    private static final int GLOWING_MAX_CHARGES = 7;

    /**
     * Called from the fishing bobber loot mixin. Returns the loot table to use
     * instead of the vanilla fishing table, or {@code null} to leave vanilla
     * fishing untouched.
     */
    @Nullable
    public static ResourceKey<LootTable> handleCatch(ServerLevel level, BlockPos bobberPos) {
        BlockPos fluidPos = findFluidPos(level, bobberPos);
        if (fluidPos == null) {
            return null;
        }

        BlockPos sourcePos = findNearestSource(level, fluidPos);
        if (sourcePos != null) {
            FluidState source = level.getFluidState(sourcePos);
            ResourceKey<LootTable> table = tableFor(source);
            boolean glowing = ModFluids.isGlowingMiningWater(source);
            int remaining = MiningWaterChargesData.get(level).consume(sourcePos,
                    () -> rollInitialCharges(level, glowing));
            if (remaining <= 0) {
                deplete(level, sourcePos);
            }
            return table;
        }

        // Bobber is in flowing mining water with no source nearby; still give the
        // themed loot, there is just nothing left to deplete.
        return tableFor(level.getFluidState(fluidPos));
    }

    @Nullable
    private static BlockPos findFluidPos(ServerLevel level, BlockPos bobberPos) {
        if (ModFluids.isAnyMiningWater(level.getFluidState(bobberPos))) {
            return bobberPos;
        }
        BlockPos below = bobberPos.below();
        if (ModFluids.isAnyMiningWater(level.getFluidState(below))) {
            return below;
        }
        return null;
    }

    @Nullable
    private static BlockPos findNearestSource(ServerLevel level, BlockPos center) {
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-SEARCH_RADIUS, -SEARCH_RADIUS, -SEARCH_RADIUS),
                center.offset(SEARCH_RADIUS, SEARCH_RADIUS, SEARCH_RADIUS))) {
            FluidState state = level.getFluidState(pos);
            if (state.isSource() && ModFluids.isAnyMiningWater(state)) {
                double distance = pos.distSqr(center);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = pos.immutable();
                }
            }
        }
        return best;
    }

    private static ResourceKey<LootTable> tableFor(FluidState state) {
        return ModFluids.isGlowingMiningWater(state)
                ? ModLootTables.GLOWING_MINING_WATER_FISHING
                : ModLootTables.MINING_WATER_FISHING;
    }

    private static int rollInitialCharges(ServerLevel level, boolean glowing) {
        if (glowing) {
            return GLOWING_MIN_CHARGES + level.getRandom().nextInt(GLOWING_MAX_CHARGES - GLOWING_MIN_CHARGES + 1);
        }
        return SURFACE_MIN_CHARGES + level.getRandom().nextInt(SURFACE_MAX_CHARGES - SURFACE_MIN_CHARGES + 1);
    }

    private static void deplete(ServerLevel level, BlockPos pos) {
        level.setBlock(pos, Blocks.WATER.defaultBlockState(), 3);
        MiningWaterChargesData.get(level).clear(pos);
        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5f, 1.4f);
        level.sendParticles(ParticleTypes.SPLASH,
                pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                12, 0.3, 0.2, 0.3, 0.05);
    }

    private MiningWaterFishing() {
    }
}
