package dev.aris.visuals.module.impl.hud;

import dev.aris.visuals.module.ModuleCategory;
import dev.aris.visuals.module.setting.NumberSetting;
import dev.aris.visuals.module.setting.BooleanSetting;
import dev.aris.visuals.module.setting.ColorSetting;
import dev.aris.visuals.ui.Draggable;
import dev.aris.visuals.util.ColorUtil;
import dev.aris.visuals.util.RenderUtil;
import dev.aris.visuals.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.entity.effect.StatusEffect;

public class PotionHud extends Module implements Draggable {
    public final NumberSetting x = register(new NumberSetting("X", 4, 0, 4000, 1));
    public final NumberSetting y = register(new NumberSetting("Y", 100, 0, 4000, 1));
    public final BooleanSetting background = register(new BooleanSetting("Background", true));
    public final ColorSetting goodColor = register(new ColorSetting("Beneficial", ColorUtil.argb(255, 80, 220, 120)));
    public final ColorSetting badColor = register(new ColorSetting("Harmful", ColorUtil.argb(255, 220, 80, 80)));

    public PotionHud() {
        super("Potions", "Compact list of active status effects.", ModuleCategory.HUD);
    }

    @Override public NumberSetting xSetting() { return x; }
    @Override public NumberSetting ySetting() { return y; }
    @Override public int dragWidth() { return 80; }
    @Override public int dragHeight() { return 24; }
    @Override public String dragLabel() { return getName(); }
    @Override public void renderPreview(DrawContext ctx, float tickDelta) { onRenderHud(ctx, tickDelta); }

    @Override
    public void onRenderHud(DrawContext ctx, float tickDelta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        PlayerEntity p = mc.player;
        if (p == null) return;
        int px = x.getInt();
        int py = y.getInt();
        int row = 0;
        for (StatusEffectInstance effect : p.getStatusEffects()) {
            RegistryEntry<StatusEffect> entry = effect.getEffectType();
            String name = I18n.translate(entry.value().getTranslationKey());
            String time = StatusEffectUtil.getDurationText(effect, 1.0F, mc.world == null ? 20 : mc.world.getTickManager().getTickRate()).getString();
            String line = name + " " + (effect.getAmplifier() + 1) + " - " + time;
            int w = RenderUtil.textWidth(line) + 4;
            int h = RenderUtil.textHeight() + 2;
            int yy = py + row * (h + 1);
            if (background.getValue()) {
                RenderUtil.rect(ctx, px, yy, w, h, ColorUtil.argb(140, 0, 0, 0));
            }
            int color = entry.value().isBeneficial() ? goodColor.getValue() : badColor.getValue();
            RenderUtil.drawText(ctx, line, px + 2, yy + 2, color, true);
            row++;
        }
    }
}
