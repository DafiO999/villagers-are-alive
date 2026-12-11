package com.buildwithoutreason.villagersalive.shared;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import org.spongepowered.asm.mixin.MixinEnvironment.Side;

record Variant(String name, List<String> mixins, List<String> clientMixins, List<String> serverMixins) {
    static Variant load(String loader, String minecraft) {
        String resource = "/villagersalive-" + loader + "-variants.properties";
        Properties catalog = new Properties();
        try (InputStream stream = Variant.class.getResourceAsStream(resource)) {
            if (stream == null) throw new IllegalStateException("Missing " + resource);
            catalog.load(stream);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read " + resource, exception);
        }
        String name = catalog.getProperty(minecraft);
        if (name == null) {
            throw new IllegalStateException("Villagers Are Alive has no " + loader + " implementation for Minecraft " + minecraft);
        }
        return new Variant(name, readMixins(catalog, minecraft + ".mixins"),
                readMixins(catalog, minecraft + ".client"), readMixins(catalog, minecraft + ".server"));
    }

    private static List<String> readMixins(Properties catalog, String key) {
        String names = catalog.getProperty(key, "");
        return names.isEmpty() ? List.of() : List.of(names.split(","));
    }

    List<String> mixinsFor(Side side) {
        List<String> active = new ArrayList<>(mixins);
        if (side == Side.CLIENT) active.addAll(clientMixins);
        if (side == Side.SERVER) active.addAll(serverMixins);
        return active.stream().map(mixin -> name + "." + mixin).toList();
    }

    void initialize(Path configDirectory) {
        String entry = "com.buildwithoutreason.villagersalive.variant." + name + ".VillagersAlive";
        try {
            Class.forName(entry).getMethod("initialize", Path.class).invoke(null, configDirectory);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not initialize " + entry, exception);
        }
    }
}
