package dev.aris.visuals.render;

import dev.aris.visuals.module.ModuleManager;
import dev.aris.visuals.module.impl.visual.HitVisuals;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * Draws the in-world hit ring around the player. Activates when
 * {@link HitVisuals#getRingTicks()} is positive (set by the attack callback).
 *
 * <p>Rendered into {@link WorldRenderEvents#AFTER_TRANSLUCENT} so it sits on
 * top of geometry but below the HUD — the same rendering window as ESP.</p>
 */
public final class HitVisualsRenderer {
    private HitVisualsRenderer() {}

    private static final int RING_SEGMENTS = 48;

    public static void register() {
        WorldRenderEvents.AFTER_TRANSLUCENT.register(HitVisualsRenderer::render);
    }

    private static void render(net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext ctx) {
        HitVisuals hv = ModuleManager.INSTANCE.get(HitVisuals.class);
        if (hv == null || !hv.isEnabled()) return;
        if (!hv.ring.getValue()) return;
        int ticks = hv.getRingTicks();
        if (ticks <= 0) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        PlayerEntity p = mc.player;
        if (p == null) return;

        float tickDelta = ctx.tickCounter().getTickDelta(false);
        Vec3d pos = p.getLerpedPos(tickDelta);

        MatrixStack matrices = ctx.matrixStack();
        VertexConsumerProvider consumers = ctx.consumers();
        if (matrices == null || consumers == null) return;
        Camera camera = ctx.camera();
        Vec3d camPos = camera.getPos();

        VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());

        int duration = Math.max(1, hv.getRingDuration());
        // life: 1 at spawn, 0 at end of decay
        float life = Math.max(0f, Math.min(1f, (ticks - tickDelta) / (float) duration));
        // ring grows slightly from its base radius as it fades
        float baseR = hv.ringRadius.getFloat();
        float radius = baseR * (1.0f + (1.0f - life) * 0.35f);

        int color = hv.ringColor.getValue();
        int baseAlpha = (color >>> 24) & 0xFF;
        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >>  8) & 0xFF) / 255f;
        float b = ( color        & 0xFF) / 255f;
        float a = (baseAlpha / 255f) * life;

        matrices.push();
        matrices.translate(-camPos.x, -camPos.y, -camPos.z);

        String style = hv.ringStyle.getValue();
        double cx = pos.x;
        double cy = pos.y + 0.05; // just above feet
        double cz = pos.z;

        switch (style) {
            case "Chain"  -> drawChainRing(matrices, lines, cx, cy, cz, radius, hv.ringThickness.getFloat(), r, g, b, a);
            case "Double" -> {
                drawCircle(matrices, lines, cx, cy + 0.02, cz, radius, r, g, b, a);
                drawCircle(matrices, lines, cx, cy + radius * 0.9, cz, radius * 0.65f, r, g, b, a * 0.7f);
            }
            default       -> drawPulseRing(matrices, lines, cx, cy, cz, radius, hv.ringThickness.getFloat(), r, g, b, a);
        }

        matrices.pop();
    }

    /** Plain horizontal circle. */
    private static void drawCircle(MatrixStack matrices, VertexConsumer vc,
                                   double cx, double cy, double cz, float radius,
                                   float r, float g, float b, float a) {
        MatrixStack.Entry e = matrices.peek();
        double step = Math.PI * 2.0 / RING_SEGMENTS;
        double px = cx + radius, pz = cz;
        for (int i = 1; i <= RING_SEGMENTS; i++) {
            double angle = i * step;
            double nx = cx + Math.cos(angle) * radius;
            double nz = cz + Math.sin(angle) * radius;
            vc.vertex(e, (float) px, (float) cy, (float) pz).color(r, g, b, a).normal(e, 0f, 1f, 0f);
            vc.vertex(e, (float) nx, (float) cy, (float) nz).color(r, g, b, a).normal(e, 0f, 1f, 0f);
            px = nx; pz = nz;
        }
    }

    /** Pulse ring: two stacked circles, slight altitude offset for thickness illusion. */
    private static void drawPulseRing(MatrixStack matrices, VertexConsumer vc,
                                      double cx, double cy, double cz, float radius, float thickness,
                                      float r, float g, float b, float a) {
        int layers = (int) Math.max(1f, thickness);
        for (int i = 0; i < layers; i++) {
            float ly = (float) cy + i * 0.04f;
            drawCircle(matrices, vc, cx, ly, cz, radius - i * 0.02f, r, g, b, a);
        }
    }

    /** Chain ring: alternating vertical bars around the circumference. */
    private static void drawChainRing(MatrixStack matrices, VertexConsumer vc,
                                      double cx, double cy, double cz, float radius, float thickness,
                                      float r, float g, float b, float a) {
        MatrixStack.Entry e = matrices.peek();
        double step = Math.PI * 2.0 / RING_SEGMENTS;
        float h = 0.15f * thickness;
        for (int i = 0; i < RING_SEGMENTS; i++) {
            double angle = i * step;
            double x = cx + Math.cos(angle) * radius;
            double z = cz + Math.sin(angle) * radius;
            // alternate bars: even ones go up, odd ones down — gives a chain look
            float ya = (i % 2 == 0) ? 0f : -h * 0.6f;
            float yb = (i % 2 == 0) ? h  :  h * 0.4f;
            vc.vertex(e, (float) x, (float) cy + ya, (float) z).color(r, g, b, a).normal(e, 0f, 1f, 0f);
            vc.vertex(e, (float) x, (float) cy + yb, (float) z).color(r, g, b, a).normal(e, 0f, 1f, 0f);
        }
        // base circle to tie everything together
        drawCircle(matrices, vc, cx, cy, cz, radius, r, g, b, a);
    }
}
