package dev.aris.visuals.ui;

import dev.aris.visuals.module.Module;
import dev.aris.visuals.module.ModuleCategory;
import dev.aris.visuals.module.ModuleManager;
import dev.aris.visuals.module.setting.BooleanSetting;
import dev.aris.visuals.module.setting.ColorSetting;
import dev.aris.visuals.module.setting.ModeSetting;
import dev.aris.visuals.module.setting.NumberSetting;
import dev.aris.visuals.module.setting.Setting;
import dev.aris.visuals.util.Anim;
import dev.aris.visuals.util.ColorUtil;
import dev.aris.visuals.util.MathUtil;
import dev.aris.visuals.util.RenderUtil;
import dev.aris.visuals.util.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Aris ClickGUI — purple neon styled module browser with animated open/hover,
 * scrolling module list, and live setting editor. Right-click pins a module
 * into the settings panel; left-click toggles.
 */
public class ClickGuiScreen extends Screen {

    private static final int CATEGORY_W = 96;
    private static final int MODULE_W = 184;
    private static final int SETTING_W = 232;
    private static final int ROW_H = 19;
    private static final int SETTING_ROW_H = 22;
    private static final int HEADER_H = 28;
    private static final int FOOTER_H = 20;

    private ModuleCategory selectedCategory = ModuleCategory.VISUAL;
    private Module selectedModule = null;
    private final Map<Module, Float> moduleHoverT = new HashMap<>();
    private final Map<Module, Float> moduleEnableT = new HashMap<>();
    private final Map<ModuleCategory, Float> categoryT = new HashMap<>();
    private float openT = 0f;
    private Setting<?> draggingSetting = null;
    private int moduleScroll = 0;
    private int settingScroll = 0;
    private String search = "";

    // Cached search/category result. Rebuilt only when selectedCategory or
    // the search string actually changes — avoids per-frame list allocation
    // and string-lowercasing in render().
    private List<Module> visibleCache = null;
    private ModuleCategory visibleCacheCat = null;
    private String visibleCacheSearch = null;

