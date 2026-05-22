package dev.aris.visuals.module.impl.hud;

import dev.aris.visuals.module.setting.BooleanSetting;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ClockHud extends HudElement {
    public final BooleanSetting seconds = register(new BooleanSetting("Seconds", true));

    public ClockHud() {
        super("Clock", "Local real-world time.", 4, 60);
    }

    @Override
    public String text() {
        return LocalTime.now().format(DateTimeFormatter.ofPattern(seconds.getValue() ? "HH:mm:ss" : "HH:mm"));
    }
}
