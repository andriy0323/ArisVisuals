package dev.aris.visuals.module.impl.visual;

import dev.aris.visuals.module.Module;
import dev.aris.visuals.module.ModuleCategory;
import dev.aris.visuals.module.setting.BooleanSetting;
import dev.aris.visuals.module.setting.ColorSetting;
import dev.aris.visuals.module.setting.ModeSetting;
import dev.aris.visuals.module.setting.NumberSetting;
import dev.aris.visuals.util.ColorUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;

/**
 * Visual ESP — draws coloured outlines around in-world entities so they're
 * easier to see. Purely client-side rendering; no automation, no targeting,
 * no anti-cheat-evading mechanics. Implemented in
 * {@link dev.aris.visuals.render.EspRenderer}.
 */
public class Esp extends Module {
    public final ModeSetting mode = register(new ModeSetting("Mode", "Box / Tracer / Both.", "Box", "Box", "Tracer", "Both"));
    public final BooleanSetting players = register(new BooleanSetting("Players", true));
    public final BooleanSetting hostile = register(new BooleanSetting("Hostile Mobs", true));
    public final BooleanSetting passive = register(new BooleanSetting("Passive Mobs", true));
    public final BooleanSetting items   = register(new BooleanSetting("Items", true));
    public final BooleanSetting throughWalls = register(new BooleanSetting("Through Walls", true));
    public final BooleanSetting nameTag = register(new BooleanSetting("Name Tag", true));
    public final BooleanSetting healthInName = register(new BooleanSetting("Health In Name", true));
    public final NumberSetting alpha = register(new NumberSetting("Alpha", 200, 30, 255, 1));
    public final NumberSetting maxDistance = register(new NumberSetting("Max Distance", 64, 8, 256, 1));

    public final ColorSetting playerColor  = register(new ColorSetting("Player Color",  ColorUtil.argb(255, 168,  80, 255)));
    public final ColorSetting hostileColor = register(new ColorSetting("Hostile Color", ColorUtil.argb(255, 230,  80, 100)));
    public final ColorSetting passiveColor = register(new ColorSetting("Passive Color", ColorUtil.argb(255, 110, 220, 130)));
    public final ColorSetting itemColor    = register(new ColorSetting("Item Color",    ColorUtil.argb(255, 240, 200,  80)));

    public Esp() {
        super("ESP", "Coloured outlines around players, mobs and items.", ModuleCategory.RENDER);
    }

    /** Returns true if this entity should be rendered, false otherwise. */
    public boolean accepts(Entity entity) {
        if (entity == null) return false;
        if (entity.isRemoved()) return false;
        if (entity instanceof PlayerEntity) return players.getValue();
        if (entity instanceof Monster || entity instanceof HostileEntity) return hostile.getValue();
        if (entity instanceof PassiveEntity) return passive.getValue();
        if (entity instanceof ItemEntity) return items.getValue();
        if (entity instanceof LivingEntity) return passive.getValue(); // catch-all
        return false;
    }

    /** Returns the colour that should be used for this entity. */
    public int colorFor(Entity entity) {
        int base;
        if (entity instanceof PlayerEntity) base = playerColor.getValue();
        else if (entity instanceof Monster || entity instanceof HostileEntity) base = hostileColor.getValue();
        else if (entity instanceof PassiveEntity) base = passiveColor.getValue();
        else if (entity instanceof ItemEntity) base = itemColor.getValue();
        else base = passiveColor.getValue();
        int a = (int) alpha.getValue().doubleValue();
        return ColorUtil.withAlpha(base, a);
    }
}
