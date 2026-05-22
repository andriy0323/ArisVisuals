package dev.aris.visuals.module.impl.hud;

import dev.aris.visuals.module.Module;
import dev.aris.visuals.module.ModuleCategory;
import dev.aris.visuals.module.setting.BooleanSetting;
import dev.aris.visuals.module.setting.ColorSetting;
import dev.aris.visuals.module.setting.NumberSetting;
import dev.aris.visuals.ui.Draggable;
import dev.aris.visuals.util.ColorUtil;
import dev.aris.visuals.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;

public abstract class HudElement extends Module implements Draggable {
    public final NumberSetting x;
    public final NumberSetting y;
    public final BooleanSetting background = register(new BooleanSetting("Background", true));
    public final BooleanSetting shadow = register(new BooleanSetting("Text Shadow", true));
    public final ColorSetting textColor = register(new ColorSetting("Text Color", ColorUtil.argb(255, 255, 255, 255)));

    protected HudElement(String name, String description, int defaultX, int defaultY) {
        super(name, description, ModuleCategory.HUD);
        this.x = register(new NumberSetting("X", defaultX, 0, 4000, 1));
        this.y = register(new NumberSetting("Y", defaultY, 0, 4000, 1));
    }

    /** Override and return the text or content size; HudElement handles bg + draws. */
    public abstract String text();

    public int padding() {
        return 2;
    }

    public int backgroundColor() {
        return ColorUtil.argb(140, 0, 0, 0);
    }

    public int width() {
        return RenderUtil.textWidth(text()) + padding() * 2;
    }

    public int height() {
        return RenderUtil.textHeight() + padding() * 2;
    }

    @Override
    public NumberSetting xSetting() {
        return x;
    }

    @Override
    public NumberSetting ySetting() {
        return y;
    }

    @Override
    public int dragWidth() {
        return width();
    }

    @Override
    public int dragHeight() {
        return height();
    }

    @Override
    public String dragLabel() {
        return getName();
    }

    @Override
    public void renderPreview(DrawContext ctx, float tickDelta) {
        onRenderHud(ctx, tickDelta);
    }

    @Override
    public void onRenderHud(DrawContext ctx, float tickDelta) {
        String t = text();
        int px = x.getInt();
        int py = y.getInt();
        int w = RenderUtil.textWidth(t) + padding() * 2;
        int h = RenderUtil.textHeight() + padding() * 2;

        if (background.getValue()) {
            RenderUtil.rect(ctx, px, py, w, h, backgroundColor());
        }
        RenderUtil.drawText(ctx, t, px + padding(), py + padding(), textColor.getValue(), shadow.getValue());
    }
}
