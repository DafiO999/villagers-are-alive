package com.buildwithoutreason.villagersalive;

import com.buildwithoutreason.villagersalive.config.AliveConfig;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class VillagersAlive {
    public static final String ID = "villagersalive";
    public static final Logger LOGGER = LoggerFactory.getLogger(ID);
    private static final long RELOAD_CHECK_MILLIS = 5000;
    private static volatile AliveConfig config = new AliveConfig();
    private static Path configPath;
    private static FileTime loadedModification;
    private static volatile long nextReloadCheck;

    private VillagersAlive() {}

    public static void initialize(Path configDirectory) {
        configPath = configDirectory.resolve("villagersalive.json");
        config = AliveConfig.load(configPath);
        loadedModification = modification();
        nextReloadCheck = System.currentTimeMillis() + RELOAD_CHECK_MILLIS;
        LOGGER.info("Villagers Are Alive! enabled; server decisions every {} ticks", config.observationIntervalTicks);
    }

    public static AliveConfig config() { return config; }

    /** Called often from villager ticks; touches the file system at most once every five seconds. */
    public static void reloadIfChanged() {
        if (configPath == null || System.currentTimeMillis() < nextReloadCheck) return;
        synchronized (VillagersAlive.class) {
            long now = System.currentTimeMillis();
            if (now < nextReloadCheck) return;
            nextReloadCheck = now + RELOAD_CHECK_MILLIS;
            if (!config.reloadOnChange) return;
            FileTime modified = modification();
            if (modified == null || modified.equals(loadedModification)) return;
            loadedModification = modified;
            try {
                config = AliveConfig.read(configPath);
                LOGGER.info("Reloaded {}", configPath);
            } catch (Exception exception) {
                LOGGER.error("Ignoring invalid edit to {}; keeping the previous settings.", configPath, exception);
            }
        }
    }

    private static FileTime modification() {
        try { return Files.exists(configPath) ? Files.getLastModifiedTime(configPath) : null; }
        catch (Exception exception) { return null; }
    }
}
