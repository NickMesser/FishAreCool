package com.messer.fisharecool.water;

import java.util.HashMap;
import java.util.Map;
import java.util.function.IntSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Tracks how many resource "charges" each mining water source block has left.
 * Charges are initialised lazily the first time a block is fished from and the
 * entry is removed once the block runs dry (or is picked up by other means).
 */
public class MiningWaterChargesData extends SavedData {
    private static final String STORAGE_ID = "fisharecool_mining_water";

    private final Map<Long, Integer> charges = new HashMap<>();

    public static MiningWaterChargesData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(MiningWaterChargesData::new, MiningWaterChargesData::load, DataFixTypes.SAVED_DATA_COMMAND_STORAGE),
                STORAGE_ID);
    }

    public static MiningWaterChargesData load(CompoundTag tag, HolderLookup.Provider registries) {
        MiningWaterChargesData data = new MiningWaterChargesData();
        long[] positions = tag.getLongArray("positions");
        int[] counts = tag.getIntArray("counts");
        int size = Math.min(positions.length, counts.length);
        for (int i = 0; i < size; i++) {
            data.charges.put(positions[i], counts[i]);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        long[] positions = new long[charges.size()];
        int[] counts = new int[charges.size()];
        int i = 0;
        for (Map.Entry<Long, Integer> entry : charges.entrySet()) {
            positions[i] = entry.getKey();
            counts[i] = entry.getValue();
            i++;
        }
        tag.putLongArray("positions", positions);
        tag.putIntArray("counts", counts);
        return tag;
    }

    /**
     * Consumes one charge at the given position, initialising the pool of charges
     * via {@code initialCharges} if this block has never been fished before.
     *
     * @return the number of charges remaining after consuming (0 means depleted)
     */
    public int consume(BlockPos pos, IntSupplier initialCharges) {
        long key = pos.asLong();
        int remaining = charges.computeIfAbsent(key, k -> Math.max(1, initialCharges.getAsInt())) - 1;
        if (remaining <= 0) {
            charges.remove(key);
        } else {
            charges.put(key, remaining);
        }
        setDirty();
        return remaining;
    }

    public void clear(BlockPos pos) {
        if (charges.remove(pos.asLong()) != null) {
            setDirty();
        }
    }
}
