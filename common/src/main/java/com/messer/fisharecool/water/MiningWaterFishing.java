package com.messer.fisharecool.water;

import com.messer.fisharecool.fluids.ModFluids;
import com.messer.fisharecool.loot.ModLootTables;
import java.util.Set;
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
 * Handles a fishing catch made in mining water: swaps in the resource loot
 * table and drains one catch from the whole connected body's shared stock.
 * When the body runs dry every block of it reverts to plain water at once.
 */
public final class MiningWaterFishing {
    /** How far around the bobber we look for a mining water source block. */
    private static final int SEARCH_RADIUS = 2;
    /** How many member blocks get a splash when a body dries up. */
    private static final int DEPLETE_SPLASH_BLOCKS = 10;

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
        if (sourcePos == null) {
            // Flowing mining water with no source nearby; themed loot, nothing to drain.
            return tableFor(level.getFluidState(fluidPos));
        }

        FluidState sourceState = level.getFluidState(sourcePos);
        boolean glowing = ModFluids.isGlowingMiningWater(sourceState);
        ResourceKey<LootTable> table = tableFor(sourceState);

        Set<BlockPos> body = MiningWaterBody.collect(level, sourcePos, glowing);
        if (body.isEmpty()) {
            return table;
        }

        MiningWaterChargesData data = MiningWaterChargesData.get(level);

        // The body's stock is whatever the most-drained member block remembers;
        // a body nobody has fished yet starts at its computed capacity.
        MiningWaterChargesData.Stock known = null;
        for (BlockPos pos : body) {
            MiningWaterChargesData.Stock stock = data.get(pos);
            if (stock != null && (known == null || stock.remaining() < known.remaining())) {
                known = stock;
            }
        }
        int capacity = known != null ? known.capacity() : MiningWaterBody.capacity(body.size(), glowing);
        int remaining = (known != null ? known.remaining() : capacity) - 1;

        if (remaining <= 0) {
            deplete(level, body, sourcePos, data);
        } else {
            MiningWaterChargesData.Stock updated = new MiningWaterChargesData.Stock(remaining, capacity);
            for (BlockPos pos : body) {
                data.put(pos, updated);
            }
        }
        return table;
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

    private static void deplete(ServerLevel level, Set<BlockPos> body, BlockPos center, MiningWaterChargesData data) {
        int splashes = 0;
        for (BlockPos pos : body) {
            level.setBlock(pos, Blocks.WATER.defaultBlockState(), 3);
            data.clear(pos);
            if (splashes < DEPLETE_SPLASH_BLOCKS) {
                level.sendParticles(ParticleTypes.SPLASH,
                        pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                        8, 0.3, 0.2, 0.3, 0.05);
                splashes++;
            }
        }
        level.playSound(null, center, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.7f, 1.3f);
    }

    private MiningWaterFishing() {
    }
}
