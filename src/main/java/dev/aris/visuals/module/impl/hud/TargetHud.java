package dev.aris.visuals.module.impl.hud;

import dev.aris.visuals.module.Module;
import dev.aris.visuals.module.ModuleCategory;
import dev.aris.visuals.module.setting.BooleanSetting;
import dev.aris.visuals.module.setting.ColorSetting;
import dev.aris.visuals.module.setting.ModeSetting;
import dev.aris.visuals.module.setting.NumberSetting;
import dev.aris.visuals.ui.Draggable;
import dev.aris.visuals.util.Anim;
import dev.aris.visuals.util.ColorUtil;
import dev.aris.visuals.util.RenderUtil;
import dev.aris.visuals.util.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

/**
 * Floating panel describing the player's current or most recently attacked
 * target. Pure UI — no automation, no auto-aim, no targeting logic; just
 * displays whatever the player is already looking at or has just hit.
 */
public class TargetHud extends Module implements Draggable {
    public final NumberSetting x = register(new NumberSetting("X", 220, 0, 4000, 1));
    public final NumberSetting y = register(new NumberSetting("Y", 60, 0, 4000, 1));
    public final ModeSetting source = register(new ModeSetting("Source", "Auto: last hit, then aimed; Hovered: only aimed.", "Auto", "Auto", "Last Hit", "Hovered"));
    public final BooleanSetting showHead = register(new BooleanSetting("Show Head", true));
    public final BooleanSetting showHealthText = register(new BooleanSetting("Health Number", true));
    public final BooleanSetting showDistance = register(new BooleanSetting("Distance", true));
    public final BooleanSetting smoothHealth = register(new BooleanSetting("Smooth Health", true));
    public final NumberSetting holdSeconds = register(new NumberSetting("Hold After Hit (s)", 4.0, 0.5, 30.0, 0.5));
    public final ColorSetting healthyColor = register(new ColorSetting("Healthy Color", ColorUtil.argb(255, 110, 230, 130)));
    public final ColorSetting hurtColor = register(new ColorSetting("Hurt Color", ColorUtil.argb(255, 230, 90, 110)));

    /** Animated panel-open factor (0..1). */
    private float openAmount = 0f;
    /** Animated displayed health (independent from real). */
    private float drawnHealth = -1f;
    private LivingEntity cachedTarget = null;
    private long cachedAt = 0L;

    public TargetHud() {
        super("Target HUD", "Floating info card for the entity you're aiming at or last hit.", ModuleCategory.HUD);
    }

    @Override public NumberSetting xSetting() { return x; }
    @Override public NumberSetting ySetting() { return y; }
    @Override public int dragWidth() { return panelW; }
    @Override public int dragHeight() { return panelH; }
    @Override public String dragLabel() { return getName(); }

    private static final int PANEL_W = 124;
    private static final int PANEL_H = 44;
    private int panelW = PANEL_W;
    private int panelH = PANEL_H;

    @Override
    public void onDisable() {
        openAmount = 0f;
        drawnHealth = -1f;
        cachedTarget = null;
    }

    /** Updates internal target cache; called from onTick / onRenderHud. */
    private LivingEntity resolveTarget() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return null;

        // Currently looked-at entity (Minecraft's own raycast result)
        LivingEntity aimed = null;
        Entity te = mc.targetedEntity;
        if (te instanceof LivingEntity le && !le.isRemoved() && le != mc.player) {
            aimed = le;
        }

        // Last hit entity (from AttackEntityCallback's hook below)
        LivingEntity lastHit = lastHitTarget(mc);
        long now = System.currentTimeMillis();
        long holdMs = (long) (holdSeconds.getValue() * 1000.0);

