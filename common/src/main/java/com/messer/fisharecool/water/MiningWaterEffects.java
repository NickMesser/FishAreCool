package com.messer.fisharecool.water;

import dev.architectury.event.events.common.TickEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/**
 * Small perks for hauling mining water home: standing in glowing mining water
 * grants a short Haste, and nether mining water keeps the fire off you.
 */
public final class MiningWaterEffects {
    public static void register() {
        TickEvent.PLAYER_POST.register(player -> {
            if (player.level().isClientSide() || player.tickCount % 20 != 0) {
                return;
            }
            MiningWaterFamily family = MiningWaterFamily.of(player.level().getFluidState(player.blockPosition()));
            if (family == MiningWaterFamily.GLOWING) {
                player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 20 * 10, 0, true, false, true));
            } else if (family == MiningWaterFamily.NETHER) {
                player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * 10, 0, true, false, true));
            }
        });
    }

    private MiningWaterEffects() {
    }
}
