package dev.aris.visuals.module.impl.visual;

import dev.aris.visuals.module.Module;
import dev.aris.visuals.module.ModuleCategory;
import dev.aris.visuals.module.setting.BooleanSetting;
import dev.aris.visuals.module.setting.ModeSetting;

/**
 * Toggles for animation presets — block placing swing, sneak animation,
 * eat animation. Visual only.
 */
public class Animations extends Module {
    public final ModeSetting swingMode = register(new ModeSetting("Swing", "Held-item swing style.", "Vanilla", "Vanilla", "Old1.7", "Smooth"));
    public final BooleanSetting fullSwing = register(new BooleanSetting("Full Swing on Place", true));
    public final BooleanSetting noShieldDelay = register(new BooleanSetting("Smooth Shield Pulse", true));

    public Animations() {
        super("Animations", "Tweaks visual animations for swings, shield, eat etc.", ModuleCategory.VISUAL);
    }
}
