package dev.aris.visuals.module.impl.visual;

import dev.aris.visuals.module.Module;
import dev.aris.visuals.module.ModuleCategory;
import dev.aris.visuals.module.setting.BooleanSetting;
import dev.aris.visuals.module.setting.ColorSetting;
import dev.aris.visuals.module.setting.ModeSetting;
import dev.aris.visuals.module.setting.NumberSetting;
import dev.aris.visuals.util.ColorUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

/**
 * Visual feedback that lives in the world (vs. {@link HitEffects} which lives
 * on the 2D HUD). Three independent effects:
 *
 * <ul>
 *   <li><b>Hit Ring</b> &mdash; a glowing circular halo at the player's feet
 *       that pulses out when you swing/connect a hit. Rendered by
 *       {@link dev.aris.visuals.render.HitVisualsRenderer}.</li>
 *   <li><b>Hit Particles</b> &mdash; sparks/glow particles bursting from the
 *       target entity on a successful hit.</li>
 *   <li><b>Jump Trail</b> &mdash; a ring of particles spawned beneath the player
 *       the instant they leave the ground.</li>
 * </ul>
 *
 * Plus a built-in <b>Hit Sound</b> preset selector.
 *
 * Purely cosmetic, client-side only. Triggered from
 * {@link dev.aris.visuals.ArisVisualsClient} via Fabric callbacks.
 */
public class HitVisuals extends Module {
    // Ring
    public final BooleanSetting ring = register(new BooleanSetting("Hit Ring", true));
    public final ColorSetting ringColor = register(new ColorSetting("Ring Color", ColorUtil.argb(255, 168, 80, 255)));
    public final ModeSetting ringStyle = register(new ModeSetting("Ring Style",
            "Chain: vertical bars. Pulse: smooth circle. Double: two stacked rings.",
            "Chain", "Chain", "Pulse", "Double"));
    public final NumberSetting ringRadius = register(new NumberSetting("Ring Radius", 1.6, 0.6, 5.0, 0.1));
    public final NumberSetting ringDuration = register(new NumberSetting("Ring Duration (ticks)", 12, 4, 40, 1));
    public final NumberSetting ringThickness = register(new NumberSetting("Ring Thickness", 2.0, 1.0, 5.0, 0.5));

    // Particles
    public final BooleanSetting particles = register(new BooleanSetting("Hit Particles", true));
    public final ModeSetting particleType = register(new ModeSetting("Particle Type",
            "Visual particles spawned on target when you hit it.",
            "Sparks", "Sparks", "Crit", "EndRod", "Flame", "Magic", "Hearts"));
    public final NumberSetting particleCount = register(new NumberSetting("Particle Count", 12, 2, 40, 1));

    // Jump trail
    public final BooleanSetting jumpTrail = register(new BooleanSetting("Jump Trail", true));
    public final ModeSetting jumpParticle = register(new ModeSetting("Jump Particle",
            "Particle ring spawned beneath you the moment you leave the ground.",
            "Spark", "Spark", "Cloud", "Portal", "Heart", "EndRod"));
    public final NumberSetting jumpParticleCount = register(new NumberSetting("Jump Particles", 14, 4, 32, 1));

    // Hit sound
    public final BooleanSetting hitSound = register(new BooleanSetting("Hit Sound", true));
    public final ModeSetting hitSoundPreset = register(new ModeSetting("Hit Sound Preset",
            "Built-in Minecraft sound played when you connect a hit.",
            "Chime", "Chime", "Pop", "Bell", "Anvil", "Bow", "Wood", "Trident"));
    public final NumberSetting hitSoundVolume = register(new NumberSetting("Hit Sound Volume", 0.8, 0.0, 1.0, 0.05));
    public final NumberSetting hitSoundPitch = register(new NumberSetting("Hit Sound Pitch", 1.2, 0.5, 2.0, 0.05));

    /** Ring lifetime counter (in ticks). Decremented per client tick. */
    private int ringTicks = 0;
    /** Tracks ground state so we can detect rising-edge (jump). */
    private boolean wasOnGround = true;

    public HitVisuals() {
        super("Hit Visuals", "World-space hit ring, hit particles, jump trail and custom hit sound.", ModuleCategory.VISUAL);
    }

    public int getRingTicks() { return ringTicks; }
    public int getRingDuration() { return ringDuration.getInt(); }

