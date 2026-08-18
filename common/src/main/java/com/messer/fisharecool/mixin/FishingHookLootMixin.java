package com.messer.fisharecool.mixin;

import com.messer.fisharecool.water.MiningWaterFishing;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(FishingHook.class)
public abstract class FishingHookLootMixin {

    /**
     * Swaps the vanilla fishing loot table for the mining water tables when the
     * bobber floats in mining water. Runs exactly once per successful catch,
     * which is also where the source block's resource charge gets consumed.
     */
    @ModifyArg(
            method = "retrieve",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/ReloadableServerRegistries$Holder;getLootTable(Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/world/level/storage/loot/LootTable;"
            )
    )
    private ResourceKey<LootTable> fisharecool$swapFishingLootTable(ResourceKey<LootTable> original) {
        FishingHook self = (FishingHook) (Object) this;
        if (self.level() instanceof ServerLevel serverLevel) {
            ResourceKey<LootTable> replacement = MiningWaterFishing.handleCatch(serverLevel, self.blockPosition());
            if (replacement != null) {
                return replacement;
            }
        }
        return original;
    }
}
