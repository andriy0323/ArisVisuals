package dev.aris.visuals.mixin;

import dev.aris.visuals.module.ModuleManager;
import dev.aris.visuals.module.impl.visual.NoFog;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Fog;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BackgroundRenderer.class)
public abstract class BackgroundRendererMixin {

    @Inject(method = "applyFog(Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/BackgroundRenderer$FogType;Lorg/joml/Vector4f;FZF)Lnet/minecraft/client/render/Fog;",
            at = @At("RETURN"),
            cancellable = true)
    private static void aris_modifyFog(Camera camera, BackgroundRenderer.FogType fogType, Vector4f color, float viewDistance, boolean thickenFog, float tickDelta, CallbackInfoReturnable<Fog> cir) {
        NoFog mod = ModuleManager.INSTANCE.get(NoFog.class);
        if (mod == null || !mod.isEnabled()) return;

        Fog current = cir.getReturnValue();
        if (current == null) return;

        if (mod.world.getValue()) {
            cir.setReturnValue(new Fog(
                    Math.max(current.start(), viewDistance * 1.2F),
                    viewDistance * 4.0F,
                    current.shape(),
                    current.red(),
                    current.green(),
                    current.blue(),
                    current.alpha()
            ));
        }
    }
}
