package com.buildwithoutreason.villagersalive.neoforge;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;

@Mod(VillagersAlive.ID)
public final class VillagersAliveNeoForge {
    public VillagersAliveNeoForge() {
        VillagersAlive.initialize(FMLPaths.CONFIGDIR.get());
    }
}
