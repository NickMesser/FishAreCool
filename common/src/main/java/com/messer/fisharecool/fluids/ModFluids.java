package com.messer.fisharecool.fluids;

import com.messer.fisharecool.FishAreCool;
import com.messer.fisharecool.items.ModItems;
import dev.architectury.core.block.ArchitecturyLiquidBlock;
import dev.architectury.core.fluid.ArchitecturyFlowingFluid;
import dev.architectury.core.fluid.ArchitecturyFluidAttributes;
import dev.architectury.core.fluid.SimpleArchitecturyFluidAttributes;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

public final class ModFluids {
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(FishAreCool.MOD_ID, Registries.FLUID);
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(FishAreCool.MOD_ID, Registries.BLOCK);

    // convertToSource(false) is deliberate: mining water must not be duplicated like
    // vanilla water, otherwise the per-block resource charges could be farmed forever.
    public static final ArchitecturyFluidAttributes MINING_WATER_ATTRIBUTES = SimpleArchitecturyFluidAttributes
            .ofSupplier(() -> ModFluids.FLOWING_MINING_WATER, () -> ModFluids.MINING_WATER)
            .convertToSource(false)
            .color(0xA1636672)
            .sourceTexture(ResourceLocation.withDefaultNamespace("block/water_still"))
            .flowingTexture(ResourceLocation.withDefaultNamespace("block/water_flow"))
            .overlayTexture(ResourceLocation.withDefaultNamespace("block/water_overlay"))
            .blockSupplier(() -> ModFluids.MINING_WATER_BLOCK)
            .bucketItemSupplier(() -> ModItems.MINING_WATER_BUCKET);

    public static final ArchitecturyFluidAttributes GLOWING_MINING_WATER_ATTRIBUTES = SimpleArchitecturyFluidAttributes
            .ofSupplier(() -> ModFluids.FLOWING_GLOWING_MINING_WATER, () -> ModFluids.GLOWING_MINING_WATER)
            .convertToSource(false)
            .color(0xCC2BE8D9)
            .luminosity(11)
            .sourceTexture(ResourceLocation.withDefaultNamespace("block/water_still"))
            .flowingTexture(ResourceLocation.withDefaultNamespace("block/water_flow"))
            .overlayTexture(ResourceLocation.withDefaultNamespace("block/water_overlay"))
            .blockSupplier(() -> ModFluids.GLOWING_MINING_WATER_BLOCK)
            .bucketItemSupplier(() -> ModItems.GLOWING_MINING_WATER_BUCKET);

    public static final RegistrySupplier<FlowingFluid> MINING_WATER = FLUIDS.register("mining_water",
            () -> new ArchitecturyFlowingFluid.Source(MINING_WATER_ATTRIBUTES));
    public static final RegistrySupplier<FlowingFluid> FLOWING_MINING_WATER = FLUIDS.register("flowing_mining_water",
            () -> new ArchitecturyFlowingFluid.Flowing(MINING_WATER_ATTRIBUTES));

    public static final RegistrySupplier<FlowingFluid> GLOWING_MINING_WATER = FLUIDS.register("glowing_mining_water",
            () -> new ArchitecturyFlowingFluid.Source(GLOWING_MINING_WATER_ATTRIBUTES));
    public static final RegistrySupplier<FlowingFluid> FLOWING_GLOWING_MINING_WATER = FLUIDS.register("flowing_glowing_mining_water",
            () -> new ArchitecturyFlowingFluid.Flowing(GLOWING_MINING_WATER_ATTRIBUTES));

    public static final ArchitecturyFluidAttributes NETHER_MINING_WATER_ATTRIBUTES = SimpleArchitecturyFluidAttributes
            .ofSupplier(() -> ModFluids.FLOWING_NETHER_MINING_WATER, () -> ModFluids.NETHER_MINING_WATER)
            .convertToSource(false)
            .color(0xCCFF6A2B)
            .luminosity(9)
            .sourceTexture(ResourceLocation.withDefaultNamespace("block/water_still"))
            .flowingTexture(ResourceLocation.withDefaultNamespace("block/water_flow"))
            .overlayTexture(ResourceLocation.withDefaultNamespace("block/water_overlay"))
            .blockSupplier(() -> ModFluids.NETHER_MINING_WATER_BLOCK)
            .bucketItemSupplier(() -> ModItems.NETHER_MINING_WATER_BUCKET);

    public static final RegistrySupplier<FlowingFluid> NETHER_MINING_WATER = FLUIDS.register("nether_mining_water",
            () -> new ArchitecturyFlowingFluid.Source(NETHER_MINING_WATER_ATTRIBUTES));
    public static final RegistrySupplier<FlowingFluid> FLOWING_NETHER_MINING_WATER = FLUIDS.register("flowing_nether_mining_water",
            () -> new ArchitecturyFlowingFluid.Flowing(NETHER_MINING_WATER_ATTRIBUTES));

    public static final RegistrySupplier<LiquidBlock> MINING_WATER_BLOCK = BLOCKS.register("mining_water_block",
            () -> new ArchitecturyLiquidBlock(MINING_WATER, BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)));

    public static final RegistrySupplier<LiquidBlock> GLOWING_MINING_WATER_BLOCK = BLOCKS.register("glowing_mining_water_block",
            () -> new ArchitecturyLiquidBlock(GLOWING_MINING_WATER, BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
                    .lightLevel(state -> 11)));

    public static final RegistrySupplier<LiquidBlock> NETHER_MINING_WATER_BLOCK = BLOCKS.register("nether_mining_water_block",
            () -> new ArchitecturyLiquidBlock(NETHER_MINING_WATER, BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
                    .lightLevel(state -> 9)));

    public static boolean isMiningWater(FluidState state) {
        Fluid type = state.getType();
        return type == MINING_WATER.get() || type == FLOWING_MINING_WATER.get();
    }

    public static boolean isGlowingMiningWater(FluidState state) {
        Fluid type = state.getType();
        return type == GLOWING_MINING_WATER.get() || type == FLOWING_GLOWING_MINING_WATER.get();
    }

    public static boolean isNetherMiningWater(FluidState state) {
        Fluid type = state.getType();
        return type == NETHER_MINING_WATER.get() || type == FLOWING_NETHER_MINING_WATER.get();
    }

    public static boolean isAnyMiningWater(FluidState state) {
        return isMiningWater(state) || isGlowingMiningWater(state) || isNetherMiningWater(state);
    }

    public static void register() {
        FLUIDS.register();
        BLOCKS.register();
    }

    private ModFluids() {
    }
}
