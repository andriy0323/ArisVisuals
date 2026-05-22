package dev.aris.visuals.ui;

import dev.aris.visuals.module.Module;
import dev.aris.visuals.module.ModuleManager;
import dev.aris.visuals.util.ColorUtil;
import dev.aris.visuals.util.RenderUtil;
import dev.aris.visuals.util.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class HudEditorScreen extends Screen {

    private static final int SNAP_DIST = 6;

    private static class Drag {
        Module module;
        Draggable d;
        double offX, offY;
    }

    private Drag drag = null;
    private Draggable hovered = null;

    /**
     * Cached list of draggable modules. Module set is fixed after
     * {@link ModuleManager#init()}, so this is built once per screen and
     * reused for every frame and every input event — no per-call allocation.
     */
    private List<Draggable> cachedDraggables = null;

    public HudEditorScreen() {
        super(Text.literal("Aris HUD Editor"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private List<Draggable> draggables() {
        if (cachedDraggables != null) return cachedDraggables;
        List<Draggable> out = new ArrayList<>();
        for (Module m : ModuleManager.INSTANCE.getModules()) {
            if (m instanceof Draggable d) out.add(d);
        }
        cachedDraggables = out;
        return out;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // dimmed grid backdrop
        ctx.fillGradient(0, 0, this.width, this.height,
                ColorUtil.argb(150, 8, 4, 18),
                ColorUtil.argb(180, 14, 6, 26));
        int gridColor = ColorUtil.argb(35, 140, 80, 220);
        int spacing = 16;
        for (int x = 0; x < this.width; x += spacing) ctx.fill(x, 0, x + 1, this.height, gridColor);
        for (int y = 0; y < this.height; y += spacing) ctx.fill(0, y, this.width, y + 1, gridColor);

        super.render(ctx, mouseX, mouseY, delta);

        // Hint banner
        String hint = "HUD Editor  \u2014  drag to move,  right-click to toggle,  ESC / F4 to close";
        int hw = RenderUtil.textWidth(hint) + 12;
        int hx = (this.width - hw) / 2;
        RenderUtil.rect(ctx, hx, 4, hw, RenderUtil.textHeight() + 6, Theme.PANEL);
        RenderUtil.outline(ctx, hx, 4, hw, RenderUtil.textHeight() + 6, Theme.ACCENT);
        RenderUtil.drawCenteredText(ctx, hint, this.width / 2, 7, Theme.TEXT, true);

        hovered = null;
        for (Draggable d : draggables()) {
            int x = d.xSetting().getInt();
            int y = d.ySetting().getInt();
            int w = d.dragWidth();
            int h = d.dragHeight();
            d.renderPreview(ctx, delta);

            boolean isHover = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
            if (isHover) hovered = d;

            Module m = (Module) d;
            int outline = m.isEnabled() ? Theme.ACCENT : ColorUtil.argb(180, 90, 90, 110);
            if (isHover || (drag != null && drag.d == d)) {
                // glowing outline
                int glow = ColorUtil.lerp(Theme.ACCENT, 0xFFFFFFFF, 0.4F);
                RenderUtil.outline(ctx, x - 2, y - 2, w + 4, h + 4, ColorUtil.withAlpha(glow, 120));
                RenderUtil.outline(ctx, x - 1, y - 1, w + 2, h + 2, glow);
                // label
                String label = d.dragLabel() + (m.isEnabled() ? "" : "  (off)");
                int lw = RenderUtil.textWidth(label) + 6;
                RenderUtil.rect(ctx, x, y - RenderUtil.textHeight() - 4, lw, RenderUtil.textHeight() + 3, Theme.PANEL);
                RenderUtil.outline(ctx, x, y - RenderUtil.textHeight() - 4, lw, RenderUtil.textHeight() + 3, Theme.ACCENT);
                RenderUtil.drawText(ctx, label, x + 3, y - RenderUtil.textHeight() - 2, Theme.TEXT, true);
            } else {
                RenderUtil.outline(ctx, x - 1, y - 1, w + 2, h + 2, outline);
            }
        }

        // Active drag: render snap rulers
        if (drag != null) {
            int x = drag.d.xSetting().getInt();
            int y = drag.d.ySetting().getInt();
            int w = drag.d.dragWidth();
            int h = drag.d.dragHeight();
            int ruler = ColorUtil.withAlpha(Theme.ACCENT, 160);
            // vertical ruler at left, center, right
            ctx.fill(x, 0, x + 1, this.height, ruler);
            ctx.fill(x + w - 1, 0, x + w, this.height, ruler);
            ctx.fill(0, y, this.width, y + 1, ruler);
            ctx.fill(0, y + h - 1, this.width, y + h, ruler);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (Draggable d : draggables()) {
            int x = d.xSetting().getInt();
            int y = d.ySetting().getInt();
            int w = d.dragWidth();
            int h = d.dragHeight();
            if (mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h) {
                Module m = (Module) d;
                if (button == 1) {
                    m.toggle();
                    return true;
                }
                drag = new Drag();
                drag.module = m;
                drag.d = d;
                drag.offX = mouseX - x;
                drag.offY = mouseY - y;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (drag != null) {
            int w = drag.d.dragWidth();
            int h = drag.d.dragHeight();
            double newX = mouseX - drag.offX;
            double newY = mouseY - drag.offY;
            newX = Math.max(0, Math.min(this.width - w, newX));
            newY = Math.max(0, Math.min(this.height - h, newY));

            // snap to screen edges
            if (newX < SNAP_DIST) newX = 0;
            if (newY < SNAP_DIST) newY = 0;
            if (Math.abs((newX + w) - this.width) < SNAP_DIST) newX = this.width - w;
            if (Math.abs((newY + h) - this.height) < SNAP_DIST) newY = this.height - h;

            // snap to other draggables' edges
            for (Draggable other : draggables()) {
                if (other == drag.d) continue;
                int ox = other.xSetting().getInt();
                int oy = other.ySetting().getInt();
                int ow = other.dragWidth();
                int oh = other.dragHeight();
                if (Math.abs(newX - ox) < SNAP_DIST) newX = ox;
                if (Math.abs(newX - (ox + ow)) < SNAP_DIST) newX = ox + ow;
                if (Math.abs(newY - oy) < SNAP_DIST) newY = oy;
                if (Math.abs(newY - (oy + oh)) < SNAP_DIST) newY = oy + oh;
            }

            drag.d.xSetting().setValue(newX);
            drag.d.ySetting().setValue(newY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (drag != null) {
            drag = null;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_F4 || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
            this.close();
            return true;
        }
        // arrow-key nudge for hovered element
        if (hovered != null) {
            int dx = 0, dy = 0;
            int step = (modifiers & org.lwjgl.glfw.GLFW.GLFW_MOD_SHIFT) != 0 ? 10 : 1;
            switch (keyCode) {
                case org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT -> dx = -step;
                case org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT -> dx = step;
                case org.lwjgl.glfw.GLFW.GLFW_KEY_UP -> dy = -step;
                case org.lwjgl.glfw.GLFW.GLFW_KEY_DOWN -> dy = step;
            }
            if (dx != 0 || dy != 0) {
                hovered.xSetting().setValue((double) (hovered.xSetting().getInt() + dx));
                hovered.ySetting().setValue((double) (hovered.ySetting().getInt() + dy));
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