    public ClickGuiScreen() {
        super(Text.literal("Aris Visuals"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private List<Module> visibleModules() {
        if (visibleCache != null
                && selectedCategory == visibleCacheCat
                && search.equals(visibleCacheSearch)) {
            return visibleCache;
        }
        List<Module> mods = new ArrayList<>();
        String needle = search.isEmpty() ? null : search.toLowerCase();
        for (Module m : ModuleManager.INSTANCE.getByCategory(selectedCategory)) {
            if (needle == null || m.getName().toLowerCase().contains(needle)) {
                mods.add(m);
            }
        }
        visibleCache = mods;
        visibleCacheCat = selectedCategory;
        visibleCacheSearch = search;
        return mods;
    }

    private void invalidateVisibleCache() {
        visibleCache = null;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Anim.tick();
        openT = Anim.ease(openT, 1f, 9f);
        float ease = Anim.easeOutCubic(openT);

        // Backdrop
        ctx.fillGradient(0, 0, this.width, this.height,
                ColorUtil.argb((int) (210 * ease), 4, 2, 14),
                ColorUtil.argb((int) (200 * ease), 10, 4, 22));

        // animated grid behind the panel
        int gridColor = ColorUtil.argb((int) (40 * ease), 130, 70, 220);
        int spacing = 22;
        long elapsed = System.currentTimeMillis();
        int gridOffset = (int) ((elapsed / 80L) % spacing);
        for (int gx = gridOffset; gx < this.width; gx += spacing) ctx.fill(gx, 0, gx + 1, this.height, gridColor);
        for (int gy = gridOffset; gy < this.height; gy += spacing) ctx.fill(0, gy, this.width, gy + 1, gridColor);

        super.render(ctx, mouseX, mouseY, delta);

        int totalW = CATEGORY_W + MODULE_W + SETTING_W + 12;
        int totalH = 320;

        int rootX = (this.width - totalW) / 2;
        int rootY = (this.height - totalH) / 2 + (int) ((1f - ease) * 24);

        int alphaMul = (int) (ease * 255);
        if (alphaMul <= 4) return;

        // glow halo
        RenderUtil.glow(ctx, rootX, rootY, totalW, totalH, Theme.ACCENT, 6);

        // root frame
        RenderUtil.roundRect(ctx, rootX, rootY, totalW, totalH, ColorUtil.withAlpha(Theme.BG_OUTER, Math.min(245, alphaMul)));
        RenderUtil.roundOutline(ctx, rootX, rootY, totalW, totalH, Theme.pulseAccent());

        // header
        RenderUtil.gradientV(ctx, rootX + 1, rootY + 1, totalW - 2, HEADER_H, Theme.PANEL_LIGHT, Theme.PANEL);
        RenderUtil.rect(ctx, rootX + 1, rootY + HEADER_H, totalW - 2, 1, Theme.ACCENT);
        // animated stripe in header
        int stripeX = (int) ((elapsed / 16L) % (totalW * 2)) - totalW;
        for (int sx = 0; sx < 80; sx += 4) {
            int alpha = 80 - sx;
            if (alpha <= 0) break;
            int x = rootX + (stripeX + sx) % totalW;
            ctx.fill(x, rootY + 1, x + 1, rootY + HEADER_H, ColorUtil.argb(alpha, 180, 100, 255));
        }
        RenderUtil.drawText(ctx, "\u25C7  Aris  Visuals", rootX + 12, rootY + 10, Theme.pulseAccent(), true);
        RenderUtil.drawRightText(ctx, "[RShift / Esc to close]", rootX + totalW - 12, rootY + 11, Theme.TEXT_DIM, true);

        int contentY = rootY + HEADER_H + 4;
        int contentH = totalH - HEADER_H - FOOTER_H - 4;

        // categories
        int catX = rootX + 4;
        RenderUtil.roundRect(ctx, catX, contentY, CATEGORY_W, contentH, Theme.PANEL);
        RenderUtil.roundOutline(ctx, catX, contentY, CATEGORY_W, contentH, Theme.OUTLINE);

        ModuleCategory[] cats = ModuleCategory.values();
        for (int i = 0; i < cats.length; i++) {
            int y = contentY + 6 + i * (ROW_H + 4);
            ModuleCategory c = cats[i];
            boolean sel = c == selectedCategory;
            boolean hover = isHover(mouseX, mouseY, catX + 4, y, CATEGORY_W - 8, ROW_H);

            float ct = categoryT.getOrDefault(c, 0f);
            ct = Anim.ease(ct, (sel || hover) ? 1f : 0f, 10f);
            categoryT.put(c, ct);

            int bgColor = ColorUtil.lerp(Theme.PANEL, Theme.ACCENT_DIM, ct * 0.55f);
            RenderUtil.roundRect(ctx, catX + 4, y, CATEGORY_W - 8, ROW_H, bgColor);
            if (sel) {
                RenderUtil.rect(ctx, catX + 4, y, 2, ROW_H, Theme.pulseAccent());
                RenderUtil.glow(ctx, catX + 4, y, CATEGORY_W - 8, ROW_H, Theme.ACCENT, 1);
            }
            int textColor = sel ? Theme.TEXT : ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, ct);
            RenderUtil.drawText(ctx, c.getDisplayName(),
                    catX + 12, y + (ROW_H - RenderUtil.textHeight()) / 2 + 1,
                    textColor, true);
        }

        // modules
        int modX = catX + CATEGORY_W + 4;
        RenderUtil.roundRect(ctx, modX, contentY, MODULE_W, contentH, Theme.PANEL);
        RenderUtil.roundOutline(ctx, modX, contentY, MODULE_W, contentH, Theme.OUTLINE);

        // search bar
        int searchY = contentY + 4;
        RenderUtil.roundRect(ctx, modX + 4, searchY, MODULE_W - 8, 14, Theme.BG_INNER);
        RenderUtil.roundOutline(ctx, modX + 4, searchY, MODULE_W - 8, 14, Theme.OUTLINE);
        String shown = search.isEmpty() ? "\u2315  search\u2026" : "\u2315  " + search;
        RenderUtil.drawText(ctx, shown,
                modX + 8, searchY + (14 - RenderUtil.textHeight()) / 2 + 1,
                search.isEmpty() ? Theme.TEXT_OFF : Theme.TEXT, true);

        // module list (clipped to panel via enableScissor)
        int listY = searchY + 20;
        int listH = contentH - (listY - contentY) - 4;
        ctx.enableScissor(modX + 1, listY, modX + MODULE_W - 1, listY + listH);

        List<Module> mods = visibleModules();
        int yCursor = listY + 2 - moduleScroll;
        for (Module m : mods) {
            boolean hover = isHover(mouseX, mouseY, modX + 4, yCursor, MODULE_W - 8, ROW_H);
            float hoverT = moduleHoverT.getOrDefault(m, 0f);
            hoverT = Anim.ease(hoverT, hover ? 1f : 0f, 12f);
            moduleHoverT.put(m, hoverT);

            float enableT = moduleEnableT.getOrDefault(m, m.isEnabled() ? 1f : 0f);
            enableT = Anim.ease(enableT, m.isEnabled() ? 1f : 0f, 10f);
            moduleEnableT.put(m, enableT);

            int rowBg = ColorUtil.lerp(Theme.PANEL_LIGHT, Theme.PANEL_HOVER, hoverT);
            rowBg = ColorUtil.lerp(rowBg, ColorUtil.argb(255, 80, 40, 140), enableT * 0.45f);
            RenderUtil.roundRect(ctx, modX + 4, yCursor, MODULE_W - 8, ROW_H, rowBg);

            // accent stripe pulses when enabled
            int stripeColor = ColorUtil.lerp(Theme.OUTLINE, Theme.pulseAccent(), enableT);
            RenderUtil.rect(ctx, modX + 4, yCursor, 2, ROW_H, stripeColor);

            RenderUtil.drawText(ctx, m.getName(),
                    modX + 12, yCursor + (ROW_H - RenderUtil.textHeight()) / 2 + 1,
                    ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, Math.max(hoverT, enableT)),
                    true);

            // mini toggle pill
            int pillW = 18, pillH = 9;
            int pillX = modX + MODULE_W - pillW - 8;
            int pillY = yCursor + (ROW_H - pillH) / 2;
            int pillBg = ColorUtil.lerp(ColorUtil.argb(255, 36, 22, 56), Theme.ACCENT, enableT);
            RenderUtil.roundRect(ctx, pillX, pillY, pillW, pillH, pillBg);
            RenderUtil.roundOutline(ctx, pillX, pillY, pillW, pillH, Theme.OUTLINE);
            int knobX = (int) (pillX + 1 + (pillW - pillH) * enableT);
            RenderUtil.roundRect(ctx, knobX, pillY + 1, pillH - 2, pillH - 2, 0xFFEFE8FF);

            yCursor += ROW_H + 3;
        }
        ctx.disableScissor();

        // scroll handle (right edge of module list)
        int totalContent = mods.size() * (ROW_H + 3);
        if (totalContent > listH) {
            int barH = Math.max(20, (int) ((float) listH * listH / totalContent));
            int barY = (int) (listY + ((float) moduleScroll / (totalContent - listH)) * (listH - barH));
            RenderUtil.roundRect(ctx, modX + MODULE_W - 5, barY, 3, barH, Theme.pulseAccent());
        }

        // settings panel
        int setX = modX + MODULE_W + 4;
        RenderUtil.roundRect(ctx, setX, contentY, SETTING_W, contentH, Theme.PANEL);
        RenderUtil.roundOutline(ctx, setX, contentY, SETTING_W, contentH, Theme.OUTLINE);

        if (selectedModule != null) {
            RenderUtil.drawText(ctx, selectedModule.getName().toUpperCase(),
                    setX + 10, contentY + 8, Theme.pulseAccent(), true);
            RenderUtil.drawText(ctx, selectedModule.getDescription(),
                    setX + 10, contentY + 8 + RenderUtil.textHeight() + 3, Theme.TEXT_DIM, true);
            RenderUtil.rect(ctx, setX + 6, contentY + 32, SETTING_W - 12, 1, Theme.ACCENT);

            int sy = contentY + 38 - settingScroll;
            int settingsH = contentH - 38;
            ctx.enableScissor(setX + 1, contentY + 38, setX + SETTING_W - 1, contentY + 38 + settingsH);
            for (Setting<?> s : selectedModule.getSettings()) {
                drawSetting(ctx, s, setX + 8, sy, SETTING_W - 16, mouseX, mouseY);
                sy += SETTING_ROW_H + 4;
            }
            ctx.disableScissor();
        } else {
            RenderUtil.drawCenteredText(ctx,
                    "Click a module to view its settings",
                    setX + SETTING_W / 2, contentY + contentH / 2 - 4,
                    Theme.TEXT_DIM, true);
        }

        // footer
        int footY = rootY + totalH - FOOTER_H + 4;
        RenderUtil.drawText(ctx,
                "v" + dev.aris.visuals.ArisVisuals.VERSION + "  \u00B7  RShift open / F4 HUD editor / Esc close",
                rootX + 12, footY + 4, Theme.TEXT_DIM, true);
        RenderUtil.drawRightText(ctx,
                "modules: " + ModuleManager.INSTANCE.getModules().size(),
                rootX + totalW - 12, footY + 4, Theme.TEXT_DIM, true);
    }

    private void drawSetting(DrawContext ctx, Setting<?> s, int x, int y, int w, int mx, int my) {
        boolean hover = isHover(mx, my, x, y, w, SETTING_ROW_H);
        if (hover) {
            RenderUtil.roundRect(ctx, x - 2, y - 2, w + 4, SETTING_ROW_H + 4, ColorUtil.argb(70, 80, 40, 140));
        }
        RenderUtil.drawText(ctx, s.getName(), x, y, Theme.TEXT, true);

        if (s instanceof BooleanSetting bs) {
            int pillW = 22, pillH = 10;
            int bx = x + w - pillW;
            int by = y - 1;
            int bg = bs.getValue() ? Theme.ACCENT : ColorUtil.argb(255, 50, 30, 80);
            RenderUtil.roundRect(ctx, bx, by, pillW, pillH, bg);
            RenderUtil.roundOutline(ctx, bx, by, pillW, pillH, Theme.OUTLINE);
            int knobX = bs.getValue() ? bx + pillW - pillH + 1 : bx + 1;
            RenderUtil.roundRect(ctx, knobX, by + 1, pillH - 2, pillH - 2, 0xFFEFE8FF);
        } else if (s instanceof NumberSetting ns) {
            int barX = x;
            int barY = y + RenderUtil.textHeight() + 3;
            int barW = w;
            int barH = 5;
            RenderUtil.roundRect(ctx, barX, barY, barW, barH, ColorUtil.argb(255, 38, 22, 60));
            float frac = (float) ((ns.getValue() - ns.getMin()) / (ns.getMax() - ns.getMin()));
            int fillW = (int) (frac * barW);
            RenderUtil.gradientH(ctx, barX, barY, fillW, barH, Theme.ACCENT_DIM, Theme.ACCENT_HI);
            // thumb
            int thumbX = barX + Math.max(0, fillW - 2);
            RenderUtil.roundRect(ctx, thumbX, barY - 1, 3, barH + 2, 0xFFEFE8FF);
            String val = ns.getStep() >= 1 ? String.format("%d", ns.getValue().intValue())
                    : String.format("%.2f", ns.getValue());
            RenderUtil.drawRightText(ctx, val, x + w, y, Theme.TEXT_DIM, true);
        } else if (s instanceof ModeSetting ms) {
            String val = "\u25C0  " + ms.getValue() + "  \u25B6";
            RenderUtil.drawRightText(ctx, val, x + w, y, Theme.pulseAccent(), true);
        } else if (s instanceof ColorSetting cs) {
            int cw = 28, ch = 10;
            RenderUtil.roundRect(ctx, x + w - cw, y - 1, cw, ch, cs.getValue());
            RenderUtil.roundOutline(ctx, x + w - cw, y - 1, cw, ch, Theme.OUTLINE);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int totalW = CATEGORY_W + MODULE_W + SETTING_W + 12;
        int totalH = 320;
        int rootX = (this.width - totalW) / 2;
        int rootY = (this.height - totalH) / 2;
        int contentY = rootY + HEADER_H + 4;
        int contentH = totalH - HEADER_H - FOOTER_H - 4;

        int catX = rootX + 4;
        if (mouseX >= catX && mouseX <= catX + CATEGORY_W && mouseY >= contentY && mouseY <= contentY + contentH) {
            ModuleCategory[] cats = ModuleCategory.values();
            for (int i = 0; i < cats.length; i++) {
                int y = contentY + 6 + i * (ROW_H + 4);
                if (mouseY >= y && mouseY <= y + ROW_H) {
                    selectedCategory = cats[i];
                    moduleScroll = 0;
                    return true;
                }
            }
            return true;
        }

        int modX = catX + CATEGORY_W + 4;
        if (mouseX >= modX && mouseX <= modX + MODULE_W && mouseY >= contentY && mouseY <= contentY + contentH) {
            int listY = contentY + 4 + 20;
            int listH = contentH - (listY - contentY) - 4;
            List<Module> mods = visibleModules();
            int yCursor = listY + 2 - moduleScroll;
            for (Module m : mods) {
                if (mouseX >= modX + 4 && mouseX <= modX + MODULE_W - 4 &&
                        mouseY >= yCursor && mouseY <= yCursor + ROW_H) {
                    if (button == 0) {
                        m.toggle();
                    } else if (button == 1) {
                        selectedModule = m;
                        settingScroll = 0;
                    }
                    selectedModule = m;
                    return true;
                }
                yCursor += ROW_H + 3;
            }
            return true;
        }

        int setX = modX + MODULE_W + 4;
        if (selectedModule != null && mouseX >= setX && mouseX <= setX + SETTING_W) {
            int sy = contentY + 38 - settingScroll;
            for (Setting<?> s : selectedModule.getSettings()) {
                if (mouseY >= sy - 2 && mouseY <= sy + SETTING_ROW_H) {
                    handleSettingClick(s, button, mouseX, sy, setX + 8, SETTING_W - 16);
                    return true;
                }
                sy += SETTING_ROW_H + 4;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (draggingSetting instanceof NumberSetting ns) {
            int totalW = CATEGORY_W + MODULE_W + SETTING_W + 12;
            int rootX = (this.width - totalW) / 2;
            int setX = rootX + 4 + CATEGORY_W + 4 + MODULE_W + 4;
            int barX = setX + 8;
            int barW = SETTING_W - 16;
            float frac = MathUtil.clamp((float) ((mouseX - barX) / barW), 0F, 1F);
            double val = ns.getMin() + (ns.getMax() - ns.getMin()) * frac;
            double step = ns.getStep();
            val = Math.round(val / step) * step;
            ns.setValue(val);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingSetting = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        int totalW = CATEGORY_W + MODULE_W + SETTING_W + 12;
        int rootX = (this.width - totalW) / 2;
        int modX = rootX + 4 + CATEGORY_W + 4;
        int setX = modX + MODULE_W + 4;
        if (mouseX >= modX && mouseX <= modX + MODULE_W) {
            moduleScroll = Math.max(0, moduleScroll - (int) (vertical * 18));
            return true;
        }
        if (mouseX >= setX && mouseX <= setX + SETTING_W) {
            settingScroll = Math.max(0, settingScroll - (int) (vertical * 18));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void handleSettingClick(Setting<?> s, int button, double mouseX, int y, int x, int w) {
        if (s instanceof BooleanSetting bs) {
            bs.toggle();
        } else if (s instanceof ModeSetting ms) {
            if (button == 0) ms.cycle();
            else if (button == 1) {
                // reverse cycle
                List<String> modes = ms.getModes();
                int idx = modes.indexOf(ms.getValue());
                int prev = (idx - 1 + modes.size()) % modes.size();
                ms.setValue(modes.get(prev));
            }
        } else if (s instanceof NumberSetting ns) {
            draggingSetting = ns;
        } else if (s instanceof ColorSetting cs) {
            int[] presets = {
                    ColorUtil.argb(255, 168,  80, 255),
                    ColorUtil.argb(255, 220,  60, 220),
                    ColorUtil.argb(255,  90, 200, 255),
                    ColorUtil.argb(255,  90, 220, 130),
                    ColorUtil.argb(255, 240, 200,  80),
                    ColorUtil.argb(255, 230,  80, 100),
                    ColorUtil.argb(255, 255, 255, 255),
            };
            int cur = cs.getValue();
            int idx = -1;
            for (int i = 0; i < presets.length; i++) if (presets[i] == cur) { idx = i; break; }
            int next = (idx == -1) ? 0 : (idx + (button == 1 ? presets.length - 1 : 1)) % presets.length;
            cs.setValue(presets[next]);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_SHIFT || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
            this.close();
            return true;
        }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            moduleScroll = 0;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (chr >= 32 && chr < 127) {
            search += chr;
            moduleScroll = 0;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    private boolean isHover(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}
