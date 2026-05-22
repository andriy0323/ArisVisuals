package dev.aris.visuals.ui;

import dev.aris.visuals.alts.Alt;
import dev.aris.visuals.alts.AltManager;
import dev.aris.visuals.ui.widget.NeonButton;
import dev.aris.visuals.util.Anim;
import dev.aris.visuals.util.ColorUtil;
import dev.aris.visuals.util.RenderUtil;
import dev.aris.visuals.util.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Alt-manager screen: list of stored alt usernames, with Login / Add / Rename /
 * Remove actions. Persistence + session swap are delegated to {@link AltManager}.
 *
 * <p>Layout:</p>
 * <ul>
 *   <li>Top: header with current username</li>
 *   <li>Middle: scrollable card list; one row per alt</li>
 *   <li>Bottom: text field + Add button + Back button</li>
 * </ul>
 */
public class AltManagerScreen extends Screen {

    private final Screen parent;

    private TextFieldWidget nameField;
    private NeonButton addButton;
    private NeonButton backButton;
    private NeonButton loginButton;
    private NeonButton removeButton;
    private NeonButton renameButton;

    private int scroll = 0;
    private Alt selected = null;
    /** Per-alt hover ease for nice row glow. */
    private final java.util.Map<Alt, Float> hoverT = new java.util.HashMap<>();
    /** Renaming mode. */
    private boolean renaming = false;
    private TextFieldWidget renameField;

    public AltManagerScreen(Screen parent) {
        super(Text.literal("Alt Manager"));
        this.parent = parent;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    protected void init() {
        super.init();
        int cx = this.width / 2;

        nameField = new TextFieldWidget(this.textRenderer, cx - 156, this.height - 32, 200, 20,
                Text.literal("Username"));
        nameField.setMaxLength(16);
        nameField.setPlaceholder(Text.literal("New username\u2026"));
        this.addDrawableChild(nameField);

        addButton = new NeonButton(cx + 50, this.height - 32, 50, 20,
                Text.literal("Add"),
                b -> doAdd());
        this.addDrawableChild(addButton);

        backButton = new NeonButton(cx + 104, this.height - 32, 60, 20,
                Text.literal("Back"),
                b -> this.client.setScreen(parent));
        this.addDrawableChild(backButton);

        loginButton = new NeonButton(this.width - 156, 32, 70, 20,
                Text.literal("Login"),
                b -> doLogin());
        this.addDrawableChild(loginButton);

        renameButton = new NeonButton(this.width - 82, 32, 70, 20,
                Text.literal("Rename"),
                b -> startRename());
        this.addDrawableChild(renameButton);

        removeButton = new NeonButton(this.width - 156, 56, 144, 20,
                Text.literal("Remove"),
                b -> doRemove());
        this.addDrawableChild(removeButton);

        renameField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, this.height / 2 - 10, 200, 20,
                Text.literal("Rename"));
        renameField.setMaxLength(16);
        renameField.setVisible(false);
        this.addDrawableChild(renameField);

        AltManager.INSTANCE.load();
    }

