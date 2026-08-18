package com.messer.fisharecool.water;

import com.messer.fisharecool.enchant.ModEnchantments;
import com.messer.fisharecool.fluids.ModFluids;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jetbrains.annotations.Nullable;

/**
 * Handles a fishing catch made in mining water: swaps in the resource loot
 * table, drains the connected body's shared stock, and applies the rod
 * enchantments (Vein Fishing, Prospector's Luck, Preservation).
 */
public final class MiningWaterFishing {
    /** How far around the bobber we look for a mining water source block. */
    private static final int SEARCH_RADIUS = 2;
    /** How many member blocks get a splash when a body dries up. */
    private static final int DEPLETE_SPLASH_BLOCKS = 10;

    /** Vein Fishing reach: 18 blocks at level 1, 24 at level 2. */
    private static final int VEIN_BASE_RADIUS = 12;
    private static final int VEIN_RADIUS_PER_LEVEL = 6;
    private static final int VEIN_MAX_BODIES = 8;

    private static final float PROSPECTOR_CHANCE_PER_LEVEL = 0.25f;
    private static final float PRESERVATION_CHANCE_PER_LEVEL = 0.25f;

    /**
     * Called from the fishing bobber loot mixin. Returns the loot table to use
     * instead of the vanilla fishing table, or {@code null} to leave vanilla
     * fishing untouched.
     */
    @Nullable
    public static ResourceKey<LootTable> handleCatch(ServerLevel level, FishingHook hook) {
        BlockPos fluidPos = findFluidPos(level, hook.blockPosition());
        if (fluidPos == null) {
            return null;
        }

        BlockPos sourcePos = findNearestSource(level, fluidPos);
        if (sourcePos == null) {
            // Flowing mining water with no source nearby; themed loot, nothing to drain.
            MiningWaterFamily family = MiningWaterFamily.of(level.getFluidState(fluidPos));
            return family == null ? null : family.lootTable();
        }

        MiningWaterFamily family = MiningWaterFamily.of(level.getFluidState(sourcePos));
        if (family == null) {
            return null;
        }

        Set<BlockPos> body = MiningWaterBody.collect(level, sourcePos, family);
        MiningWaterChargesData data = MiningWaterChargesData.get(level);
        ItemStack rod = findRod(hook);

        boolean preserved = false;
        int preservation = ModEnchantments.level(level, rod, ModEnchantments.PRESERVATION);
        if (preservation > 0) {
            preserved = level.getRandom().nextFloat() < preservation * PRESERVATION_CHANCE_PER_LEVEL;
        }
        if (!preserved) {
            drainOne(level, data, body, family, sourcePos);
        }

        if (hook.getPlayerOwner() != null && !rod.isEmpty()) {
            int vein = ModEnchantments.level(level, rod, ModEnchantments.VEIN_FISHING);
            if (vein > 0) {
                veinFish(level, data, hook, rod, body, sourcePos, vein);
            }
            int prospector = ModEnchantments.level(level, rod, ModEnchantments.PROSPECTORS_LUCK);
            if (prospector > 0 && level.getRandom().nextFloat() < prospector * PROSPECTOR_CHANCE_PER_LEVEL) {
                for (ItemStack stack : rollLoot(level, hook, rod, family.lootTable())) {
                    spawnAtHook(level, hook, stack);
                }
            }
        }
        return family.lootTable();
    }

    /**
     * Vein Fishing: every distinct mining water body in range (other than the
     * one being fished) gives up one catch and is drained by one.
     */
    private static void veinFish(ServerLevel level, MiningWaterChargesData data, FishingHook hook,
                                 ItemStack rod, Set<BlockPos> mainBody, BlockPos center, int enchantLevel) {
        int radius = VEIN_BASE_RADIUS + enchantLevel * VEIN_RADIUS_PER_LEVEL;
        Set<BlockPos> claimed = new HashSet<>(mainBody);
        int drained = 0;
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-radius, -radius, -radius),
                center.offset(radius, radius, radius))) {
            if (drained >= VEIN_MAX_BODIES) {
                return;
            }
            if (claimed.contains(pos)) {
                continue;
            }
            FluidState state = level.getFluidState(pos);
            if (!state.isSource()) {
                continue;
            }
            MiningWaterFamily family = MiningWaterFamily.of(state);
            if (family == null) {
                continue;
            }
            Set<BlockPos> body = MiningWaterBody.collect(level, pos.immutable(), family);
            claimed.addAll(body);
            drainOne(level, data, body, family, pos.immutable());
            for (ItemStack stack : rollLoot(level, hook, rod, family.lootTable())) {
                spawnAtHook(level, hook, stack);
            }
            drained++;
        }
    }

    /** Drains one catch from a body's shared stock, wiping it if it runs dry. */
    private static int drainOne(ServerLevel level, MiningWaterChargesData data, Set<BlockPos> body,
                                MiningWaterFamily family, BlockPos center) {
        if (body.isEmpty()) {
            return 0;
        }
        MiningWaterChargesData.Stock known = null;
        for (BlockPos pos : body) {
            MiningWaterChargesData.Stock stock = data.get(pos);
            if (stock != null && (known == null || stock.remaining() < known.remaining())) {
                known = stock;
            }
        }
        int capacity = known != null ? known.capacity() : MiningWaterBody.capacity(body.size(), family);
        int remaining = (known != null ? known.remaining() : capacity) - 1;

        if (remaining <= 0) {
            deplete(level, body, center, data);
        } else {
            MiningWaterChargesData.Stock updated = new MiningWaterChargesData.Stock(remaining, capacity);
            for (BlockPos pos : body) {
                data.put(pos, updated);
            }
        }
        return remaining;
    }

    private static List<ItemStack> rollLoot(ServerLevel level, FishingHook hook, ItemStack rod,
                                            ResourceKey<LootTable> key) {
        LootTable table = level.getServer().reloadableRegistries().getLootTable(key);
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, hook.position())
                .withParameter(LootContextParams.TOOL, rod.isEmpty() ? new ItemStack(Items.FISHING_ROD) : rod)
                .withOptionalParameter(LootContextParams.THIS_ENTITY, hook)
                .create(LootContextParamSets.FISHING);
        return table.getRandomItems(params);
    }

    /** Spawns a bonus catch at the bobber flying toward the player, like vanilla loot. */
    private static void spawnAtHook(ServerLevel level, FishingHook hook, ItemStack stack) {
        Player owner = hook.getPlayerOwner();
        if (owner == null || stack.isEmpty()) {
            return;
        }
        ItemEntity item = new ItemEntity(level, hook.getX(), hook.getY(), hook.getZ(), stack);
        double dx = owner.getX() - hook.getX();
        double dy = owner.getY() - hook.getY();
        double dz = owner.getZ() - hook.getZ();
        item.setDeltaMovement(dx * 0.1,
                dy * 0.1 + Math.sqrt(Math.sqrt(dx * dx + dy * dy + dz * dz)) * 0.08,
                dz * 0.1);
        level.addFreshEntity(item);
    }

    private static ItemStack findRod(FishingHook hook) {
        Player owner = hook.getPlayerOwner();
        if (owner == null) {
            return ItemStack.EMPTY;
        }
        if (owner.getMainHandItem().is(Items.FISHING_ROD)) {
            return owner.getMainHandItem();
        }
        if (owner.getOffhandItem().is(Items.FISHING_ROD)) {
            return owner.getOffhandItem();
        }
        return ItemStack.EMPTY;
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
