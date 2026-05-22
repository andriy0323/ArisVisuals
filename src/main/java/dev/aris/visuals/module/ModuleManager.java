package dev.aris.visuals.module;

import dev.aris.visuals.ArisVisuals;
import dev.aris.visuals.module.impl.hud.ArmorHud;
import dev.aris.visuals.module.impl.hud.BpsHud;
import dev.aris.visuals.module.impl.hud.ClockHud;
import dev.aris.visuals.module.impl.hud.CoordsHud;
import dev.aris.visuals.module.impl.hud.FpsHud;
import dev.aris.visuals.module.impl.hud.PingHud;
import dev.aris.visuals.module.impl.hud.PotionHud;
import dev.aris.visuals.module.impl.hud.TargetHud;
import dev.aris.visuals.module.impl.hud.WatermarkHud;
import dev.aris.visuals.module.impl.visual.Animations;
import dev.aris.visuals.module.impl.visual.Esp;
import dev.aris.visuals.module.impl.visual.FullBright;
import dev.aris.visuals.module.impl.visual.HitEffects;
import dev.aris.visuals.module.impl.visual.HitVisuals;
import dev.aris.visuals.module.impl.visual.NoFog;
import dev.aris.visuals.module.impl.visual.NoHurtCam;
import dev.aris.visuals.module.impl.visual.SkyboxColor;
import dev.aris.visuals.module.impl.visual.ViewModel;
import dev.aris.visuals.module.impl.visual.Zoom;
import dev.aris.visuals.module.impl.misc.CustomMenu;
import dev.aris.visuals.module.impl.misc.CustomTitle;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ModuleManager {
    public static final ModuleManager INSTANCE = new ModuleManager();

    private final List<Module> modules = new ArrayList<>();
    private final Map<ModuleCategory, List<Module>> byCategory = new EnumMap<>(ModuleCategory.class);
    private boolean initialized = false;

    public void init() {
        if (initialized) return;
        initialized = true;

        // Visual / Render
        register(new Zoom());
        register(new FullBright());
        register(new NoFog());
        register(new NoHurtCam());
        register(new Animations());
        register(new SkyboxColor());
        register(new ViewModel());
        register(new HitEffects());
        register(new HitVisuals());
        register(new Esp());

        // HUD
        register(new WatermarkHud());
        register(new FpsHud());
        register(new CoordsHud());
        register(new ClockHud());
        register(new BpsHud());
        register(new PingHud());
        register(new ArmorHud());
        register(new PotionHud());
        register(new TargetHud());

        // Misc
        register(new CustomTitle());
        register(new CustomMenu());

        ArisVisuals.LOGGER.info("[ArisVisuals] registered {} modules", modules.size());
    }

    public void register(Module module) {
        modules.add(module);
        byCategory.computeIfAbsent(module.getCategory(), c -> new ArrayList<>()).add(module);
    }

    public List<Module> getModules() {
        return modules;
    }

    /**
     * Returns a stable, cached list of modules in the given category.
     * Safe to call every frame — no per-call allocation.
     */
    public List<Module> getByCategory(ModuleCategory category) {
        List<Module> list = byCategory.get(category);
        return list == null ? Collections.emptyList() : list;
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T get(Class<T> clazz) {
        for (Module m : modules) if (m.getClass() == clazz) return (T) m;
        return null;
    }

    public boolean isEnabled(Class<? extends Module> clazz) {
        Module m = get(clazz);
        return m != null && m.isEnabled();
    }

    public void onTick() {
        for (Module m : modules) {
            int k = m.getKeyCode();
            if (k > 0 && KeyBindingHelperLite.isPressed(k)) {
                m.toggle();
            }
            if (m.isEnabled()) m.onTick();
        }
    }

    public void onRenderHud(DrawContext ctx, float tickDelta) {
        for (Module m : modules) {
            if (m.isEnabled()) m.onRenderHud(ctx, tickDelta);
        }
    }

    public List<KeyBinding> dummy() {
        return List.of();
    }
}
