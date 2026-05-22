package dev.aris.visuals.ui.widget;

import dev.aris.visuals.util.Anim;
import dev.aris.visuals.util.ColorUtil;
import dev.aris.visuals.util.RenderUtil;
import dev.aris.visuals.util.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

/**
 * Aris-styled button: dark purple panel with neon outline, pulsing glow on
 * hover, soft inner gradient, click sound. Drop-in replacement for vanilla
 * {@link ButtonWidget} — uses the same press handler.
 */
public class NeonButton extends ButtonWidget {
    private float hoverT = 0f;

    public NeonButton(int x, int y, int w, int h, Text label, PressAction action) {
        super(x, y, w, h, label, action, ButtonWidget.DEFAULT_NARRATION_SUPPLIER);
    }

    @Override
    protected void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Anim.tick();
        boolean hover = isHovered();
        hoverT = Anim.ease(hoverT, hover ? 1f : 0f, 12f);

        int x = getX(), y = getY(), w = getWidth(), h = getHeight();

        // glow halo grows with hover
        int halo = ColorUtil.withAlpha(Theme.ACCENT, (int) (90 * hoverT));
        RenderUtil.outline(ctx, x - 2, y - 2, w + 4, h + 4, halo);
        RenderUtil.outline(ctx, x - 3, y - 3, w + 6, h + 6, ColorUtil.withAlpha(Theme.ACCENT, (int) (40 * hoverT)));

        // panel body — vertical gradient that shifts on hover
        int top = ColorUtil.lerp(Theme.PANEL_LIGHT, Theme.PANEL_HOVER, hoverT);
        int bot = ColorUtil.lerp(Theme.PANEL, Theme.PANEL_LIGHT, hoverT);
        ctx.fillGradient(x, y, x + w, y + h, top, bot);

        // outline
        int outline = ColorUtil.lerp(Theme.OUTLINE, Theme.pulseAccent(), hoverT);
        RenderUtil.roundOutline(ctx, x, y, w, h, outline);

        // accent left edge — animated width
        int barW = (int) (1 + 2 * hoverT);
        ctx.fill(x, y, x + barW, y + h, Theme.pulseAccent());

        // text — slight shift right on hover for depth
        int textShift = (int) (hoverT * 2);
        int textColor = active ? 0xFFFFFFFF : 0xFF8A82A8;
        int textX = x + w / 2 + textShift;
        int textY = y + (h - RenderUtil.textHeight()) / 2 + 1;
        RenderUtil.drawCenteredText(ctx, getMessage().getString(), textX, textY, textColor, true);
    }

    @Override
    public void onPress() {
        playClickSound();
        super.onPress();
    }

    private static void playClickSound() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options.getSoundVolume(net.minecraft.sound.SoundCategory.MASTER) > 0f) {
            mc.getSoundManager().play(
                    PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK.value(), 1.2f, 0.6f));
        }
    }
}
