package dev.aris.visuals;

import dev.aris.visuals.config.ConfigManager;
import dev.aris.visuals.module.ModuleManager;
import dev.aris.visuals.module.impl.hud.TargetHud;
import dev.aris.visuals.module.impl.misc.CustomTitle;
import dev.aris.visuals.module.impl.visual.HitEffects;
import dev.aris.visuals.render.EspRenderer;
import dev.aris.visuals.ui.ArisTitleScreen;
import dev.aris.visuals.ui.ClickGuiScreen;
import dev.aris.visuals.ui.HudEditorScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class ArisVisualsClient implements ClientModInitializer {

    public static KeyBinding openGuiKey;
    public static KeyBinding openHudEditorKey;

    @Override
    public void onInitializeClient() {
        ArisVisuals.LOGGER.info("[{}] client init", ArisVisuals.NAME);

        // Module registry must come before config load
        ModuleManager.INSTANCE.init();
        ConfigManager.INSTANCE.load();

        // Keybinds
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.arisvisuals.open_gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.arisvisuals"
        ));
        openHudEditorKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.arisvisuals.open_hud",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F4,
                "category.arisvisuals"
        ));

        // ESP world-space renderer
        EspRenderer.register();

        // Hit feedback: register a global attack callback so HitEffects can
        // animate a hitmarker and TargetHud can latch onto last-hit entities.
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            HitEffects he = ModuleManager.INSTANCE.get(HitEffects.class);
            if (he != null && he.isEnabled()) {
                he.onAttackedEntity();
            }
            if (entity instanceof LivingEntity le) {
                TargetHud th = ModuleManager.INSTANCE.get(TargetHud.class);
                if (th != null) th.notifyHit(le);
            }
            return ActionResult.PASS;
        });

        // Tick
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Always run module tick (used by FullBright, Zoom etc. even on title screen)
            ModuleManager.INSTANCE.onTick();

            // Title screen swap — runs even before login
            CustomTitle ct = ModuleManager.INSTANCE.get(CustomTitle.class);
            if (ct != null && ct.isEnabled()
                    && client.currentScreen instanceof TitleScreen
                    && !(client.currentScreen instanceof ArisTitleScreen)) {
                client.setScreen(new ArisTitleScreen());
            }

            // In-game key shortcuts
            if (client.player == null) return;
            while (openGuiKey.wasPressed()) {
                client.setScreen(new ClickGuiScreen());
            }
            while (openHudEditorKey.wasPressed()) {
                client.setScreen(new HudEditorScreen());
            }
        });

        // HUD
        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.options.hudHidden) return;
            ModuleManager.INSTANCE.onRenderHud(ctx, tickCounter.getTickDelta(false));
        });

        // Save on shutdown
        Runtime.getRuntime().addShutdownHook(new Thread(() -> ConfigManager.INSTANCE.save(), "ArisVisuals-Save"));
    }
}
