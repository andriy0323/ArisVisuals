package dev.aris.visuals.alts;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.UUID;

/**
 * Single alt-account entry. Offline-mode only — stores a username and
 * (optionally) a custom UUID. No password storage, no Mojang auth.
 */
public final class Alt {
    private String name;
    /** Cached offline UUID for the name. May be overridden. */
    private UUID uuid;
    private long lastUsed;

    public Alt(String name) {
        this(name, offlineUuid(name), 0L);
    }

    public Alt(String name, UUID uuid, long lastUsed) {
        this.name = name;
        this.uuid = uuid != null ? uuid : offlineUuid(name);
        this.lastUsed = lastUsed;
    }

    public String getName() { return name; }
    public void setName(String name) {
        this.name = name;
        this.uuid = offlineUuid(name);
    }

    public UUID getUuid() { return uuid; }
    public long getLastUsed() { return lastUsed; }
    public void markUsed() { this.lastUsed = System.currentTimeMillis(); }

    /** Standard offline UUID derived from the player's name. */
    public static UUID offlineUuid(String name) {
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Alt a)) return false;
        return Objects.equals(name, a.name);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(name);
    }
}
