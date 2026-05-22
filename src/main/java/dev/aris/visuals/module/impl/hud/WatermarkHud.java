package dev.aris.visuals.module.impl.hud;

import dev.aris.visuals.module.setting.BooleanSetting;
import dev.aris.visuals.util.ColorUtil;
import dev.aris.visuals.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;

public class WatermarkHud extends HudElement {
    public final BooleanSetting rainbow = register(new BooleanSetting("Rainbow", true));
    public final BooleanSetting twoLine = register(new BooleanSetting("Two Line", false));

    public WatermarkHud() {
        super("Watermark", "Aris logo / mod tag in the top corner.", 4, 4);
        setEnabled(true);
    }

    @Override
    public String text() {
        return "Aris";
    }

    @Override
    public void onRenderHud(DrawContext ctx, float tickDelta) {
        String left = "Aris";
        String right = " Visuals";
        int px = x.getInt();
        int py = y.getInt();
        int color = rainbow.getValue()
                ? ColorUtil.rainbow(0, 0.85F, 1.0F)
                : textColor.getValue();
        int w = RenderUtil.textWidth(left + right) + padding() * 2;
        int h = RenderUtil.textHeight() + padding() * 2;
        if (background.getValue()) {
            RenderUtil.rect(ctx, px, py, w, h, backgroundColor());
        }
        RenderUtil.drawText(ctx, left, px + padding(), py + padding(), color, shadow.getValue());
        RenderUtil.drawText(ctx, right,
                px + padding() + RenderUtil.textWidth(left), py + padding(),
                textColor.getValue(), shadow.getValue());
    }

    @Override
    public int width() {
        return RenderUtil.textWidth("Aris Visuals") + padding() * 2;
    }
}
