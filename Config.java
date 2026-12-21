package com.nezevisual;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public int accent = 0xA83CFF;
    public int window = 0x0C0C12;
    public int button = 0x1E1E2A;
    public int windowAlpha = 215;

    public boolean showFps = true;
    public boolean showCoords = true;
    public boolean showKeys = true;
    public boolean animation = true;
    public boolean rounded = true;

    public int x = -1, y = -1;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("nezevisual.json");
    }

    public static Config load() {
        try {
            Path p = path();
            if (Files.exists(p)) {
                Config c = GSON.fromJson(Files.readString(p), Config.class);
                if (c != null) return c;
            }
        } catch (Exception ignored) {}
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(path(), GSON.toJson(this));
        } catch (Exception ignored) {}
    }

    public void resetColors() {
        accent = 0xA83CFF;
        window = 0x0C0C12;
        button = 0x1E1E2A;
        windowAlpha = 215;
    }
}
