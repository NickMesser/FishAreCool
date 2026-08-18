package com.messer.fisharecool.items;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;

public final class ModFoodProperties {

    public static final FoodProperties COOKED_IRON_FISH = new FoodProperties.Builder()
            .nutrition(2)
            .saturationModifier(2f)
            .alwaysEdible()
            .effect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 30, 4), 1f)
            .build();

    public static final FoodProperties COOKED_GOLD_FISH = new FoodProperties.Builder()
            .nutrition(2)
            .saturationModifier(2f)
            .alwaysEdible()
            .effect(new MobEffectInstance(MobEffects.ABSORPTION, 20 * 30, 1), 1f)
            .build();

    public static final FoodProperties COOKED_REDSTONE_FISH = new FoodProperties.Builder()
            .nutrition(2)
            .saturationModifier(2f)
            .alwaysEdible()
            .effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 30, 2), 1f)
            .build();

    public static final FoodProperties COOKED_COPPER_FISH = new FoodProperties.Builder()
            .nutrition(2)
            .saturationModifier(2f)
            .alwaysEdible()
            .effect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * 30, 3), 1f)
            .build();

    public static final FoodProperties COOKED_EMERALD_FISH = new FoodProperties.Builder()
            .nutrition(2)
            .saturationModifier(2f)
            .alwaysEdible()
            .effect(new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE, 20 * 15), 1f)
            .build();

    public static final FoodProperties COOKED_LAPIS_FISH = new FoodProperties.Builder()
            .nutrition(2)
            .saturationModifier(2f)
            .alwaysEdible()
            .effect(new MobEffectInstance(MobEffects.WATER_BREATHING, 20 * 30), 1f)
            .build();

    public static final FoodProperties COOKED_DIAMOND_FISH = new FoodProperties.Builder()
            .nutrition(2)
            .saturationModifier(2f)
            .alwaysEdible()
            .effect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20 * 30, 4), 1f)
            .build();

    public static final FoodProperties COOKED_DEBRIS_FISH = new FoodProperties.Builder()
            .nutrition(2)
            .saturationModifier(2f)
            .alwaysEdible()
            .effect(new MobEffectInstance(MobEffects.CONDUIT_POWER, 20 * 30, 4), 1f)
            .build();

    public static final FoodProperties COOKED_AMETHYST_FISH = new FoodProperties.Builder()
            .nutrition(2)
            .saturationModifier(2f)
            .alwaysEdible()
            .effect(new MobEffectInstance(MobEffects.INVISIBILITY, 20 * 30), 1f)
            .build();

    public static final FoodProperties COOKED_COAL_FISH = new FoodProperties.Builder()
            .nutrition(2)
            .saturationModifier(2f)
            .alwaysEdible()
            .effect(new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 30), 1f)
            .build();

    public static final FoodProperties COOKED_QUARTZ_FISH = new FoodProperties.Builder()
            .nutrition(2)
            .saturationModifier(2f)
            .alwaysEdible()
            .effect(new MobEffectInstance(MobEffects.JUMP, 20 * 30, 2), 1f)
            .build();

    private ModFoodProperties() {
    }
}
