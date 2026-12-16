package com.kodari.shieldstunner;

import net.fabricmc.api.ModInitializer;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class ShieldStunner implements ModInitializer {
    private static final float DEFAULT_STUN_DURATION_SECONDS = 5.0F;
    private static final Path CONFIG_FILE = Path.of(System.getProperty("user.dir"), "config", "shieldstunner.properties");
    private static volatile float stunDurationSeconds = DEFAULT_STUN_DURATION_SECONDS;

    @Override
    public void onInitialize() {
        try {
            loadConfig();
        } catch (IOException exception) {
            System.getLogger(ShieldStunner.class.getName()).log(System.Logger.Level.WARNING, "Unable to load Shield Stunner config; using the default duration.", exception);
        }
    }

    public static float getStunDurationSeconds() {
        return stunDurationSeconds;
    }

    private static void loadConfig() throws IOException {
        Properties properties = new Properties();
        if (Files.exists(CONFIG_FILE)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_FILE, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
        } else {
            Files.createDirectories(CONFIG_FILE.getParent());
            properties.setProperty("stunDurationSeconds", Float.toString(DEFAULT_STUN_DURATION_SECONDS));
            try (Writer writer = Files.newBufferedWriter(CONFIG_FILE, StandardCharsets.UTF_8)) {
                properties.store(writer, "Shield Stunner settings. Duration is in seconds (0 to 60).");
            }
        }

        try {
            float configuredDuration = Float.parseFloat(properties.getProperty("stunDurationSeconds", Float.toString(DEFAULT_STUN_DURATION_SECONDS)).trim());
            if (Float.isFinite(configuredDuration) && configuredDuration >= 0.0F && configuredDuration <= 60.0F) {
                stunDurationSeconds = configuredDuration;
            }
        } catch (NumberFormatException ignored) {
            stunDurationSeconds = DEFAULT_STUN_DURATION_SECONDS;
        }
    }
}