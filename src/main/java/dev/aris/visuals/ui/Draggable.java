package dev.aris.visuals.ui;

import dev.aris.visuals.module.setting.NumberSetting;
import net.minecraft.client.gui.DrawContext;

/**
 * Modules whose visual representation lives somewhere on the player's HUD and
 * can be moved around by the user via {@link HudEditorScreen}. Implementations
 * own the actual coordinate settings — the editor only mutates them.
 */
public interface Draggable {
    NumberSetting xSetting();
    NumberSetting ySetting();

    /** Width in pixels of the draggable footprint at this instant. */
    int dragWidth();
    /** Height in pixels of the draggable footprint at this instant. */
    int dragHeight();

    /** Render a preview at the current position. Defaults to a no-op. */
    default void renderPreview(DrawContext ctx, float tickDelta) {}

    /** Display name for the editor outline tag. */
    String dragLabel();
}
