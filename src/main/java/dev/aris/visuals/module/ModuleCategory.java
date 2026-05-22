package dev.aris.visuals.module;

public enum ModuleCategory {
    VISUAL("Visual"),
    HUD("HUD"),
    RENDER("Render"),
    MISC("Misc");

    private final String displayName;

    ModuleCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
