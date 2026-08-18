package com.messer.fisharecool.fabric.client;

import com.messer.fisharecool.fluids.ModFluids;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

public final class FishAreCoolFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ResourceLocation still = ResourceLocation.withDefaultNamespace("block/water_still");
        ResourceLocation flowing = ResourceLocation.withDefaultNamespace("block/water_flow");

        FluidRenderHandlerRegistry.INSTANCE.register(
                ModFluids.MINING_WATER.get(), ModFluids.FLOWING_MINING_WATER.get(),
                new SimpleFluidRenderHandler(still, flowing, 0x636672));

        FluidRenderHandlerRegistry.INSTANCE.register(
                ModFluids.GLOWING_MINING_WATER.get(), ModFluids.FLOWING_GLOWING_MINING_WATER.get(),
                new SimpleFluidRenderHandler(still, flowing, 0x2BE8D9));

        FluidRenderHandlerRegistry.INSTANCE.register(
                ModFluids.NETHER_MINING_WATER.get(), ModFluids.FLOWING_NETHER_MINING_WATER.get(),
                new SimpleFluidRenderHandler(still, flowing, 0xFF6A2B));

        BlockRenderLayerMap.INSTANCE.putFluids(RenderType.translucent(),
                ModFluids.MINING_WATER.get(), ModFluids.FLOWING_MINING_WATER.get(),
                ModFluids.GLOWING_MINING_WATER.get(), ModFluids.FLOWING_GLOWING_MINING_WATER.get(),
                ModFluids.NETHER_MINING_WATER.get(), ModFluids.FLOWING_NETHER_MINING_WATER.get());
    }
}
