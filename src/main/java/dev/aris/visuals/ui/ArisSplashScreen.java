package dev.aris.visuals.ui;

import dev.aris.visuals.ArisVisuals;
import dev.aris.visuals.util.ColorUtil;
import dev.aris.visuals.util.RenderUtil;
import dev.aris.visuals.util.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * One-shot splash shown right before the {@link ArisTitleScreen} on cold-start.
 * Plays an animated spinner + progress bar that fills over ~1.6 seconds, then
 * transitions to the title screen. Skips on click or any key.
 */
public class ArisSplashScreen extends Screen {

    private static final long DURATION_MS = 1700;
    private long openedAt;
    private boolean handedOff = false;

    public ArisSplashScreen() {
        super(Text.literal("Aris Visuals"));
    }

    @Override
    protected void init() {
        super.init();
        openedAt = System.currentTimeMillis();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private float progress() {
        long elapsed = System.currentTimeMillis() - openedAt;
        return Math.max(0f, Math.min(1f, elapsed / (float) DURATION_MS));
    }

    private void handoff() {
        if (handedOff) return;
        handedOff = true;
        this.client.setScreen(new ArisTitleScreen());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long elapsed = System.currentTimeMillis() - openedAt;
        float p = progress();

        // backdrop
        ctx.fillGradient(0, 0, this.width, this.height,
                ColorUtil.argb(255, 12,  4, 28),
                ColorUtil.argb(255,  3,  1, 12));

        // animated grid
        int spacing = 22;
        int offset = (int) ((elapsed / 50L) % spacing);
        int gridColor = ColorUtil.argb(40, 120, 60, 220);
        for (int x = offset; x < this.width; x += spacing) ctx.fill(x, 0, x + 1, this.height, gridColor);
        for (int y = offset; y < this.height; y += spacing) ctx.fill(0, y, this.width, y + 1, gridColor);

        // central glow
        int cx = this.width / 2;
        int cy = this.height / 2;
        float pulse = (float) (0.5 + 0.5 * Math.sin(elapsed / 220.0));
        for (int i = 6; i >= 1; i--) {
            int a = (int) (12 + 22 * pulse);
            ctx.fillGradient(
                    cx - 180 - i * 6, cy - 70 - i * 6,
                    cx + 180 + i * 6, cy + 30 + i * 6,
                    ColorUtil.argb(a, 168, 80, 255),
                    ColorUtil.argb(0, 0, 0, 0));
        }

        // logo
        int accent = Theme.pulseAccent();
        ctx.getMatrices().push();
        ctx.getMatrices().translate(cx, cy - 30, 0);
        ctx.getMatrices().scale(3.4F, 3.4F, 1.0F);
        RenderUtil.drawCenteredText(ctx, "ARIS", 0, -8, accent, true);
        ctx.getMatrices().pop();

        ctx.getMatrices().push();
        ctx.getMatrices().translate(cx, cy - 5, 0);
        ctx.getMatrices().scale(1.3F, 1.3F, 1.0F);
        RenderUtil.drawCenteredText(ctx, "V I S U A L S", 0, 0, Theme.TEXT, true);
        ctx.getMatrices().pop();

        // rotating dots spinner
        int spinnerR = 14;
        int spinnerY = cy + 28;
        int dots = 10;
        double rot = elapsed / 80.0;
        for (int i = 0; i < dots; i++) {
            double angle = rot + i * (Math.PI * 2 / dots);
            int dx = (int) (Math.cos(angle) * spinnerR);
            int dy = (int) (Math.sin(angle) * spinnerR);
            int alpha = (int) (60 + 195 * (i / (float) dots));
            int color = ColorUtil.withAlpha(accent, Math.min(255, alpha));
            ctx.fill(cx + dx - 1, spinnerY + dy - 1, cx + dx + 2, spinnerY + dy + 2, color);
        }

        // progress bar
        int barW = 220;
        int barH = 4;
        int barX = cx - barW / 2;
        int barY = cy + 56;
        RenderUtil.rect(ctx, barX, barY, barW, barH, ColorUtil.argb(220, 30, 16, 56));
        RenderUtil.gradientH(ctx, barX, barY, (int) (barW * p), barH, Theme.ACCENT_DIM, Theme.ACCENT_HI);
        RenderUtil.outline(ctx, barX, barY, barW, barH, Theme.OUTLINE);

        // tagline
        String stage;
        if (p < 0.3f)      stage = "Initializing modules\u2026";
        else if (p < 0.6f) stage = "Loading config\u2026";
        else if (p < 0.9f) stage = "Wiring renderers\u2026";
        else               stage = "Ready";
        RenderUtil.drawCenteredText(ctx, stage, cx, barY + barH + 6, Theme.TEXT_DIM, true);

        // footer
        RenderUtil.drawCenteredText(ctx, "v" + ArisVisuals.VERSION + "  \u00B7  click to skip",
                cx, this.height - 14, Theme.TEXT_OFF, true);

        if (p >= 1f) handoff();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        handoff();
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        handoff();
        return true;
    }
}
