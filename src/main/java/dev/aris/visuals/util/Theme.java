package dev.aris.visuals.util;

/**
 * Centralised palette for the Aris UI. Tuned for the "Aris purple neon"
 * look — deep indigo backgrounds with violet / magenta accents.
 */
public final class Theme {
    private Theme() {}

    public static final int BG_OUTER     = ColorUtil.argb(235,  8,  4, 18);
    public static final int BG_INNER     = ColorUtil.argb(245, 14,  8, 26);
    public static final int PANEL        = ColorUtil.argb(240, 22, 14, 38);
    public static final int PANEL_LIGHT  = ColorUtil.argb(240, 34, 22, 56);
    public static final int PANEL_HOVER  = ColorUtil.argb(240, 50, 30, 80);

    /** Primary accent — Aris violet. */
    public static final int ACCENT       = ColorUtil.argb(255, 168, 80, 255);
    /** Secondary accent — magenta highlight used for glow. */
    public static final int ACCENT_HI    = ColorUtil.argb(255, 218, 110, 255);
    /** Dimmer indigo for off-states. */
    public static final int ACCENT_DIM   = ColorUtil.argb(255,  80,  50, 130);

    public static final int OUTLINE      = ColorUtil.argb(255,  70,  44, 110);
    public static final int OUTLINE_HI   = ColorUtil.argb(255, 168,  80, 255);

    public static final int TEXT         = 0xFFEFE8FF;
    public static final int TEXT_DIM     = 0xFF9890B2;
    public static final int TEXT_OFF     = 0xFF65607F;

    public static final int OK           = ColorUtil.argb(255,  90, 220, 130);
    public static final int BAD          = ColorUtil.argb(255, 230,  80, 100);

    /** Animated accent — slowly pulses brightness; perfect for borders. */
    public static int pulseAccent() {
        float t = (float) (0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 600.0));
        return ColorUtil.lerp(ACCENT, ACCENT_HI, t);
    }
}
