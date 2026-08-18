package com.messer.fisharecool.items;

import com.messer.fisharecool.FishAreCool;
import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(FishAreCool.MOD_ID, Registries.CREATIVE_MODE_TAB);

    public static final RegistrySupplier<CreativeModeTab> FISH_ARE_COOL = TABS.register("fisharecool",
            () -> CreativeTabRegistry.create(
                    Component.translatable("itemGroup.fisharecool"),
                    () -> new ItemStack(ModItems.MINING_WATER_BUCKET.get())));

    public static void register() {
        TABS.register();
    }

    private ModCreativeTabs() {
    }
}
