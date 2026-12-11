package com.buildwithoutreason.villagersalive.shared;

import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.LoadingModList;

@Mod("villagersalive")
public final class NeoForgeBundle {
    private static Variant variant() {
        String minecraft = LoadingModList.get().getModFileById("minecraft").getMods().stream()
                .filter(mod -> mod.getModId().equals("minecraft")).findFirst().orElseThrow()
                .getVersion().toString();
        return Variant.load("neoforge", minecraft);
    }

    public NeoForgeBundle() {
        variant().initialize(FMLPaths.CONFIGDIR.get());
    }

    public static final class Mixins extends VariantMixins {
        public Mixins() { super(variant()); }
    }
}
