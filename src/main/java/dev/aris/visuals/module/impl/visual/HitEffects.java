package dev.aris.visuals.module.impl.visual;

import dev.aris.visuals.module.Module;
import dev.aris.visuals.module.ModuleCategory;
import dev.aris.visuals.module.setting.BooleanSetting;
import dev.aris.visuals.module.setting.ColorSetting;
import dev.aris.visuals.module.setting.NumberSetting;
import dev.aris.visuals.util.ColorUtil;
import dev.aris.visuals.util.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;

import java.util.Random;

/**
 * Client-side hit/damage feedback.
 *
 * <ul>
 *   <li><b>Damage flash</b> &mdash; red screen vignette pulse when the player takes damage.</li>
 *   <li><b>Hit marker</b> &mdash; cross indicator at the crosshair when the player hits an entity.</li>
 *   <li><b>Screen shake</b> &mdash; small camera jitter on damage. Consumed by
 *       {@link dev.aris.visuals.mixin.CameraMixin}.</li>
 * </ul>
 *
 * Triggers come from {@link dev.aris.visuals.ArisVisualsClient} (tick / attack callbacks);
 * this module just owns the state + rendering.
 */
public class HitEffects extends Module {
    public final BooleanSetting flash = register(new BooleanSetting("Damage Flash", true));
    public final BooleanSetting hitMarker = register(new BooleanSetting("Hit Marker", true));
    public final BooleanSetting shake = register(new BooleanSetting("Screen Shake", true));
    public final NumberSetting flashDuration = register(new NumberSetting("Flash Ticks", 8, 2, 30, 1));
    public final NumberSetting markerDuration = register(new NumberSetting("Marker Ticks", 6, 2, 30, 1));
    public final NumberSetting shakeStrength = register(new NumberSetting("Shake Strength", 1.5, 0.0, 5.0, 0.1));
    public final ColorSetting flashColor = register(new ColorSetting("Flash Color", ColorUtil.argb(255, 220, 30, 30)));
    public final ColorSetting markerColor = register(new ColorSetting("Marker Color", ColorUtil.argb(255, 255, 255, 255)));

    /** Ticks remaining on the damage flash overlay. Decremented each client tick. */
    public float flashTicks = 0f;
    public float markerTicks = 0f;
    /** Tracks previous player hurtTime so we can detect rising edge (just got hit). */
    private int prevHurtTime = 0;

    private final Random rng = new Random();

    public HitEffects() {
        super("Hit Effects", "Damage flash, hit marker and screen shake.", ModuleCategory.VISUAL);
    }

    @Override
    public void onTick() {
        // Detect damage by watching player.hurtTime go from 0 to positive.
        MinecraftClient mc = MinecraftClient.getInstance();
        PlayerEntity p = mc.player;
        if (p != null) {
            int ht = p.hurtTime;
            if (prevHurtTime == 0 && ht > 0) {
                onTookDamage();
            }
            prevHurtTime = ht;
        }
        if (flashTicks > 0)  flashTicks  -= 1f;
        if (markerTicks > 0) markerTicks -= 1f;
        if (flashTicks  < 0) flashTicks  = 0;
        if (markerTicks < 0) markerTicks = 0;
    }

    public void onTookDamage() {
        flashTicks = flashDuration.getFloat();
    }

    public void onAttackedEntity() {
        markerTicks = markerDuration.getFloat();
    }

    @Override
    public void onRenderHud(DrawContext ctx, float tickDelta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();

        if (flash.getValue() && flashTicks > 0) {
            float life = (flashTicks - tickDelta) / Math.max(1f, flashDuration.getFloat());
            life = Math.max(0f, Math.min(1f, life));
            int baseAlpha = (flashColor.getValue() >>> 24) & 0xFF;
            int alpha = (int) (baseAlpha * life * 0.55f);
            int color = ColorUtil.withAlpha(flashColor.getValue() & 0x00FFFFFF, alpha);

            // Outer ring: heavy
            RenderUtil.rect(ctx, 0, 0, sw, sh, ColorUtil.withAlpha(color, alpha));
            // Vignette: stronger toward edges via a few stacked gradients
            int rim = ColorUtil.withAlpha(flashColor.getValue() & 0x00FFFFFF, (int) (alpha * 1.4));
            int clear = ColorUtil.withAlpha(flashColor.getValue() & 0x00FFFFFF, 0);
            int band = Math.max(8, Math.min(sw, sh) / 4);
            ctx.fillGradient(0, 0, sw, band, rim, clear);                   // top fade
            ctx.fillGradient(0, sh - band, sw, sh, clear, rim);             // bottom fade
        }

        if (hitMarker.getValue() && markerTicks > 0) {
            float life = (markerTicks - tickDelta) / Math.max(1f, markerDuration.getFloat());
            life = Math.max(0f, Math.min(1f, life));
            int baseAlpha = (markerColor.getValue() >>> 24) & 0xFF;
            int alpha = (int) (baseAlpha * life);
            int color = ColorUtil.withAlpha(markerColor.getValue() & 0x00FFFFFF, alpha);

            int cx = sw / 2, cy = sh / 2;
            int inner = 3, outer = 7;
            int thick = 1;
            // Four small lines forming an X
            // top-left -> bottom-right
            for (int i = inner; i <= outer; i++) {
                ctx.fill(cx - i,     cy - i,     cx - i + thick, cy - i + thick, color);
                ctx.fill(cx + i,     cy + i,     cx + i + thick, cy + i + thick, color);
                ctx.fill(cx - i,     cy + i,     cx - i + thick, cy + i + thick, color);
                ctx.fill(cx + i,     cy - i,     cx + i + thick, cy - i + thick, color);
            }
        }
    }

    /** Returns a small random offset for the camera mixin to apply (in radians). */
    public float currentShakeOffset() {
        if (!shake.getValue() || flashTicks <= 0) return 0f;
        float life = flashTicks / Math.max(1f, flashDuration.getFloat());
        float magnitude = (float) (shakeStrength.getValue() * 0.6 * life * life);
        return (rng.nextFloat() - 0.5f) * magnitude;
    }
}
