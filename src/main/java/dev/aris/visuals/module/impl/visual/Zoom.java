package dev.aris.visuals.module.impl.visual;

import dev.aris.visuals.module.Module;
import dev.aris.visuals.module.ModuleCategory;
import dev.aris.visuals.module.setting.BooleanSetting;
import dev.aris.visuals.module.setting.ModeSetting;
import dev.aris.visuals.module.setting.NumberSetting;
import org.lwjgl.glfw.GLFW;

/**
 * Held-key style zoom. While enabled the module is "armed"; the actual FOV
 * shrink only applies while the user holds the C key (matches OptiFine behavior).
 * The render-side multiplier is consumed in {@link dev.aris.visuals.mixin.GameRendererMixin}.
 */
public class Zoom extends Module {
    public final NumberSetting amount = register(new NumberSetting("Amount", 4.0, 1.5, 10.0, 0.5));
    public final ModeSetting mode = register(new ModeSetting("Mode", "Hold to zoom or toggle once.", "Hold", "Hold", "Toggle"));
    public final BooleanSetting smooth = register(new BooleanSetting("Smooth Camera", true));
    public final BooleanSetting ease = register(new BooleanSetting("Ease Animation", true));

    private boolean zoomActive;
    private boolean prevKeyDown;
    private float currentMul = 1.0F;

    public Zoom() {
        super("Zoom", "Cinematic zoom on a held key (default C).", ModuleCategory.VISUAL);
        setEnabled(true);
    }

    @Override
    public void onTick() {
        long handle = mc.getWindow().getHandle();
        boolean down = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_C) == GLFW.GLFW_PRESS && mc.currentScreen == null;
        boolean pressed = down && !prevKeyDown;
        prevKeyDown = down;

        if (mode.is("Hold")) {
            zoomActive = down;
        } else if (pressed) {
            zoomActive = !zoomActive;
        }

        float target = zoomActive ? (float) (1.0 / amount.getValue()) : 1.0F;
        if (ease.getValue()) {
            currentMul += (target - currentMul) * 0.35F;
        } else {
            currentMul = target;
        }
    }

    /** 1.0F = no change. <1.0F = zoomed in. */
    public float getFovMultiplier() {
        return currentMul;
    }

    public boolean isZooming() {
        return Math.abs(currentMul - 1.0F) > 0.001F;
    }
}
