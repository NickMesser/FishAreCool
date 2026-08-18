package com.messer.fisharecool.items;

import com.messer.fisharecool.FishAreCool;
import com.messer.fisharecool.fluids.ModFluids;
import dev.architectury.core.item.ArchitecturyBucketItem;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(FishAreCool.MOD_ID, Registries.ITEM);

    public static final RegistrySupplier<Item> IRON_FISH = fish("iron_fish");
    public static final RegistrySupplier<Item> COOKED_IRON_FISH = cookedFish("cooked_iron_fish", ModFoodProperties.COOKED_IRON_FISH);

    public static final RegistrySupplier<Item> COPPER_FISH = fish("copper_fish");
    public static final RegistrySupplier<Item> COOKED_COPPER_FISH = cookedFish("cooked_copper_fish", ModFoodProperties.COOKED_COPPER_FISH);

    public static final RegistrySupplier<Item> DIAMOND_FISH = fish("diamond_fish");
    public static final RegistrySupplier<Item> COOKED_DIAMOND_FISH = cookedFish("cooked_diamond_fish", ModFoodProperties.COOKED_DIAMOND_FISH);

    public static final RegistrySupplier<Item> REDSTONE_FISH = fish("redstone_fish");
    public static final RegistrySupplier<Item> COOKED_REDSTONE_FISH = cookedFish("cooked_redstone_fish", ModFoodProperties.COOKED_REDSTONE_FISH);

    public static final RegistrySupplier<Item> DEBRIS_FISH = fish("debris_fish");
    public static final RegistrySupplier<Item> COOKED_DEBRIS_FISH = cookedFish("cooked_debris_fish", ModFoodProperties.COOKED_DEBRIS_FISH);

    public static final RegistrySupplier<Item> EMERALD_FISH = fish("emerald_fish");
    public static final RegistrySupplier<Item> COOKED_EMERALD_FISH = cookedFish("cooked_emerald_fish", ModFoodProperties.COOKED_EMERALD_FISH);

    public static final RegistrySupplier<Item> LAPIS_FISH = fish("lapis_fish");
    public static final RegistrySupplier<Item> COOKED_LAPIS_FISH = cookedFish("cooked_lapis_fish", ModFoodProperties.COOKED_LAPIS_FISH);

    public static final RegistrySupplier<Item> QUARTZ_FISH = fish("quartz_fish");
    public static final RegistrySupplier<Item> COOKED_QUARTZ_FISH = cookedFish("cooked_quartz_fish", ModFoodProperties.COOKED_QUARTZ_FISH);

    public static final RegistrySupplier<Item> AMETHYST_FISH = fish("amethyst_fish");
    public static final RegistrySupplier<Item> COOKED_AMETHYST_FISH = cookedFish("cooked_amethyst_fish", ModFoodProperties.COOKED_AMETHYST_FISH);

    public static final RegistrySupplier<Item> COAL_FISH = fish("coal_fish");
    public static final RegistrySupplier<Item> COOKED_COAL_FISH = cookedFish("cooked_coal_fish", ModFoodProperties.COOKED_COAL_FISH);

    public static final RegistrySupplier<Item> GOLD_FISH = fish("gold_fish");
    public static final RegistrySupplier<Item> COOKED_GOLD_FISH = cookedFish("cooked_gold_fish", ModFoodProperties.COOKED_GOLD_FISH);

    public static final RegistrySupplier<Item> MINING_WATER_BUCKET = ITEMS.register("mining_water_bucket",
            () -> new ArchitecturyBucketItem(ModFluids.MINING_WATER, new Item.Properties()
                    .stacksTo(1)
                    .craftRemainder(Items.BUCKET)
                    .arch$tab(CreativeModeTabs.TOOLS_AND_UTILITIES)));

    public static final RegistrySupplier<Item> GLOWING_MINING_WATER_BUCKET = ITEMS.register("glowing_mining_water_bucket",
            () -> new ArchitecturyBucketItem(ModFluids.GLOWING_MINING_WATER, new Item.Properties()
                    .stacksTo(1)
                    .craftRemainder(Items.BUCKET)
                    .arch$tab(CreativeModeTabs.TOOLS_AND_UTILITIES)));

    public static final RegistrySupplier<Item> NETHER_MINING_WATER_BUCKET = ITEMS.register("nether_mining_water_bucket",
            () -> new ArchitecturyBucketItem(ModFluids.NETHER_MINING_WATER, new Item.Properties()
                    .stacksTo(1)
                    .craftRemainder(Items.BUCKET)
                    .arch$tab(CreativeModeTabs.TOOLS_AND_UTILITIES)));

    private static RegistrySupplier<Item> fish(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()
                .food(Foods.COD)
                .arch$tab(CreativeModeTabs.FOOD_AND_DRINKS)));
    }

    private static RegistrySupplier<Item> cookedFish(String name, FoodProperties food) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()
                .food(food)
                .arch$tab(CreativeModeTabs.FOOD_AND_DRINKS)));
    }

    public static void register() {
        ITEMS.register();
    }

    private ModItems() {
    }
}
