package dev.aris.visuals.module.impl.hud;

import dev.aris.visuals.module.setting.BooleanSetting;
import net.minecraft.client.MinecraftClient;

public class FpsHud extends HudElement {
    public final BooleanSetting prefix = register(new BooleanSetting("Show Prefix", true));

    public FpsHud() {
        super("FPS", "Current frame-rate counter.", 4, 18);
        setEnabled(true);
    }

    @Override
    public String text() {
        int fps = MinecraftClient.getInstance().getCurrentFps();
        return prefix.getValue() ? ("FPS: " + fps) : Integer.toString(fps);
    }
}
