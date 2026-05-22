package dev.aris.visuals.module.impl.hud;

import dev.aris.visuals.module.setting.BooleanSetting;
import dev.aris.visuals.util.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;

public class CoordsHud extends HudElement {
    public final BooleanSetting showDimension = register(new BooleanSetting("Show Dimension", true));
    public final BooleanSetting showFacing = register(new BooleanSetting("Show Facing", true));

    public CoordsHud() {
        super("Coords", "Current X/Y/Z position.", 4, 32);
        setEnabled(true);
    }

    @Override
    public String text() {
        PlayerEntity p = MinecraftClient.getInstance().player;
        if (p == null) return "XYZ: ?";
        return String.format("XYZ: %.1f, %.1f, %.1f", p.getX(), p.getY(), p.getZ());
    }

    @Override
    public void onRenderHud(DrawContext ctx, float tickDelta) {
        PlayerEntity p = mc.player;
        if (p == null) return;
        String main = String.format("XYZ: %.1f, %.1f, %.1f", p.getX(), p.getY(), p.getZ());
        String extra = "";
        if (showFacing.getValue()) {
            extra = " (" + facing(p.getYaw()) + ")";
        }
        String dim = "";
        if (showDimension.getValue() && mc.world != null) {
            dim = mc.world.getRegistryKey().getValue().getPath();
        }
        String line1 = main + extra;
        int px = x.getInt();
        int py = y.getInt();
        int p1w = RenderUtil.textWidth(line1);
        int p2w = dim.isEmpty() ? 0 : RenderUtil.textWidth(dim);
        int w = Math.max(p1w, p2w) + padding() * 2;
        int h = (dim.isEmpty() ? RenderUtil.textHeight() : RenderUtil.textHeight() * 2 + 1) + padding() * 2;
        if (background.getValue()) {
            RenderUtil.rect(ctx, px, py, w, h, backgroundColor());
        }
        RenderUtil.drawText(ctx, line1, px + padding(), py + padding(), textColor.getValue(), shadow.getValue());
        if (!dim.isEmpty()) {
            RenderUtil.drawText(ctx, dim, px + padding(), py + padding() + RenderUtil.textHeight() + 1,
                    0xFFAAAAAA, shadow.getValue());
        }
    }

    @Override
    public int height() {
        return (showDimension.getValue() ? RenderUtil.textHeight() * 2 + 1 : RenderUtil.textHeight()) + padding() * 2;
    }

    private String facing(float yaw) {
        yaw = ((yaw % 360) + 360) % 360;
        if (yaw >= 337.5 || yaw < 22.5) return "S";
        if (yaw < 67.5) return "SW";
        if (yaw < 112.5) return "W";
        if (yaw < 157.5) return "NW";
        if (yaw < 202.5) return "N";
        if (yaw < 247.5) return "NE";
        if (yaw < 292.5) return "E";
        return "SE";
    }
}
