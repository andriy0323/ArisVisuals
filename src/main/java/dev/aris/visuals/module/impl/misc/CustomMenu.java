package dev.aris.visuals.module.impl.misc;

import dev.aris.visuals.module.Module;
import dev.aris.visuals.module.ModuleCategory;
import dev.aris.visuals.module.setting.BooleanSetting;

public class CustomMenu extends Module {
    public final BooleanSetting pauseBlur = register(new BooleanSetting("Blur Pause", true));
    public final BooleanSetting glowAccent = register(new BooleanSetting("Aris Accent", true));

    public CustomMenu() {
        super("Custom Pause", "Aris-styled pause menu and ESC overlay.", ModuleCategory.MISC);
        setEnabled(true);
    }
}
