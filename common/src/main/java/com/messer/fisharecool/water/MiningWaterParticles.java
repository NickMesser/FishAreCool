package com.messer.fisharecool.water;

import com.messer.fisharecool.fluids.ModFluids;
import dev.architectury.event.events.common.TickEvent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.material.FluidState;

/**
 * Ambient particles over mining water that double as a stock gauge. A full
 * body sparkles busily; as its shared stock drains the sparkles thin out, and
 * below a third of capacity the pool mostly smoulders with smoke wisps.
 */
public final class MiningWaterParticles {
    private static final int TICK_INTERVAL = 10;
    /** Chunk radius around each player scanned for pools. */
    private static final int CHUNK_RADIUS = 2;
    /** Vertical distance around the player within which sections are scanned. */
    private static final int VERTICAL_RANGE = 48;
    /** At most this many blocks get particles per player per cycle. */
    private static final int MAX_EMITTERS = 14;

    public static void register() {
        TickEvent.SERVER_LEVEL_POST.register(level -> {
            if (level.getGameTime() % TICK_INTERVAL != 0 || level.players().isEmpty()) {
                return;
            }
            MiningWaterChargesData data = MiningWaterChargesData.get(level);
            for (ServerPlayer player : level.players()) {
                emitAroundPlayer(level, player, data);
            }
        });
    }

    private static void emitAroundPlayer(ServerLevel level, ServerPlayer player, MiningWaterChargesData data) {
        List<BlockPos> sources = collectNearbySources(level, player);
        if (sources.isEmpty()) {
            return;
        }
        RandomSource random = level.getRandom();
        int emitters = Math.min(sources.size(), MAX_EMITTERS);
        for (int i = 0; i < emitters; i++) {
            BlockPos pos = sources.get(sources.size() <= MAX_EMITTERS ? i : random.nextInt(sources.size()));
            FluidState fluid = level.getFluidState(pos);
            boolean glowing = ModFluids.isGlowingMiningWater(fluid);

            MiningWaterChargesData.Stock stock = data.get(pos);
            float fraction = stock == null ? 1f : stock.fraction();

            double x = pos.getX() + 0.5;
            double y = pos.getY() + 1.1;
            double z = pos.getZ() + 0.5;
            if (fraction > 0.33f) {
                int count = fraction > 0.66f ? 3 : 1;
                level.sendParticles(glowing ? ParticleTypes.GLOW : ParticleTypes.ENCHANT,
                        x, y, z, count, 0.35, 0.2, 0.35, 0.0);
            } else {
                // Nearly drained: barely any sparkle, mostly smoke.
                if (random.nextInt(3) == 0) {
                    level.sendParticles(glowing ? ParticleTypes.GLOW : ParticleTypes.ENCHANT,
                            x, y, z, 1, 0.3, 0.15, 0.3, 0.0);
                }
                level.sendParticles(ParticleTypes.SMOKE, x, y, z, 1, 0.2, 0.1, 0.2, 0.005);
            }
        }
    }

    private static List<BlockPos> collectNearbySources(ServerLevel level, ServerPlayer player) {
        List<BlockPos> sources = new ArrayList<>();
        ChunkPos center = player.chunkPosition();
        for (int chunkX = center.x - CHUNK_RADIUS; chunkX <= center.x + CHUNK_RADIUS; chunkX++) {
            for (int chunkZ = center.z - CHUNK_RADIUS; chunkZ <= center.z + CHUNK_RADIUS; chunkZ++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
                if (chunk == null) {
                    continue;
                }
                LevelChunkSection[] sections = chunk.getSections();
                for (int i = 0; i < sections.length; i++) {
                    int minY = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i));
                    if (Math.abs(minY + 8 - player.getBlockY()) > VERTICAL_RANGE) {
                        continue;
                    }
                    LevelChunkSection section = sections[i];
                    if (section.hasOnlyAir() || !section.maybeHas(MiningWaterParticles::isMiningWaterBlock)) {
                        continue;
                    }
                    int minX = SectionPos.sectionToBlockCoord(chunkX);
                    int minZ = SectionPos.sectionToBlockCoord(chunkZ);
                    for (int y = 0; y < 16; y++) {
                        for (int z = 0; z < 16; z++) {
                            for (int x = 0; x < 16; x++) {
                                BlockState state = section.getBlockState(x, y, z);
                                if (isMiningWaterBlock(state) && state.getFluidState().isSource()) {
                                    sources.add(new BlockPos(minX + x, minY + y, minZ + z));
                                }
                            }
                        }
                    }
                }
            }
        }
        return sources;
    }

    private static boolean isMiningWaterBlock(BlockState state) {
        return state.is(ModFluids.MINING_WATER_BLOCK.get()) || state.is(ModFluids.GLOWING_MINING_WATER_BLOCK.get());
    }

    private MiningWaterParticles() {
    }
}
