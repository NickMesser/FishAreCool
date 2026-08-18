package com.messer.fisharecool.water;

import com.messer.fisharecool.fluids.ModFluids;
import dev.architectury.event.events.common.TickEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/**
 * Small perk for hauling glowing mining water home: standing in it grants a
 * short Haste effect, so a pond of it at your base doubles as a mining buff.
 */
public final class MiningWaterEffects {
    public static void register() {
        TickEvent.PLAYER_POST.register(player -> {
            if (player.level().isClientSide() || player.tickCount % 20 != 0) {
                return;
            }
            if (ModFluids.isGlowingMiningWater(player.level().getFluidState(player.blockPosition()))) {
                player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 20 * 10, 0, true, false, true));
            }
        });
    }

    private MiningWaterEffects() {
    }
}
