package com.messer.fisharecool.neoforge;

import com.messer.fisharecool.FishAreCool;
import com.messer.fisharecool.fluids.ModFluids;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@Mod(FishAreCool.MOD_ID)
public final class FishAreCoolNeoForge {
    public FishAreCoolNeoForge(IEventBus modBus) {
        FishAreCool.init();

        // Architectury creates FluidTypes for its fluids but never registers
        // them. NeoForge only wires up client extensions (fluid textures and
        // tint) for FluidTypes found in its registry, so leaving them
        // unregistered crashes the liquid renderer with null sprites.
        DeferredRegister<FluidType> fluidTypes =
                DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, FishAreCool.MOD_ID);
        fluidTypes.register("mining_water", () -> ModFluids.MINING_WATER.get().getFluidType());
        fluidTypes.register("glowing_mining_water", () -> ModFluids.GLOWING_MINING_WATER.get().getFluidType());
        fluidTypes.register("nether_mining_water", () -> ModFluids.NETHER_MINING_WATER.get().getFluidType());
        fluidTypes.register(modBus);
    }
}
