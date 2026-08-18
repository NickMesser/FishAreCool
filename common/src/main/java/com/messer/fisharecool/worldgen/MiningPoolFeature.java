package com.messer.fisharecool.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * Carves a small fishable pool of mining water. Replacement for the vanilla
 * lake feature, which is deprecated and crashes for water-tagged fluids when
 * its ice pass samples biomes across the worldgen region border. This feature
 * touches nothing outside a 9-block horizontal radius of the origin and never
 * queries biomes, so it is safe during parallel chunk generation.
 *
 * Behaviour by context:
 * - Origin in open air (surface placement): drops to the ground and sinks a
 *   rimmed pond flush with the terrain.
 * - Origin inside rock (underground placement): hollows a small pocket with
 *   the pool at its floor, a hidden grotto revealed by caves or mining.
 */
public class MiningPoolFeature extends Feature<MiningPoolFeature.MiningPoolConfiguration> {

    public record MiningPoolConfiguration(BlockState fluid, BlockState barrier) implements FeatureConfiguration {
        public static final Codec<MiningPoolConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BlockState.CODEC.fieldOf("fluid").forGetter(MiningPoolConfiguration::fluid),
                BlockState.CODEC.fieldOf("barrier").forGetter(MiningPoolConfiguration::barrier)
        ).apply(instance, MiningPoolConfiguration::new));
    }

    private static final int MAX_DROP = 12;
    private static final int DEPTH = 2;

    public MiningPoolFeature(Codec<MiningPoolConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<MiningPoolConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        MiningPoolConfiguration config = context.config();

        // Walk down through air so surface placements sit on the ground and
        // underground placements inside a cave land on the cave floor.
        BlockPos.MutableBlockPos cursor = context.origin().mutable();
        int dropped = 0;
        while (level.isEmptyBlock(cursor) && dropped < MAX_DROP) {
            cursor.move(0, -1, 0);
            dropped++;
        }
        if (dropped >= MAX_DROP || cursor.getY() - DEPTH <= level.getMinBuildHeight() + 1) {
            return false;
        }

        BlockPos center = cursor.immutable();
        int radius = 2 + random.nextInt(2);
        int radiusSq = radius * radius;
        int innerSq = (radius - 1) * (radius - 1);
        boolean placedFluid = false;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > radiusSq) {
                    continue;
                }
                boolean rim = distSq > innerSq;
                for (int dy = 0; dy >= -DEPTH; dy--) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (rim || dy == -DEPTH) {
                        if (!level.getBlockState(pos).isSolid()) {
                            level.setBlock(pos, config.barrier(), 2);
                        }
                    } else {
                        level.setBlock(pos, config.fluid(), 2);
                        level.scheduleTick(pos, config.fluid().getFluidState().getType(), 0);
                        placedFluid = true;
                    }
                }
                // Head room above the water: clears grass on the surface and
                // hollows the grotto pocket underground.
                if (!rim) {
                    for (int dy = 1; dy <= 2; dy++) {
                        BlockPos pos = center.offset(dx, dy, dz);
                        if (!level.getBlockState(pos).isAir()) {
                            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                }
            }
        }
        return placedFluid;
    }
}
