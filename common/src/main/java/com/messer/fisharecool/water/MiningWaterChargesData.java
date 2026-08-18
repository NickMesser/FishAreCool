package com.messer.fisharecool.water;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

/**
 * Persists the remaining stock of fished mining water bodies. The same
 * (remaining, capacity) pair is replicated onto every member block of a body,
 * so the stock survives blocks being bucketed away or the body changing shape;
 * readers take the lowest remaining value among the blocks they see.
 */
public class MiningWaterChargesData extends SavedData {
    private static final String STORAGE_ID = "fisharecool_mining_water";

    public record Stock(int remaining, int capacity) {
        public float fraction() {
            return capacity <= 0 ? 0f : (float) remaining / (float) capacity;
        }
    }

    private final Map<Long, Stock> stocks = new HashMap<>();

    public static MiningWaterChargesData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(MiningWaterChargesData::new, MiningWaterChargesData::load, DataFixTypes.SAVED_DATA_COMMAND_STORAGE),
                STORAGE_ID);
    }

    public static MiningWaterChargesData load(CompoundTag tag, HolderLookup.Provider registries) {
        MiningWaterChargesData data = new MiningWaterChargesData();
        long[] positions = tag.getLongArray("positions");
        int[] remaining = tag.getIntArray("remaining");
        // Pre-body-stock saves stored per-block "counts"; treat them as tiny
        // fully-stocked bodies so old test worlds still load sensibly.
        if (remaining.length == 0) {
            remaining = tag.getIntArray("counts");
        }
        int[] capacities = tag.getIntArray("capacities");
        int size = Math.min(positions.length, remaining.length);
        for (int i = 0; i < size; i++) {
            int capacity = i < capacities.length ? capacities[i] : Math.max(remaining[i], 1);
            data.stocks.put(positions[i], new Stock(remaining[i], capacity));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        long[] positions = new long[stocks.size()];
        int[] remaining = new int[stocks.size()];
        int[] capacities = new int[stocks.size()];
        int i = 0;
        for (Map.Entry<Long, Stock> entry : stocks.entrySet()) {
            positions[i] = entry.getKey();
            remaining[i] = entry.getValue().remaining();
            capacities[i] = entry.getValue().capacity();
            i++;
        }
        tag.putLongArray("positions", positions);
        tag.putIntArray("remaining", remaining);
        tag.putIntArray("capacities", capacities);
        return tag;
    }

    @Nullable
    public Stock get(BlockPos pos) {
        return stocks.get(pos.asLong());
    }

    public void put(BlockPos pos, Stock stock) {
        stocks.put(pos.asLong(), stock);
        setDirty();
    }

    public void clear(BlockPos pos) {
        if (stocks.remove(pos.asLong()) != null) {
            setDirty();
        }
    }
}
