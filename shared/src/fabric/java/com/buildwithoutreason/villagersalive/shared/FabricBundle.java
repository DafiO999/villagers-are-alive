package com.buildwithoutreason.villagersalive.shared;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class FabricBundle implements ModInitializer {
    private static Variant variant() {
        String minecraft = FabricLoader.getInstance().getModContainer("minecraft").orElseThrow()
                .getMetadata().getVersion().getFriendlyString();
        return Variant.load("fabric", minecraft);
    }

    @Override
    public void onInitialize() {
        variant().initialize(FabricLoader.getInstance().getConfigDir());
    }

    public static final class Mixins extends VariantMixins {
        public Mixins() { super(variant()); }
    }
}
