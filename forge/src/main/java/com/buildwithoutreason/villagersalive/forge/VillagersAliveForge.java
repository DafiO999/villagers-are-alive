package com.buildwithoutreason.villagersalive.forge;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;

@Mod(VillagersAlive.ID)
public final class VillagersAliveForge {
    public VillagersAliveForge() {
        VillagersAlive.initialize(FMLPaths.CONFIGDIR.get());
    }
}
