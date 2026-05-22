package dev.aris.visuals.ui;

import dev.aris.visuals.ArisVisuals;
import dev.aris.visuals.util.ColorUtil;
import dev.aris.visuals.util.RenderUtil;
import dev.aris.visuals.util.Theme;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ArisTitleScreen extends Screen {

    private long openedAt;

    public ArisTitleScreen() {
        super(Text.literal(ArisVisuals.NAME));
    }

    @Override
    protected void init() {
        super.init();
        openedAt = System.currentTimeMillis();

        int btnW = 200;
        int btnH = 20;
        int cx = this.width / 2 - btnW / 2;
        int cy = this.height / 2 - 20;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Singleplayer"),
                b -> this.client.setScreen(new SelectWorldScreen(this))
        ).dimensions(cx, cy, btnW, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Multiplayer"),
                b -> this.client.setScreen(new MultiplayerScreen(this))
        ).dimensions(cx, cy + 24, btnW, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Options"),
                b -> this.client.setScreen(new OptionsScreen(this, this.client.options))
        ).dimensions(cx, cy + 48, btnW / 2 - 2, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Quit"),
                b -> this.client.scheduleStop()
        ).dimensions(cx + btnW / 2 + 2, cy + 48, btnW / 2 - 2, btnH).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // dark gradient backdrop
        ctx.fillGradient(0, 0, this.width, this.height,
                ColorUtil.argb(255, 14,  6, 32),
                ColorUtil.argb(255,  4,  2, 14));

        // animated grid lines
        long elapsed = System.currentTimeMillis() - openedAt;
        int spacing = 22;
        int offset = (int) ((elapsed / 60L) % spacing);
        int gridColor = ColorUtil.argb(50, 130, 70, 220);
        for (int x = offset; x < this.width; x += spacing) {
            ctx.fill(x, 0, x + 1, this.height, gridColor);
        }
        for (int y = offset; y < this.height; y += spacing) {
            ctx.fill(0, y, this.width, y + 1, gridColor);
        }

        // soft halo around the logo
        float pulse = (float) (0.5 + 0.5 * Math.sin(elapsed / 700.0));
        for (int i = 5; i >= 1; i--) {
            int a = (int) (10 + 14 * pulse);
            ctx.fillGradient(
                    this.width / 2 - 220 - i * 4, this.height / 2 - 110 - i * 4,
                    this.width / 2 + 220 + i * 4, this.height / 2 - 30 + i * 4,
                    ColorUtil.argb(a, 168,  80, 255),
                    ColorUtil.argb(0,  0,  0,  0));
        }

        // logo
        int accent = Theme.pulseAccent();
        ctx.getMatrices().push();
        ctx.getMatrices().translate(this.width / 2.0, this.height / 2.0 - 88, 0);
        ctx.getMatrices().scale(3.6F, 3.6F, 1.0F);
        RenderUtil.drawCenteredText(ctx, "ARIS", 0, -8, accent, true);
        ctx.getMatrices().pop();

        ctx.getMatrices().push();
        ctx.getMatrices().translate(this.width / 2.0, this.height / 2.0 - 60, 0);
        ctx.getMatrices().scale(1.4F, 1.4F, 1.0F);
        RenderUtil.drawCenteredText(ctx, "V I S U A L S", 0, 0, Theme.TEXT, true);
        ctx.getMatrices().pop();

        // accent divider
        int divW = 220;
        RenderUtil.gradientH(ctx, this.width / 2 - divW / 2, this.height / 2 - 32, divW, 1,
                ColorUtil.withAlpha(Theme.ACCENT, 0),
                Theme.pulseAccent());
        RenderUtil.gradientH(ctx, this.width / 2, this.height / 2 - 32, divW / 2, 1,
                Theme.pulseAccent(),
                ColorUtil.withAlpha(Theme.ACCENT, 0));

        super.render(ctx, mouseX, mouseY, delta);

        // footer
        String version = "Minecraft " + SharedConstants.getGameVersion().getName();
        RenderUtil.drawText(ctx, version, 4, this.height - 12, Theme.TEXT_DIM, true);
        RenderUtil.drawRightText(ctx, "Aris Visuals v" + ArisVisuals.VERSION,
                this.width - 4, this.height - 12, Theme.TEXT_DIM, true);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
