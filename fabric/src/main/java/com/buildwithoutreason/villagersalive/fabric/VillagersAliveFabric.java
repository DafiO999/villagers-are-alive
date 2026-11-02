package com.buildwithoutreason.villagersalive.fabric;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class VillagersAliveFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        VillagersAlive.initialize(FabricLoader.getInstance().getConfigDir());
    }
}
