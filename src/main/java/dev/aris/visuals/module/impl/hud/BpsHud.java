package dev.aris.visuals.module.impl.hud;

import dev.aris.visuals.module.setting.BooleanSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;

public class BpsHud extends HudElement {
    public final BooleanSetting ignoreVertical = register(new BooleanSetting("Ignore Vertical", true));

    public BpsHud() {
        super("BPS", "Movement speed in blocks per second.", 4, 74);
    }

    @Override
    public String text() {
        PlayerEntity p = MinecraftClient.getInstance().player;
        if (p == null) return "BPS: 0.0";
        double dx = p.getX() - p.prevX;
        double dz = p.getZ() - p.prevZ;
        double dy = p.getY() - p.prevY;
        double v = ignoreVertical.getValue()
                ? Math.sqrt(dx * dx + dz * dz)
                : Math.sqrt(dx * dx + dy * dy + dz * dz);
        return String.format("BPS: %.2f", v * 20.0);
    }
}
