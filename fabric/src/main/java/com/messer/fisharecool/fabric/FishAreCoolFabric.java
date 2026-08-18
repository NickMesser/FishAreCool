package com.messer.fisharecool.fabric;

import com.messer.fisharecool.FishAreCool;
import net.fabricmc.api.ModInitializer;

public final class FishAreCoolFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        FishAreCool.init();
    }
}
