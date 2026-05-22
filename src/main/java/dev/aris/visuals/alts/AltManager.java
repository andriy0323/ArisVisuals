package dev.aris.visuals.alts;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.aris.visuals.ArisVisuals;
import dev.aris.visuals.mixin.MinecraftClientAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.Session;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * In-memory list of {@link Alt}s persisted to {@code aris-visuals/alts.json}.
 * Provides one-click <em>offline-mode</em> session swap — useful for changing
 * your displayed nickname in singleplayer / LAN / cracked servers without
 * restarting the launcher.
 *
 * <p>Online (Mojang/Microsoft) authentication is intentionally <strong>not</strong>
 * implemented — that requires browser-based OAuth and is out of scope for a
 * cosmetic client mod.</p>
 */
public final class AltManager {
    public static final AltManager INSTANCE = new AltManager();

    private static final Path FILE = Paths.get("aris-visuals", "alts.json");

    private final List<Alt> alts = new ArrayList<>();
    private boolean loaded = false;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private AltManager() {}

    public List<Alt> getAlts() {
        if (!loaded) load();
        return alts;
    }

    public void add(Alt alt) {
        getAlts();
        alts.removeIf(a -> a.getName().equalsIgnoreCase(alt.getName()));
        alts.add(alt);
        save();
    }

    public void remove(Alt alt) {
        getAlts();
        alts.remove(alt);
        save();
    }

    public void rename(Alt alt, String newName) {
        getAlts();
        alt.setName(newName);
        save();
    }

    /**
     * Applies an alt as the active session — affects player name shown in tab,
     * skin lookup result, and the username sent on join. Takes effect
     * immediately for new connections; does not retroactively change the
     * username on an already-joined server.
     */
    public boolean login(Alt alt) {
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            UUID uuid = alt.getUuid() != null ? alt.getUuid() : Alt.offlineUuid(alt.getName());
            Session session = new Session(
                    alt.getName(),
                    uuid,
                    "0", // access token
                    Optional.empty(), // clientId
                    Optional.empty(), // xuid
                    Session.AccountType.LEGACY
            );
            ((MinecraftClientAccessor) (Object) mc).aris$setSession(session);
            alt.markUsed();
            save();
            ArisVisuals.LOGGER.info("[AltManager] switched session to {} ({})", alt.getName(), uuid);
            return true;
        } catch (Throwable t) {
            ArisVisuals.LOGGER.error("[AltManager] login failed", t);
            return false;
        }
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            JsonArray arr = new JsonArray();
            for (Alt a : alts) {
                JsonObject o = new JsonObject();
                o.addProperty("name", a.getName());
                o.addProperty("uuid", a.getUuid().toString());
                o.addProperty("lastUsed", a.getLastUsed());
                arr.add(o);
            }
            JsonObject root = new JsonObject();
            root.add("alts", arr);
            Files.writeString(FILE, gson.toJson(root));
        } catch (IOException e) {
            ArisVisuals.LOGGER.warn("[AltManager] save failed: {}", e.getMessage());
        }
    }

    public void load() {
        loaded = true;
        alts.clear();
        if (!Files.exists(FILE)) return;
        try {
            String src = Files.readString(FILE);
            JsonObject root = JsonParser.parseString(src).getAsJsonObject();
            JsonArray arr = root.getAsJsonArray("alts");
            if (arr == null) return;
            for (var el : arr) {
                JsonObject o = el.getAsJsonObject();
                String name = o.has("name") ? o.get("name").getAsString() : null;
                if (name == null || name.isBlank()) continue;
                UUID uuid;
                try {
                    uuid = o.has("uuid") ? UUID.fromString(o.get("uuid").getAsString())
                                         : Alt.offlineUuid(name);
                } catch (Exception ignored) {
                    uuid = Alt.offlineUuid(name);
                }
                long lu = o.has("lastUsed") ? o.get("lastUsed").getAsLong() : 0L;
                alts.add(new Alt(name, uuid, lu));
            }
        } catch (Exception e) {
            ArisVisuals.LOGGER.warn("[AltManager] load failed: {}", e.getMessage());
        }
    }
}
