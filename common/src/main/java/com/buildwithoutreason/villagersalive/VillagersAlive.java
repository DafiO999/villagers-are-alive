package com.buildwithoutreason.villagersalive;

import com.buildwithoutreason.villagersalive.config.AliveConfig;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class VillagersAlive {
    public static final String ID = "villagersalive";
    public static final Logger LOGGER = LoggerFactory.getLogger(ID);
    private static AliveConfig config = new AliveConfig();

    private VillagersAlive() {}

    public static void initialize(Path configDirectory) {
        config = AliveConfig.load(configDirectory.resolve("villagersalive.json"));
        LOGGER.info("Villagers Are Alive! enabled; server decisions every {} ticks", config.observationIntervalTicks);
    }

    public static AliveConfig config() { return config; }
}
