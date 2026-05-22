package dev.aris.visuals.module.impl.visual;

import dev.aris.visuals.module.Module;
import dev.aris.visuals.module.ModuleCategory;
import dev.aris.visuals.module.setting.NumberSetting;

/**
 * Marker module — the actual camera tilt scale is read inside
 * {@link dev.aris.visuals.mixin.GameRendererMixin}.
 */
public class NoHurtCam extends Module {
    public final NumberSetting strength = register(new NumberSetting("Strength", 0.0, 0.0, 1.0, 0.05));

    public NoHurtCam() {
        super("No HurtCam", "Disables or reduces the camera shake when taking damage.", ModuleCategory.VISUAL);
    }
}
