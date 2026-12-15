package com.example.nirvanadealer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Простой JSON-конфиг: config/nirvanadealerexpansion.json
 * (замена NeoForge ModConfigSpec, которого в Fabric нет).
 */
public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static boolean normalVillagerTrades = true;
    private static boolean golemReaction = true;
    private static int golemAngerDurationTicks = 600;

    private Config() {
    }

    /** Add rotating Nirvana buy offers to eligible villagers without replacing vanilla/modded offers. */
    public static boolean normalVillagerTrades() {
        return normalVillagerTrades;
    }

    /** Nearby iron golems become hostile to the player after a completed Nirvana villager trade. */
    public static boolean golemReaction() {
        return golemReaction;
    }

    /** How long, in ticks, iron golems remain angry after a Nirvana trade (20..12000). */
    public static int golemAngerDurationTicks() {
        return golemAngerDurationTicks;
    }

    public static void load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve(NirvanaDealerMod.MOD_ID + ".json");
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                JsonElement root = JsonParser.parseReader(reader);
                if (root.isJsonObject()) {
                    JsonObject o = root.getAsJsonObject();
                    normalVillagerTrades = readBoolean(o, "normalVillagerTrades", true);
                    golemReaction = readBoolean(o, "golemReaction", true);
                    golemAngerDurationTicks = Math.max(20, Math.min(12000, readInt(o, "golemAngerDurationTicks", 600)));
                }
            } catch (Exception e) {
                System.err.println("[" + NirvanaDealerMod.MOD_ID + "] Failed to read config, using defaults: " + e);
            }
        }
        save(path); // перезаписываем, чтобы добавить недостающие ключи и нормализовать значения
    }

    private static void save(Path path) {
        JsonObject o = new JsonObject();
        o.addProperty("normalVillagerTrades", normalVillagerTrades);
        o.addProperty("golemReaction", golemReaction);
        o.addProperty("golemAngerDurationTicks", golemAngerDurationTicks);
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(o, writer);
            }
        } catch (IOException e) {
            System.err.println("[" + NirvanaDealerMod.MOD_ID + "] Failed to write config: " + e);
        }
    }

    private static boolean readBoolean(JsonObject o, String key, boolean def) {
        try {
            return o.has(key) ? o.get(key).getAsBoolean() : def;
        } catch (RuntimeException e) {
            return def;
        }
    }

    private static int readInt(JsonObject o, String key, int def) {
        try {
            return o.has(key) ? o.get(key).getAsInt() : def;
        } catch (RuntimeException e) {
            return def;
        }
    }
}
