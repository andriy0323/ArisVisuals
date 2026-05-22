package dev.aris.visuals.module.impl.visual;

import dev.aris.visuals.module.Module;
import dev.aris.visuals.module.ModuleCategory;
import dev.aris.visuals.module.setting.NumberSetting;
import dev.aris.visuals.module.setting.BooleanSetting;

/**
 * Adjusts the held-item view position. Consumed in
 * {@link dev.aris.visuals.mixin.GameRendererMixin} (no first-person item draw mixin yet —
 * placeholder for future expansion).
 */
public class ViewModel extends Module {
    public final NumberSetting offsetX = register(new NumberSetting("Offset X", 0.0, -1.0, 1.0, 0.05));
    public final NumberSetting offsetY = register(new NumberSetting("Offset Y", 0.0, -1.0, 1.0, 0.05));
    public final NumberSetting offsetZ = register(new NumberSetting("Offset Z", 0.0, -1.0, 1.0, 0.05));
    public final NumberSetting scale = register(new NumberSetting("Scale", 1.0, 0.5, 2.0, 0.05));
    public final BooleanSetting hideOffhand = register(new BooleanSetting("Hide Offhand", false));

    public ViewModel() {
        super("View Model", "Adjusts the position and scale of the held item view.", ModuleCategory.VISUAL);
    }
}
