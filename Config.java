package dev.hollow;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/** config/hollowwendigo.properties, read when the game starts. */
public final class Config {
    public static int spawnIntervalSeconds = 5, maxPerPlayer = 1, health = 300, damage = 18,
            chaseSeconds = 60, calmMinMinutes = 3, calmMaxMinutes = 5;

    static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("hollowwendigo.properties");
        try {
            if (Files.notExists(file)) {
                Files.writeString(file, """
                        # Restart the game after editing
                        spawn_interval_seconds=5
                        max_per_player=1
                        health=300
                        damage=18
                        chase_seconds=60
                        calm_min_minutes=3
                        calm_max_minutes=5
                        """);
                return;
            }
            Properties p = new Properties();
            try (var reader = Files.newBufferedReader(file)) { p.load(reader); }
            spawnIntervalSeconds = read(p, "spawn_interval_seconds", spawnIntervalSeconds, 1);
            maxPerPlayer = read(p, "max_per_player", maxPerPlayer, 0);
            health = read(p, "health", health, 1);
            damage = read(p, "damage", damage, 0);
            chaseSeconds = read(p, "chase_seconds", chaseSeconds, 5);
            calmMinMinutes = read(p, "calm_min_minutes", calmMinMinutes, 0);
            calmMaxMinutes = Math.max(calmMinMinutes, read(p, "calm_max_minutes", calmMaxMinutes, 0));
        } catch (IOException e) {
            System.err.println("[hollowwendigo] Could not read config: " + e);
        }
    }

    private static int read(Properties p, String key, int fallback, int min) {
        try {
            return Math.max(min, Integer.parseInt(p.getProperty(key, "").trim()));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
