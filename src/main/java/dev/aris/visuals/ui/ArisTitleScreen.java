package dev.aris.visuals.ui;

import dev.aris.visuals.ArisVisuals;
import dev.aris.visuals.ui.widget.NeonButton;
import dev.aris.visuals.util.ColorUtil;
import dev.aris.visuals.util.RenderUtil;
import dev.aris.visuals.util.Theme;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

/**
 * Custom title screen — replaces vanilla {@link net.minecraft.client.gui.screen.TitleScreen}
 * when {@code Custom Title} module is enabled.
 *
 * <p>Layout (top to bottom):</p>
 * <ul>
 *   <li>Animated grid + halo backdrop</li>
 *   <li>Big <b>ARIS VISUALS</b> banner near the top</li>
 *   <li>Primary actions row: <b>Singleplayer</b> &nbsp; <b>Multiplayer</b></li>
 *   <li>Secondary actions row: Options &middot; Mods &middot; Alt Manager &middot; Quit</li>
 *   <li>Sound on/off toggle in the bottom-left corner</li>
 *   <li>Version footer and animated divider</li>
 * </ul>
 */
public class ArisTitleScreen extends Screen {

    private long openedAt;
    /** Cached pre-mute master volume so sound toggle can restore it. */
    private static double mutedRestoreVolume = -1;

    public ArisTitleScreen() {
        super(Text.literal(ArisVisuals.NAME));
    }

    @Override
    protected void init() {
        super.init();
        openedAt = System.currentTimeMillis();

        int cx = this.width / 2;
        int topY = Math.max(60, this.height / 2 - 50);

        int primaryW = 150, primaryH = 26;
        int gap = 12;
        int primaryTotal = primaryW * 2 + gap;
        int primaryX = cx - primaryTotal / 2;

        // Primary: Singleplayer + Multiplayer
        this.addDrawableChild(new NeonButton(primaryX, topY, primaryW, primaryH,
                Text.literal("Singleplayer"),
                b -> this.client.setScreen(new SelectWorldScreen(this))));
        this.addDrawableChild(new NeonButton(primaryX + primaryW + gap, topY, primaryW, primaryH,
                Text.literal("Multiplayer"),
                b -> this.client.setScreen(new MultiplayerScreen(this))));

        // Secondary: Options · Mods · Alt Manager · Quit
        int secY = topY + primaryH + 10;
        int secW = 72, secH = 20;
        int secCount = 4;
        int secTotal = secW * secCount + gap * (secCount - 1);
        int secX = cx - secTotal / 2;
        this.addDrawableChild(new NeonButton(secX + 0 * (secW + gap), secY, secW, secH,
                Text.literal("Options"),
                b -> this.client.setScreen(new OptionsScreen(this, this.client.options))));
        this.addDrawableChild(new NeonButton(secX + 1 * (secW + gap), secY, secW, secH,
                Text.literal("Mods"),
                b -> tryOpenModMenu()));
        this.addDrawableChild(new NeonButton(secX + 2 * (secW + gap), secY, secW, secH,
                Text.literal("Alts"),
                b -> this.client.setScreen(new AltManagerScreen(this))));
        this.addDrawableChild(new NeonButton(secX + 3 * (secW + gap), secY, secW, secH,
                Text.literal("Quit"),
                b -> this.client.scheduleStop()));

        // Sound toggle — small button at bottom-left
        this.addDrawableChild(new NeonButton(8, this.height - 28, 28, 20,
                Text.literal(isMuted() ? "\u266B" : "\u266A"),
                b -> {
                    toggleMaster();
                    b.setMessage(Text.literal(isMuted() ? "\u266B" : "\u266A"));
                }));
    }

    /** Tries to open the Mod Menu screen via reflection so we don't hard-depend on the mod. */
    private void tryOpenModMenu() {
        try {
            Class<?> cls = Class.forName("com.terraformersmc.modmenu.gui.ModsScreen");
            Object screen = cls.getConstructor(Screen.class).newInstance(this);
            this.client.setScreen((Screen) screen);
        } catch (Throwable t) {
            // ModMenu not installed — silently fall back to vanilla options
            this.client.setScreen(new OptionsScreen(this, this.client.options));
        }
    }

    private boolean isMuted() {
        return this.client.options.getSoundVolume(SoundCategory.MASTER) <= 0.001f;
    }

