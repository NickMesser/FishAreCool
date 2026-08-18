package com.messer.fisharecool.enchant;

import com.messer.fisharecool.FishAreCool;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/**
 * Keys for the data-driven rod enchantments (data/fisharecool/enchantment).
 * Their gameplay lives in MiningWaterFishing; these helpers just read levels.
 */
public final class ModEnchantments {
    public static final ResourceKey<Enchantment> VEIN_FISHING =
            ResourceKey.create(Registries.ENCHANTMENT, FishAreCool.id("vein_fishing"));
    public static final ResourceKey<Enchantment> PROSPECTORS_LUCK =
            ResourceKey.create(Registries.ENCHANTMENT, FishAreCool.id("prospectors_luck"));
    public static final ResourceKey<Enchantment> PRESERVATION =
            ResourceKey.create(Registries.ENCHANTMENT, FishAreCool.id("preservation"));

    public static int level(ServerLevel level, ItemStack stack, ResourceKey<Enchantment> key) {
        if (stack.isEmpty()) {
            return 0;
        }
        return level.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                .getHolder(key)
                .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack))
                .orElse(0);
    }

    private ModEnchantments() {
    }
}
