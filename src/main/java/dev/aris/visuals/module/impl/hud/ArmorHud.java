package dev.aris.visuals.module.impl.hud;

import dev.aris.visuals.module.ModuleCategory;
import dev.aris.visuals.module.setting.BooleanSetting;
import dev.aris.visuals.util.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;

import dev.aris.visuals.module.Module;
import dev.aris.visuals.module.setting.NumberSetting;
import dev.aris.visuals.module.setting.ColorSetting;
import dev.aris.visuals.ui.Draggable;
import dev.aris.visuals.util.ColorUtil;

public class ArmorHud extends Module implements Draggable {
    public final NumberSetting x = register(new NumberSetting("X", 280, 0, 4000, 1));
    public final NumberSetting y = register(new NumberSetting("Y", 200, 0, 4000, 1));
    public final BooleanSetting showDurability = register(new BooleanSetting("Show Durability", true));
    public final BooleanSetting horizontal = register(new BooleanSetting("Horizontal", true));
    public final ColorSetting textColor = register(new ColorSetting("Text Color", ColorUtil.argb(255, 255, 255, 255)));

    public ArmorHud() {
        super("Armor", "Shows worn armor pieces and durability.", ModuleCategory.HUD);
    }

    public String text() {
        return "Armor";
    }

    public int width() {
        return horizontal.getValue() ? 4 * 18 + 4 : 22;
    }

    public int height() {
        return horizontal.getValue() ? 22 : 4 * 18 + 4;
    }

    @Override public NumberSetting xSetting() { return x; }
    @Override public NumberSetting ySetting() { return y; }
    @Override public int dragWidth() { return width(); }
    @Override public int dragHeight() { return height(); }
    @Override public String dragLabel() { return getName(); }
    @Override public void renderPreview(DrawContext ctx, float tickDelta) { onRenderHud(ctx, tickDelta); }

    @Override
    public void onRenderHud(DrawContext ctx, float tickDelta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        PlayerEntity p = mc.player;
        if (p == null) return;
        PlayerInventory inv = p.getInventory();
        int px = x.getInt();
        int py = y.getInt();

        for (int i = 0; i < 4; i++) {
            ItemStack stack = inv.getArmorStack(3 - i);
            int sx = horizontal.getValue() ? px + i * 18 : px;
            int sy = horizontal.getValue() ? py : py + i * 18;
            if (stack.isEmpty()) continue;
            ctx.drawItem(stack, sx, sy);
            ctx.drawStackOverlay(mc.textRenderer, stack, sx, sy);
            if (showDurability.getValue() && stack.isDamageable()) {
                int dur = stack.getMaxDamage() - stack.getDamage();
                String t = Integer.toString(dur);
                RenderUtil.drawText(ctx, t,
                        sx + 9 - RenderUtil.textWidth(t) / 2,
                        sy - 10,
                        textColor.getValue(), true);
            }
        }
    }
}
