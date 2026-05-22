package dev.aris.visuals.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.aris.visuals.ArisVisuals;
import dev.aris.visuals.module.Module;
import dev.aris.visuals.module.ModuleManager;
import dev.aris.visuals.module.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigManager {
    public static final ConfigManager INSTANCE = new ConfigManager();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path configFile = FabricLoader.getInstance().getConfigDir()
            .resolve("arisvisuals.json");

    public void load() {
        try {
            if (!Files.exists(configFile)) return;
            String json = Files.readString(configFile);
            JsonObject root = GSON.fromJson(json, JsonObject.class);
            if (root == null) return;
            for (Module m : ModuleManager.INSTANCE.getModules()) {
                if (!root.has(m.getName())) continue;
                JsonObject mod = root.getAsJsonObject(m.getName());
                if (mod.has("enabled")) m.setEnabled(mod.get("enabled").getAsBoolean());
                if (mod.has("key")) m.setKeyCode(mod.get("key").getAsInt());
                if (mod.has("settings")) {
                    JsonObject settings = mod.getAsJsonObject("settings");
                    for (Setting<?> s : m.getSettings()) {
                        if (settings.has(s.getName())) {
                            JsonElement el = settings.get(s.getName());
                            try { s.deserialize(el); } catch (Exception ignored) {}
                        }
                    }
                }
            }
            ArisVisuals.LOGGER.info("[ArisVisuals] config loaded from {}", configFile);
        } catch (Exception e) {
            ArisVisuals.LOGGER.warn("[ArisVisuals] failed to load config: {}", e.toString());
        }
    }

    public void save() {
        try {
            JsonObject root = new JsonObject();
            for (Module m : ModuleManager.INSTANCE.getModules()) {
                JsonObject mod = new JsonObject();
                mod.addProperty("enabled", m.isEnabled());
                mod.addProperty("key", m.getKeyCode());
                JsonObject settings = new JsonObject();
                for (Setting<?> s : m.getSettings()) {
                    try { settings.add(s.getName(), s.serialize()); } catch (Exception ignored) {}
                }
                mod.add("settings", settings);
                root.add(m.getName(), mod);
            }
            Files.writeString(configFile, GSON.toJson(root));
        } catch (IOException e) {
            ArisVisuals.LOGGER.warn("[ArisVisuals] failed to save config: {}", e.toString());
        }
    }
}
