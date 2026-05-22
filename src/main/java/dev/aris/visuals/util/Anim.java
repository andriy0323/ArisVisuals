package dev.aris.visuals.util;

/**
 * Small reusable animation helper — eases a value from `current` toward `target`
 * with a frame-rate independent factor.
 */
public final class Anim {
    private Anim() {}

    private static long last = System.nanoTime();
    private static float dt = 1f / 60f;

    public static void tick() {
        long now = System.nanoTime();
        dt = Math.min(0.1f, (now - last) / 1e9f);
        last = now;
    }

    public static float delta() {
        return dt;
    }

    /** Exponential ease: `current` moves to `target` with smoothness factor (higher = faster). */
    public static float ease(float current, float target, float speed) {
        float factor = 1f - (float) Math.exp(-speed * dt);
        return current + (target - current) * factor;
    }

    public static double ease(double current, double target, double speed) {
        double factor = 1.0 - Math.exp(-speed * dt);
        return current + (target - current) * factor;
    }

    /** Smoothstep 0..1. */
    public static float smoothstep(float t) {
        if (t <= 0) return 0;
        if (t >= 1) return 1;
        return t * t * (3 - 2 * t);
    }

    /** Cubic ease-out: `t` in [0, 1] -> eased 0..1. */
    public static float easeOutCubic(float t) {
        if (t <= 0) return 0;
        if (t >= 1) return 1;
        float u = 1f - t;
        return 1f - u * u * u;
    }
}
