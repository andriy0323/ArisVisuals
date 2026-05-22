package dev.aris.visuals.module.impl.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;

public class PingHud extends HudElement {
    public PingHud() {
        super("Ping", "Latency to the current server.", 4, 88);
    }

    @Override
    public String text() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getNetworkHandler() == null || mc.player == null) return "Ping: -";
        PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        if (e == null) return "Ping: -";
        return "Ping: " + e.getLatency() + "ms";
    }
}