        if (source.is("Hovered")) return aimed;
        if (source.is("Last Hit")) {
            return (lastHit != null && now - cachedAt <= holdMs) ? lastHit : null;
        }
        // Auto:
        if (aimed != null) return aimed;
        if (lastHit != null && now - cachedAt <= holdMs) return lastHit;
        return null;
    }

    /** Public sink: another module / event handler can register the last-hit target. */
    public void notifyHit(LivingEntity entity) {
        this.cachedTarget = entity;
        this.cachedAt = System.currentTimeMillis();
    }

    private LivingEntity lastHitTarget(MinecraftClient mc) {
        if (cachedTarget == null || cachedTarget.isRemoved()) return null;
        // out-of-range / dead
        if (mc.player != null && mc.player.distanceTo(cachedTarget) > 64) return null;
        return cachedTarget;
    }

    @Override
    public void onTick() {
        Anim.tick();
    }

    @Override
    public void onRenderHud(DrawContext ctx, float tickDelta) {
        Anim.tick();
        LivingEntity target = resolveTarget();
        float targetOpen = target == null ? 0f : 1f;
        openAmount = Anim.ease(openAmount, targetOpen, 8f);

        if (openAmount < 0.02f && target == null) return;
        if (target == null && cachedTarget != null && !cachedTarget.isRemoved()) target = cachedTarget;
        if (target == null) return;

        // Smooth health
        float realHealth = target.getHealth();
        float maxHealth = Math.max(1f, target.getMaxHealth());
        if (drawnHealth < 0 || !smoothHealth.getValue()) drawnHealth = realHealth;
        drawnHealth = Anim.ease(drawnHealth, realHealth, 10f);
        float healthFrac = Math.max(0f, Math.min(1f, drawnHealth / maxHealth));

        int px = x.getInt();
        int py = y.getInt();
        int w = PANEL_W;
        int h = PANEL_H;
        this.panelW = w;
        this.panelH = h;

        // Slide-in offset
        float openEase = Anim.easeOutCubic(openAmount);
        int slide = (int) ((1f - openEase) * 16f);
        int drawX = px - slide;
        int alpha = (int) (255 * openEase);

        // panel
        int bg = ColorUtil.withAlpha(Theme.PANEL, Math.min(240, alpha));
        int outline = ColorUtil.withAlpha(Theme.pulseAccent(), Math.min(255, alpha));
        RenderUtil.glow(ctx, drawX, py, w, h, Theme.ACCENT, 3);
        RenderUtil.roundRect(ctx, drawX, py, w, h, bg);
        RenderUtil.roundOutline(ctx, drawX, py, w, h, outline);

        // accent stripe
        RenderUtil.rect(ctx, drawX, py, 2, h, outline);

        // head / avatar
        int headSize = 28;
        int headX = drawX + 6;
        int headY = py + (h - headSize) / 2;
        RenderUtil.roundRect(ctx, headX, headY, headSize, headSize, ColorUtil.withAlpha(Theme.PANEL_LIGHT, alpha));
        RenderUtil.roundOutline(ctx, headX, headY, headSize, headSize, ColorUtil.withAlpha(Theme.ACCENT_DIM, alpha));
        if (showHead.getValue() && target instanceof LivingEntity le) {
            try {
                InventoryScreen.drawEntity(ctx, headX + 2, headY + 2, headX + headSize - 2, headY + headSize - 2,
                        14, 0.0625F,
                        headX + headSize / 2f, headY + headSize / 2f, le);
            } catch (Exception ignored) {
                // Some entity renderers fail outside of normal context; skip silently.
            }
        }

        // name
        String name = target.getDisplayName() == null ? target.getType().getName().getString()
                : target.getDisplayName().getString();
        if (target instanceof PlayerEntity) {
            name = target.getName().getString();
        }
        int textX = headX + headSize + 6;
        RenderUtil.drawText(ctx, name, textX, py + 4, ColorUtil.withAlpha(Theme.TEXT, alpha), true);

        // health bar
        int barX = textX;
        int barY = py + 16;
        int barW = w - (textX - drawX) - 8;
        int barH = 7;
        int color = ColorUtil.lerp(hurtColor.getValue(), healthyColor.getValue(), healthFrac);
        RenderUtil.roundRect(ctx, barX, barY, barW, barH, ColorUtil.argb(Math.min(220, alpha), 28, 16, 44));
        RenderUtil.roundRect(ctx, barX, barY, (int) (barW * healthFrac), barH, ColorUtil.withAlpha(color, alpha));
        RenderUtil.roundOutline(ctx, barX, barY, barW, barH, ColorUtil.withAlpha(Theme.OUTLINE, alpha));

        // health text
        if (showHealthText.getValue()) {
            String ht = String.format("%.1f / %.1f", drawnHealth, maxHealth);
            RenderUtil.drawText(ctx, ht, barX, barY + 9, ColorUtil.withAlpha(Theme.TEXT_DIM, alpha), true);
        }

        // distance
        if (showDistance.getValue()) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player != null) {
                String dt = String.format("%.1fm", mc.player.distanceTo(target));
                RenderUtil.drawRightText(ctx, dt, drawX + w - 6, py + 4, ColorUtil.withAlpha(Theme.ACCENT_HI, alpha), true);
            }
        }
    }

    @Override
    public void renderPreview(DrawContext ctx, float tickDelta) {
        // In the HUD editor we always draw a placeholder so the user can position the panel.
        int px = x.getInt();
        int py = y.getInt();
        int w = PANEL_W;
        int h = PANEL_H;
        this.panelW = w;
        this.panelH = h;
        RenderUtil.glow(ctx, px, py, w, h, Theme.ACCENT, 2);
        RenderUtil.roundRect(ctx, px, py, w, h, Theme.PANEL);
        RenderUtil.roundOutline(ctx, px, py, w, h, Theme.pulseAccent());
        RenderUtil.rect(ctx, px, py, 2, h, Theme.ACCENT_HI);
        // mock head
        RenderUtil.roundRect(ctx, px + 6, py + 8, 28, 28, Theme.PANEL_LIGHT);
        RenderUtil.roundOutline(ctx, px + 6, py + 8, 28, 28, Theme.ACCENT_DIM);
        RenderUtil.drawText(ctx, "Target", px + 40, py + 4, Theme.TEXT, true);
        // mock bar
        RenderUtil.roundRect(ctx, px + 40, py + 16, w - 48, 7, ColorUtil.argb(200, 28, 16, 44));
        RenderUtil.roundRect(ctx, px + 40, py + 16, (int) ((w - 48) * 0.65f), 7, Theme.OK);
        RenderUtil.drawText(ctx, "13.0 / 20.0", px + 40, py + 25, Theme.TEXT_DIM, true);
        RenderUtil.drawRightText(ctx, "3.2m", px + w - 6, py + 4, Theme.ACCENT_HI, true);
    }
}
