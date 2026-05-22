package dev.aris.visuals.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public final class RenderUtil {
    private RenderUtil() {}

    public static TextRenderer font() {
        return MinecraftClient.getInstance().textRenderer;
    }

    /** Filled rectangle (ARGB). */
    public static void rect(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + h, color);
    }

    /** 1-pixel thick outline. */
    public static void outline(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);             // top
        ctx.fill(x, y + h - 1, x + w, y + h, color);     // bottom
        ctx.fill(x, y, x + 1, y + h, color);             // left
        ctx.fill(x + w - 1, y, x + w, y + h, color);     // right
    }

    /** Outline `thickness` pixels wide. */
    public static void outline(DrawContext ctx, int x, int y, int w, int h, int color, int thickness) {
        for (int t = 0; t < thickness; t++) outline(ctx, x + t, y + t, w - t * 2, h - t * 2, color);
    }

    public static void rectOutlined(DrawContext ctx, int x, int y, int w, int h, int fill, int outlineColor) {
        rect(ctx, x, y, w, h, fill);
        outline(ctx, x, y, w, h, outlineColor);
    }

    public static void gradientV(DrawContext ctx, int x, int y, int w, int h, int top, int bot) {
        ctx.fillGradient(x, y, x + w, y + h, top, bot);
    }

    /**
     * Approximate horizontal gradient: split into vertical strips and interpolate.
     * DrawContext only exposes a vertical gradient; this works around that.
     */
    public static void gradientH(DrawContext ctx, int x, int y, int w, int h, int left, int right) {
        int strips = Math.max(1, Math.min(w, 64));
        float stripW = (float) w / strips;
        for (int i = 0; i < strips; i++) {
            float t = strips == 1 ? 0f : (float) i / (strips - 1);
            int color = ColorUtil.lerp(left, right, t);
            int sx = x + Math.round(i * stripW);
            int ex = (i == strips - 1) ? x + w : x + Math.round((i + 1) * stripW);
            ctx.fill(sx, y, ex, y + h, color);
        }
    }

    /**
     * Pseudo-rounded rectangle: clips the four corner pixels for a softer feel.
     * Cheap enough to spam in HUD/GUI rendering.
     */
    public static void roundRect(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x + 1, y, x + w - 1, y + h, color);
        ctx.fill(x, y + 1, x + 1, y + h - 1, color);
        ctx.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    public static void roundOutline(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x + 1, y, x + w - 1, y + 1, color);             // top
        ctx.fill(x + 1, y + h - 1, x + w - 1, y + h, color);     // bottom
        ctx.fill(x, y + 1, x + 1, y + h - 1, color);             // left
        ctx.fill(x + w - 1, y + 1, x + w, y + h - 1, color);     // right
    }

    /**
     * Glow band: layered translucent rectangles around the bounds, useful for
     * giving panels a neon halo.
     */
    public static void glow(DrawContext ctx, int x, int y, int w, int h, int color, int layers) {
        for (int i = layers; i >= 1; i--) {
            int alpha = (int) ((color >>> 24) & 0xFF) * i / (layers * 4);
            int c = ColorUtil.withAlpha(color, Math.max(8, Math.min(180, alpha)));
            outline(ctx, x - i, y - i, w + i * 2, h + i * 2, c);
        }
    }

    public static int textWidth(String text) {
        return font().getWidth(text);
    }

    public static int textHeight() {
        return font().fontHeight;
    }

    public static void drawText(DrawContext ctx, String text, int x, int y, int color, boolean shadow) {
        ctx.drawText(font(), text, x, y, color, shadow);
    }

    public static void drawCenteredText(DrawContext ctx, String text, int cx, int y, int color, boolean shadow) {
        int w = textWidth(text);
        drawText(ctx, text, cx - w / 2, y, color, shadow);
    }

    public static void drawRightText(DrawContext ctx, String text, int rightX, int y, int color, boolean shadow) {
        int w = textWidth(text);
        drawText(ctx, text, rightX - w, y, color, shadow);
    }
}
