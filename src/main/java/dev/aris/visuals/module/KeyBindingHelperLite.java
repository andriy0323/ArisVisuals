package dev.aris.visuals.module;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

/**
 * Simple per-frame edge detector for module hotkeys. Avoids holding down a key
 * causing rapid toggle cycles.
 */
public final class KeyBindingHelperLite {
    private static final Map<Integer, Boolean> previous = new HashMap<>();

    private KeyBindingHelperLite() {}

    public static boolean isPressed(int key) {
        long handle = MinecraftClient.getInstance().getWindow().getHandle();
        boolean down = GLFW.glfwGetKey(handle, key) == GLFW.GLFW_PRESS;
        boolean prev = previous.getOrDefault(key, false);
        previous.put(key, down);

        // Don't trigger while a screen has focus (so typing in chat doesn't toggle modules)
        if (MinecraftClient.getInstance().currentScreen != null) return false;

        return down && !prev;
    }

    public static boolean isHeld(int key) {
        long handle = MinecraftClient.getInstance().getWindow().getHandle();
        return GLFW.glfwGetKey(handle, key) == GLFW.GLFW_PRESS;
    }
}
