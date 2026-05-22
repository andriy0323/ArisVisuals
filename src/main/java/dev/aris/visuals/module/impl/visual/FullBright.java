package dev.aris.visuals.module.impl.visual;

import dev.aris.visuals.module.Module;
import dev.aris.visuals.module.ModuleCategory;
import dev.aris.visuals.module.setting.NumberSetting;
import net.minecraft.client.option.SimpleOption;

/**
 * Raises in-game gamma to make dark areas visible. Saves and restores the
 * original gamma on enable / disable so the user's vanilla setting is preserved.
 */
public class FullBright extends Module {
    public final NumberSetting gamma = register(new NumberSetting("Gamma", 16.0, 1.0, 100.0, 0.5));

    private Double savedGamma = null;

    public FullBright() {
        super("Full Bright", "See in dark areas without potions.", ModuleCategory.VISUAL);
    }

    @Override
    public void onEnable() {
        SimpleOption<Double> opt = mc.options.getGamma();
        if (savedGamma == null) savedGamma = opt.getValue();
        opt.setValue(gamma.getValue());
    }

    @Override
    public void onDisable() {
        if (savedGamma != null) {
            mc.options.getGamma().setValue(savedGamma);
            savedGamma = null;
        }
    }

    @Override
    public void onTick() {
        SimpleOption<Double> opt = mc.options.getGamma();
        if (!opt.getValue().equals(gamma.getValue())) {
            opt.setValue(gamma.getValue());
        }
    }
}
