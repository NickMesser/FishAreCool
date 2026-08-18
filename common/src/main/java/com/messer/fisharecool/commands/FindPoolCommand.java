package com.messer.fisharecool.commands;

import com.messer.fisharecool.fluids.ModFluids;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import dev.architectury.event.events.common.CommandRegistrationEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.jetbrains.annotations.Nullable;

/**
 * /findminingwater [radius] - reports the nearest mining water and glowing
 * mining water source blocks within the given block radius (default 128).
 * Only already-loaded chunks are searched so the command never generates
 * terrain; op level 2 is required, matching vanilla /locate.
 */
public final class FindPoolCommand {
    private static final int DEFAULT_RADIUS = 128;
    private static final int MIN_RADIUS = 16;
    private static final int MAX_RADIUS = 256;

    public static void register() {
        CommandRegistrationEvent.EVENT.register((dispatcher, registry, selection) ->
                dispatcher.register(Commands.literal("findminingwater")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> search(context.getSource(), DEFAULT_RADIUS))
                        .then(Commands.argument("radius", IntegerArgumentType.integer(MIN_RADIUS, MAX_RADIUS))
                                .executes(context -> search(context.getSource(),
                                        IntegerArgumentType.getInteger(context, "radius"))))));
    }

    private static int search(CommandSourceStack source, int radius) {
        ServerLevel level = source.getLevel();
        BlockPos origin = BlockPos.containing(source.getPosition());

        Result nearestNormal = null;
        Result nearestGlowing = null;

        ChunkPos centerChunk = new ChunkPos(origin);
        int chunkRadius = (radius >> 4) + 1;
        double radiusSq = (double) radius * radius;

        for (int chunkX = centerChunk.x - chunkRadius; chunkX <= centerChunk.x + chunkRadius; chunkX++) {
            for (int chunkZ = centerChunk.z - chunkRadius; chunkZ <= centerChunk.z + chunkRadius; chunkZ++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
                if (chunk == null) {
                    continue;
                }
                LevelChunkSection[] sections = chunk.getSections();
                for (int i = 0; i < sections.length; i++) {
                    LevelChunkSection section = sections[i];
                    if (section.hasOnlyAir() || !section.maybeHas(FindPoolCommand::isMiningWater)) {
                        continue;
                    }
                    int minX = SectionPos.sectionToBlockCoord(chunkX);
                    int minY = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i));
                    int minZ = SectionPos.sectionToBlockCoord(chunkZ);
                    for (int y = 0; y < 16; y++) {
                        for (int z = 0; z < 16; z++) {
                            for (int x = 0; x < 16; x++) {
                                BlockState state = section.getBlockState(x, y, z);
                                if (!isMiningWater(state) || !state.getFluidState().isSource()) {
                                    continue;
                                }
                                BlockPos pos = new BlockPos(minX + x, minY + y, minZ + z);
                                double distanceSq = pos.distSqr(origin);
                                if (distanceSq > radiusSq) {
                                    continue;
                                }
                                boolean glowing = state.is(ModFluids.GLOWING_MINING_WATER_BLOCK.get());
                                if (glowing) {
                                    if (nearestGlowing == null || distanceSq < nearestGlowing.distanceSq) {
                                        nearestGlowing = new Result(pos, distanceSq);
                                    }
                                } else {
                                    if (nearestNormal == null || distanceSq < nearestNormal.distanceSq) {
                                        nearestNormal = new Result(pos, distanceSq);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (nearestNormal == null && nearestGlowing == null) {
            source.sendFailure(Component.literal(
                    "No mining water found within " + radius + " blocks (loaded chunks only)."));
            return 0;
        }

        if (nearestNormal != null) {
            sendResult(source, origin, "Mining water pool", nearestNormal);
        }
        if (nearestGlowing != null) {
            sendResult(source, origin, "Glowing mining water pool", nearestGlowing);
        }
        return 1;
    }

    private static void sendResult(CommandSourceStack source, BlockPos origin, String label, Result result) {
        int distance = Mth.floor(Math.sqrt(result.distanceSq));
        BlockPos pos = result.pos;
        MutableComponent coordinates = ComponentUtils.wrapInSquareBrackets(
                        Component.translatable("chat.coordinates", pos.getX(), pos.getY(), pos.getZ()))
                .withStyle(style -> style
                        .withColor(ChatFormatting.GREEN)
                        .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND,
                                "/tp @s " + pos.getX() + " " + pos.getY() + " " + pos.getZ()))
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                                Component.translatable("chat.coordinates.tooltip"))));
        source.sendSuccess(() -> Component.literal(label + ": ")
                .append(coordinates)
                .append(Component.literal(" (" + distance + " blocks away)")), false);
    }

    private static boolean isMiningWater(BlockState state) {
        return state.is(ModFluids.MINING_WATER_BLOCK.get()) || state.is(ModFluids.GLOWING_MINING_WATER_BLOCK.get());
    }

    private record Result(BlockPos pos, double distanceSq) {
    }

    private FindPoolCommand() {
    }
}
