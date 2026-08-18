package com.messer.fisharecool.water;

import com.messer.fisharecool.fluids.ModFluids;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.material.FluidState;

/**
 * A "body" is every connected source block of the same mining water family.
 * Stock is computed for the whole body on a diminishing scale so bigger pools
 * are better, but not linearly so: the first blocks are the richest and the
 * tail of a large pool only adds a trickle.
 */
public final class MiningWaterBody {
    /** Safety cap on flood fill size; pools are normally 10-30 blocks. */
    public static final int MAX_BLOCKS = 128;
    private static final int MAX_RANGE = 24;

    /** Blocks per pricing tier: the first 2 blocks, the next 3, the next 4, then the rest. */
    private static final int[] TIER_SIZES = {2, 3, 4};
    private static final int[] SURFACE_FISH_PER_BLOCK = {4, 3, 2, 1};
    private static final int[] GLOWING_FISH_PER_BLOCK = {5, 4, 3, 2};

    /**
     * Flood fills the connected source blocks of the same family as the block
     * at {@code start}. Only face-adjacent source blocks connect.
     */
    public static Set<BlockPos> collect(ServerLevel level, BlockPos start, boolean glowing) {
        Set<BlockPos> body = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start.immutable());
        while (!queue.isEmpty() && body.size() < MAX_BLOCKS) {
            BlockPos pos = queue.poll();
            if (body.contains(pos) || start.distManhattan(pos) > MAX_RANGE) {
                continue;
            }
            FluidState state = level.getFluidState(pos);
            if (!state.isSource() || !matchesFamily(state, glowing)) {
                continue;
            }
            body.add(pos);
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (!body.contains(next)) {
                    queue.add(next);
                }
            }
        }
        return body;
    }

    /**
     * Total catches a body of the given size yields. Example, surface pool of
     * 8 blocks: 2x4 + 3x3 + 3x2 = 23 fish.
     */
    public static int capacity(int size, boolean glowing) {
        int[] perBlock = glowing ? GLOWING_FISH_PER_BLOCK : SURFACE_FISH_PER_BLOCK;
        int total = 0;
        int blocksLeft = size;
        for (int tier = 0; tier < TIER_SIZES.length && blocksLeft > 0; tier++) {
            int inTier = Math.min(TIER_SIZES[tier], blocksLeft);
            total += inTier * perBlock[tier];
            blocksLeft -= inTier;
        }
        if (blocksLeft > 0) {
            total += blocksLeft * perBlock[perBlock.length - 1];
        }
        return total;
    }

    public static boolean matchesFamily(FluidState state, boolean glowing) {
        return glowing ? ModFluids.isGlowingMiningWater(state) : ModFluids.isMiningWater(state);
    }

    private MiningWaterBody() {
    }
}
