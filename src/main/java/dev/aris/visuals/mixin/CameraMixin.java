package dev.aris.visuals.mixin;

import dev.aris.visuals.module.ModuleManager;
import dev.aris.visuals.module.impl.visual.HitEffects;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Shadow private float yaw;
    @Shadow private float pitch;

    /**
     * After the camera has been positioned for the frame, add a small jitter
     * if {@link HitEffects} is currently flashing and has shake enabled.
     */
    @Inject(
            method = "update(Lnet/minecraft/world/BlockView;Lnet/minecraft/entity/Entity;ZZF)V",
            at = @At("RETURN")
    )
    private void aris$applyShake(BlockView area, Entity focused, boolean thirdPerson, boolean inverseView,
                                 float tickDelta, CallbackInfo ci) {
        HitEffects he = ModuleManager.INSTANCE.get(HitEffects.class);
        if (he == null || !he.isEnabled()) return;
        if (!he.shake.getValue() || he.flashTicks <= 0) return;

        float jitter = he.currentShakeOffset() * 4.0F;
        this.setRotation(this.yaw + jitter, this.pitch + jitter * 0.6F);
    }
}