    private void doAdd() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) return;
        if (name.length() > 16 || !name.matches("[A-Za-z0-9_]+")) return;
        AltManager.INSTANCE.add(new Alt(name));
        nameField.setText("");
    }

    private void doLogin() {
        if (selected == null) return;
        AltManager.INSTANCE.login(selected);
    }

    private void doRemove() {
        if (selected == null) return;
        AltManager.INSTANCE.remove(selected);
        selected = null;
    }

    private void startRename() {
        if (selected == null) return;
        renaming = true;
        renameField.setText(selected.getName());
        renameField.setVisible(true);
        this.setFocused(renameField);
    }

    private void commitRename() {
        if (!renaming || selected == null) {
            renaming = false;
            renameField.setVisible(false);
            return;
        }
        String n = renameField.getText().trim();
        if (!n.isEmpty() && n.length() <= 16 && n.matches("[A-Za-z0-9_]+")) {
            AltManager.INSTANCE.rename(selected, n);
        }
        renaming = false;
        renameField.setVisible(false);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long elapsed = System.currentTimeMillis();

        // backdrop
        ctx.fillGradient(0, 0, this.width, this.height,
                ColorUtil.argb(255, 12,  4, 28),
                ColorUtil.argb(255,  3,  1, 12));

        // grid
        int spacing = 24;
        int offset = (int) ((elapsed / 60L) % spacing);
        int gridColor = ColorUtil.argb(35, 130, 70, 220);
        for (int x = offset; x < this.width; x += spacing) ctx.fill(x, 0, x + 1, this.height, gridColor);
        for (int y = offset; y < this.height; y += spacing) ctx.fill(0, y, this.width, y + 1, gridColor);

        // header
        RenderUtil.drawText(ctx, "ALT MANAGER", 16, 14, Theme.pulseAccent(), true);
        String currentName = "Current: " + MinecraftClient.getInstance().getSession().getUsername();
        RenderUtil.drawText(ctx, currentName, 16, 30, Theme.TEXT_DIM, true);

        // list panel
        int listX = 16, listY = 56;
        int listW = this.width - 188;
        int listH = this.height - listY - 50;
        RenderUtil.roundRect(ctx, listX, listY, listW, listH, Theme.PANEL);
        RenderUtil.roundOutline(ctx, listX, listY, listW, listH, Theme.OUTLINE);

        List<Alt> all = AltManager.INSTANCE.getAlts();
        int rowH = 28;
        int totalContent = all.size() * (rowH + 4);
        int maxScroll = Math.max(0, totalContent - listH + 8);
        if (scroll > maxScroll) scroll = maxScroll;
        if (scroll < 0) scroll = 0;

        ctx.enableScissor(listX + 1, listY + 1, listX + listW - 1, listY + listH - 1);
        int yCursor = listY + 6 - scroll;
        for (Alt a : all) {
            boolean hover = mouseX >= listX + 4 && mouseX <= listX + listW - 4
                    && mouseY >= yCursor && mouseY <= yCursor + rowH;
            boolean sel = a == selected;
            float ht = hoverT.getOrDefault(a, 0f);
            ht = Anim.ease(ht, (hover || sel) ? 1f : 0f, 12f);
            hoverT.put(a, ht);

            int bg = ColorUtil.lerp(Theme.PANEL_LIGHT, Theme.PANEL_HOVER, ht);
            if (sel) bg = ColorUtil.lerp(bg, Theme.ACCENT_DIM, 0.5f);
            RenderUtil.roundRect(ctx, listX + 4, yCursor, listW - 8, rowH, bg);
            RenderUtil.rect(ctx, listX + 4, yCursor, 2, rowH, sel ? Theme.pulseAccent() : Theme.OUTLINE);

            RenderUtil.drawText(ctx, a.getName(),
                    listX + 12, yCursor + 5, Theme.TEXT, true);
            String sub = "UUID " + a.getUuid().toString().substring(0, 13) + "\u2026";
            RenderUtil.drawText(ctx, sub,
                    listX + 12, yCursor + 16, Theme.TEXT_DIM, true);

            if (a.getLastUsed() > 0) {
                String date = "last: " + new SimpleDateFormat("dd MMM HH:mm").format(new Date(a.getLastUsed()));
                RenderUtil.drawRightText(ctx, date, listX + listW - 10, yCursor + 9, Theme.TEXT_DIM, true);
            }

            yCursor += rowH + 4;
        }
        ctx.disableScissor();

        if (totalContent > listH) {
            int barH = Math.max(20, (int) ((float) listH * listH / totalContent));
            int barY = (int) (listY + ((float) scroll / Math.max(1, totalContent - listH)) * (listH - barH));
            RenderUtil.roundRect(ctx, listX + listW - 5, barY, 3, barH, Theme.pulseAccent());
        }

        if (all.isEmpty()) {
            RenderUtil.drawCenteredText(ctx, "No alts yet \u2014 add one below.",
                    listX + listW / 2, listY + listH / 2 - 4, Theme.TEXT_DIM, true);
        }

        // action panel
        int panelX = this.width - 172;
        RenderUtil.roundRect(ctx, panelX, listY + 24, 156, listH - 24, Theme.PANEL);
        RenderUtil.roundOutline(ctx, panelX, listY + 24, 156, listH - 24, Theme.OUTLINE);
        if (selected != null) {
            RenderUtil.drawText(ctx, "Selected:", panelX + 8, listY + 32, Theme.TEXT_DIM, true);
            RenderUtil.drawText(ctx, selected.getName(), panelX + 8, listY + 44, Theme.pulseAccent(), true);
            String hint = "Login switches the\nsession in place.\nWorks for offline\nservers + singleplayer.";
            int hy = listY + 60;
            for (String line : hint.split("\n")) {
                RenderUtil.drawText(ctx, line, panelX + 8, hy, Theme.TEXT_DIM, true);
                hy += RenderUtil.textHeight() + 1;
            }
        } else {
            RenderUtil.drawText(ctx, "Click an alt to", panelX + 8, listY + 32, Theme.TEXT_DIM, true);
            RenderUtil.drawText(ctx, "select it.", panelX + 8, listY + 44, Theme.TEXT_DIM, true);
        }

        // rename modal
        if (renaming) {
            ctx.fill(0, 0, this.width, this.height, ColorUtil.argb(180, 0, 0, 0));
            int mw = 240, mh = 64;
            int mx = (this.width - mw) / 2, my = (this.height - mh) / 2;
            RenderUtil.roundRect(ctx, mx, my, mw, mh, Theme.PANEL);
            RenderUtil.roundOutline(ctx, mx, my, mw, mh, Theme.pulseAccent());
            RenderUtil.drawCenteredText(ctx, "Rename alt", this.width / 2, my + 8, Theme.pulseAccent(), true);
            RenderUtil.drawCenteredText(ctx, "Enter to confirm, Esc to cancel", this.width / 2, my + mh - 12, Theme.TEXT_DIM, true);
        } else {
            renameField.setVisible(false);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // List row hit-test
        int listX = 16, listY = 56;
        int listW = this.width - 188;
        int listH = this.height - listY - 50;
        if (mouseX >= listX && mouseX <= listX + listW && mouseY >= listY && mouseY <= listY + listH) {
            int rowH = 28;
            List<Alt> all = AltManager.INSTANCE.getAlts();
            int yCursor = listY + 6 - scroll;
            for (Alt a : all) {
                if (mouseY >= yCursor && mouseY <= yCursor + rowH) {
                    selected = a;
                    return true;
                }
                yCursor += rowH + 4;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll -= (int) (vertical * 18);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (renaming) {
            if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER) {
                commitRename();
                return true;
            }
            if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
                renaming = false;
                renameField.setVisible(false);
                return true;
            }
        }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
            this.client.setScreen(parent);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
