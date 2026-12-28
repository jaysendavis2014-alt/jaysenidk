package dev.minephone.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;

/** JSON persistence in config/minephone/. */
public final class Store {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static Path dir() {
        return FabricLoader.getInstance().getConfigDir().resolve("minephone");
    }

    public static <T> T load(String name, Type type, T fallback) {
        Path file = dir().resolve(name);
        if (!Files.exists(file)) return fallback;
        try {
            T value = GSON.fromJson(Files.readString(file), type);
            return value == null ? fallback : value;
        } catch (IOException | JsonParseException e) {
            System.err.println("[MinePhone] could not load " + name + ": " + e.getMessage());
            return fallback;
        }
    }

    public static void save(String name, Object value) {
        try {
            Files.createDirectories(dir());
            Files.writeString(dir().resolve(name), GSON.toJson(value));
        } catch (IOException e) {
            System.err.println("[MinePhone] could not save " + name + ": " + e.getMessage());
        }
    }
}