    @Override
    public void onTick() {
        if (ringTicks > 0) ringTicks--;

        MinecraftClient mc = MinecraftClient.getInstance();
        PlayerEntity p = mc.player;
        if (p == null || mc.world == null) {
            wasOnGround = true;
            return;
        }
        if (jumpTrail.getValue()) {
            boolean onGround = p.isOnGround();
            if (wasOnGround && !onGround && p.getVelocity().y > 0.05) {
                spawnJumpRing(p);
            }
            wasOnGround = onGround;
        } else {
            wasOnGround = p.isOnGround();
        }
    }

    /** Called from {@link dev.aris.visuals.ArisVisualsClient} on each player attack. */
    public void onAttackedEntity(Entity target) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        if (ring.getValue()) {
            ringTicks = ringDuration.getInt();
        }
        if (particles.getValue() && target != null) {
            spawnHitParticles(target);
        }
        if (hitSound.getValue()) {
            playHitSound(mc.player);
        }
    }

    private void spawnHitParticles(Entity target) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return;
        ParticleEffect effect = particleByName(particleType.getValue());
        int n = particleCount.getInt();
        double cx = target.getX();
        double cy = target.getY() + target.getHeight() * 0.5;
        double cz = target.getZ();
        double spread = target.getWidth() * 0.5;
        for (int i = 0; i < n; i++) {
            double vx = (mc.world.random.nextDouble() - 0.5) * 0.6;
            double vy =  mc.world.random.nextDouble() * 0.4;
            double vz = (mc.world.random.nextDouble() - 0.5) * 0.6;
            mc.world.addParticle(effect,
                    cx + (mc.world.random.nextDouble() - 0.5) * spread,
                    cy + (mc.world.random.nextDouble() - 0.5) * spread,
                    cz + (mc.world.random.nextDouble() - 0.5) * spread,
                    vx, vy, vz);
        }
    }

    private void spawnJumpRing(PlayerEntity p) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return;
        ParticleEffect effect = jumpParticleByName(jumpParticle.getValue());
        int n = jumpParticleCount.getInt();
        double cx = p.getX();
        double cy = p.getY() + 0.05;
        double cz = p.getZ();
        double radius = 0.5;
        for (int i = 0; i < n; i++) {
            double a = (i / (double) n) * Math.PI * 2.0;
            double ox = Math.cos(a) * radius;
            double oz = Math.sin(a) * radius;
            mc.world.addParticle(effect,
                    cx + ox, cy, cz + oz,
                    ox * 0.4, 0.05, oz * 0.4);
        }
    }

    private void playHitSound(PlayerEntity p) {
        SoundEvent sound = soundByPreset(hitSoundPreset.getValue());
        if (sound == null) return;
        p.playSound(sound, hitSoundVolume.getFloat(), hitSoundPitch.getFloat());
    }

    private static ParticleEffect particleByName(String name) {
        return switch (name) {
            case "Crit"    -> ParticleTypes.CRIT;
            case "EndRod"  -> ParticleTypes.END_ROD;
            case "Flame"   -> ParticleTypes.FLAME;
            case "Magic"   -> ParticleTypes.WITCH;
            case "Hearts"  -> ParticleTypes.HEART;
            default        -> ParticleTypes.ENCHANTED_HIT; // "Sparks"
        };
    }

    private static ParticleEffect jumpParticleByName(String name) {
        return switch (name) {
            case "Cloud"   -> ParticleTypes.CLOUD;
            case "Portal"  -> ParticleTypes.PORTAL;
            case "Heart"   -> ParticleTypes.HEART;
            case "EndRod"  -> ParticleTypes.END_ROD;
            default        -> ParticleTypes.ENCHANTED_HIT; // "Spark"
        };
    }

    private static SoundEvent soundByPreset(String name) {
        return switch (name) {
            case "Pop"      -> SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
            case "Bell"     -> SoundEvents.BLOCK_NOTE_BLOCK_BELL.value();
            case "Anvil"    -> SoundEvents.BLOCK_ANVIL_LAND;
            case "Bow"      -> SoundEvents.ENTITY_ARROW_HIT_PLAYER;
            case "Wood"     -> SoundEvents.BLOCK_WOOD_HIT;
            case "Trident"  -> SoundEvents.ITEM_TRIDENT_HIT;
            default         -> SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME; // "Chime"
        };
    }
}
