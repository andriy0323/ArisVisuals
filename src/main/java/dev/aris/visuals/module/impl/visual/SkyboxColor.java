package dev.aris.visuals.module.impl.visual;

import dev.aris.visuals.module.Module;
import dev.aris.visuals.module.ModuleCategory;
import dev.aris.visuals.module.setting.ColorSetting;
import dev.aris.visuals.util.ColorUtil;

/**
 * Re-tints the sky / fog using a user-chosen colour. Consumed inside
 * {@link dev.aris.visuals.mixin.BackgroundRendererMixin}.
 */
public class SkyboxColor extends Module {
    public final ColorSetting color = register(new ColorSetting("Color", ColorUtil.argb(255, 30, 30, 60)));

    public SkyboxColor() {
        super("Skybox Color", "Tints the sky / fog with a custom color.", ModuleCategory.VISUAL);
    }
}