    private void toggleMaster() {
        SimpleOption<Double> opt = this.client.options.getSoundVolumeOption(SoundCategory.MASTER);
        if (isMuted()) {
            opt.setValue(mutedRestoreVolume > 0 ? mutedRestoreVolume : 1.0);
        } else {
            mutedRestoreVolume = opt.getValue();
            opt.setValue(0.0);
        }
        this.client.options.write();
        // confirm tone
        if (!isMuted()) {
            this.client.getSoundManager().play(
                    PositionedSoundInstance.master(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.0f, 0.7f));
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long elapsed = System.currentTimeMillis() - openedAt;

        // dark gradient backdrop
        ctx.fillGradient(0, 0, this.width, this.height,
                ColorUtil.argb(255, 14,  6, 32),
                ColorUtil.argb(255,  4,  2, 14));

        // animated diagonal grid lines
        int spacing = 24;
        int offset = (int) ((elapsed / 60L) % spacing);
        int gridColor = ColorUtil.argb(45, 130, 70, 220);
        for (int x = offset; x < this.width; x += spacing) ctx.fill(x, 0, x + 1, this.height, gridColor);
        for (int y = offset; y < this.height; y += spacing) ctx.fill(0, y, this.width, y + 1, gridColor);

        // soft halo around the logo
        float pulse = (float) (0.5 + 0.5 * Math.sin(elapsed / 700.0));
        int logoCenterY = 32;
        for (int i = 6; i >= 1; i--) {
            int a = (int) (10 + 16 * pulse);
            ctx.fillGradient(
                    this.width / 2 - 240 - i * 4, logoCenterY - 28 - i * 4,
                    this.width / 2 + 240 + i * 4, logoCenterY + 56 + i * 4,
                    ColorUtil.argb(a, 168,  80, 255),
                    ColorUtil.argb(0,  0,  0,  0));
        }

        // big "ARIS" logo
        int accent = Theme.pulseAccent();
        ctx.getMatrices().push();
        ctx.getMatrices().translate(this.width / 2.0, logoCenterY, 0);
        ctx.getMatrices().scale(4.0F, 4.0F, 1.0F);
        RenderUtil.drawCenteredText(ctx, "ARIS", 0, -8, accent, true);
        ctx.getMatrices().pop();

        // subtitle "V I S U A L S"
        ctx.getMatrices().push();
        ctx.getMatrices().translate(this.width / 2.0, logoCenterY + 28, 0);
        ctx.getMatrices().scale(1.5F, 1.5F, 1.0F);
        RenderUtil.drawCenteredText(ctx, "V I S U A L S", 0, 0, Theme.TEXT, true);
        ctx.getMatrices().pop();

        // accent divider under subtitle
        int divW = 260;
        int divY = logoCenterY + 50;
        RenderUtil.gradientH(ctx, this.width / 2 - divW / 2, divY, divW / 2, 1,
                ColorUtil.withAlpha(Theme.ACCENT, 0), Theme.pulseAccent());
        RenderUtil.gradientH(ctx, this.width / 2, divY, divW / 2, 1,
                Theme.pulseAccent(), ColorUtil.withAlpha(Theme.ACCENT, 0));

        // animated traveling dot above divider (decorative "loader")
        float t = (float) ((elapsed % 2400L) / 2400.0);
        int dotX = this.width / 2 - divW / 2 + (int) (t * divW);
        ctx.fill(dotX - 2, divY - 2, dotX + 2, divY + 2, Theme.pulseAccent());

        super.render(ctx, mouseX, mouseY, delta);

        // footer
        String version = "Minecraft " + SharedConstants.getGameVersion().getName();
        RenderUtil.drawText(ctx, version, 42, this.height - 22, Theme.TEXT_DIM, true);
        RenderUtil.drawRightText(ctx, "Aris Visuals v" + ArisVisuals.VERSION,
                this.width - 4, this.height - 12, Theme.TEXT_DIM, true);

        // sound badge tooltip
        int badgeX = 8, badgeY = this.height - 28;
        if (mouseX >= badgeX && mouseX <= badgeX + 28 && mouseY >= badgeY && mouseY <= badgeY + 20) {
            String tip = isMuted() ? "Sound: OFF — click to enable" : "Sound: ON — click to mute";
            int tw = RenderUtil.textWidth(tip) + 8;
            int tx = badgeX + 30;
            int ty = badgeY + 6;
            RenderUtil.rect(ctx, tx, ty, tw, RenderUtil.textHeight() + 6, Theme.PANEL);
            RenderUtil.outline(ctx, tx, ty, tw, RenderUtil.textHeight() + 6, Theme.ACCENT);
            RenderUtil.drawText(ctx, tip, tx + 4, ty + 4, Theme.TEXT, true);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
