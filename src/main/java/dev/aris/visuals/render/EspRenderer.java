package dev.aris.visuals.render;

import dev.aris.visuals.module.ModuleManager;
import dev.aris.visuals.module.impl.visual.Esp;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/**
 * World-space rendering for the {@link Esp} module. Wires into
 * {@link WorldRenderEvents#AFTER_TRANSLUCENT} so it draws over the world but
 * before the HUD.
 */
public final class EspRenderer {
    private EspRenderer() {}

    public static void register() {
        WorldRenderEvents.AFTER_TRANSLUCENT.register(EspRenderer::render);
    }

    private static void render(net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext ctx) {
        Esp esp = ModuleManager.INSTANCE.get(Esp.class);
        if (esp == null || !esp.isEnabled()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;

        Camera camera = ctx.camera();
        Vec3d camPos = camera.getPos();

        MatrixStack matrices = ctx.matrixStack();
        VertexConsumerProvider consumers = ctx.consumers();
        if (matrices == null || consumers == null) return;

        VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());

        boolean tracer = !esp.mode.is("Box");
        boolean box = !esp.mode.is("Tracer");

        double maxDist = esp.maxDistance.getValue();
        double maxDistSq = maxDist * maxDist;

        // Tick delta from the world render context — ensures bounding boxes
        // are drawn at the *interpolated* entity position so they don't appear
        // to teleport between server ticks.
        float tickDelta = ctx.tickCounter().getTickDelta(false);

        matrices.push();
        matrices.translate(-camPos.x, -camPos.y, -camPos.z);

        for (Entity e : mc.world.getEntities()) {
            if (e == mc.player) continue;
            if (!esp.accepts(e)) continue;
            if (e.squaredDistanceTo(camPos) > maxDistSq) continue;

            int color = esp.colorFor(e);
            float r = ((color >> 16) & 0xFF) / 255f;
            float g = ((color >>  8) & 0xFF) / 255f;
            float b = ( color        & 0xFF) / 255f;
            float a = ((color >> 24) & 0xFF) / 255f;

            // Interpolated entity position (smooth between prev tick and current)
            Vec3d lerped = e.getLerpedPos(tickDelta);
            double dx = lerped.x - e.getX();
            double dy = lerped.y - e.getY();
            double dz = lerped.z - e.getZ();
            Box bb = e.getBoundingBox().offset(dx, dy, dz);

            if (box) {
                drawBox(matrices, lines, bb, r, g, b, a);
            }
            if (tracer) {
                drawTracer(matrices, lines, camera, bb, r, g, b, a);
            }
            if (esp.nameTag.getValue()) {
                drawNameTag(matrices, consumers, camera, bb, e, color, esp.healthInName.getValue());
            }
        }

        matrices.pop();
    }

    private static void drawNameTag(MatrixStack matrices, VertexConsumerProvider consumers, Camera camera, Box bb, Entity e, int color, boolean withHealth) {
        String name = e.getDisplayName() == null
                ? e.getType().getName().getString()
                : e.getDisplayName().getString();
        if (withHealth && e instanceof LivingEntity le) {
            name += String.format(" \u2764 %.1f", le.getHealth());
        }

        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        double height = bb.maxY - bb.minY;
        double cx = (bb.minX + bb.maxX) / 2.0;
        double cz = (bb.minZ + bb.maxZ) / 2.0;
        double labelY = bb.minY + height + 0.5;

        matrices.push();
        matrices.translate(cx, labelY, cz);
        matrices.multiply(camera.getRotation());
        matrices.scale(-0.025f, -0.025f, 0.025f);
        Matrix4f mat = matrices.peek().getPositionMatrix();
        float xOff = -tr.getWidth(name) / 2f;
        tr.draw(name, xOff, 0, color, false, mat, consumers,
                TextRenderer.TextLayerType.SEE_THROUGH, 0x60000000, 0xF000F0);
        matrices.pop();
    }

    private static void drawBox(MatrixStack matrices, VertexConsumer vc, Box bb, float r, float g, float b, float a) {
        float x1 = (float) bb.minX, y1 = (float) bb.minY, z1 = (float) bb.minZ;
        float x2 = (float) bb.maxX, y2 = (float) bb.maxY, z2 = (float) bb.maxZ;

        // bottom rectangle
        line(matrices, vc, x1, y1, z1, x2, y1, z1, r, g, b, a);
        line(matrices, vc, x2, y1, z1, x2, y1, z2, r, g, b, a);
        line(matrices, vc, x2, y1, z2, x1, y1, z2, r, g, b, a);
        line(matrices, vc, x1, y1, z2, x1, y1, z1, r, g, b, a);
        // top rectangle
        line(matrices, vc, x1, y2, z1, x2, y2, z1, r, g, b, a);
        line(matrices, vc, x2, y2, z1, x2, y2, z2, r, g, b, a);
        line(matrices, vc, x2, y2, z2, x1, y2, z2, r, g, b, a);
        line(matrices, vc, x1, y2, z2, x1, y2, z1, r, g, b, a);
        // verticals
        line(matrices, vc, x1, y1, z1, x1, y2, z1, r, g, b, a);
        line(matrices, vc, x2, y1, z1, x2, y2, z1, r, g, b, a);
        line(matrices, vc, x2, y1, z2, x2, y2, z2, r, g, b, a);
        line(matrices, vc, x1, y1, z2, x1, y2, z2, r, g, b, a);
    }

    private static void drawTracer(MatrixStack matrices, VertexConsumer vc, Camera camera, Box bb, float r, float g, float b, float a) {
        Vec3d camPos = camera.getPos();
        // Tracer origin slightly below crosshair (in front of camera by ~0.5 along view dir)
        Vec3d viewDir = Vec3d.fromPolar(camera.getPitch(), camera.getYaw()).normalize();
        Vec3d origin = camPos.add(viewDir.multiply(0.4)).add(0, -0.1, 0);

        Vec3d targetCenter = new Vec3d((bb.minX + bb.maxX) / 2.0, (bb.minY + bb.maxY) / 2.0, (bb.minZ + bb.maxZ) / 2.0);

        line(matrices, vc,
                (float) origin.x, (float) origin.y, (float) origin.z,
                (float) targetCenter.x, (float) targetCenter.y, (float) targetCenter.z,
                r, g, b, a);
    }

    private static void line(MatrixStack matrices, VertexConsumer vc,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float r, float g, float b, float a) {
        MatrixStack.Entry entry = matrices.peek();
        float dx = x2 - x1, dy = y2 - y1, dz = z2 - z1;
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len > 0) { dx /= len; dy /= len; dz /= len; }
        vc.vertex(entry, x1, y1, z1).color(r, g, b, a).normal(entry, dx, dy, dz);
        vc.vertex(entry, x2, y2, z2).color(r, g, b, a).normal(entry, dx, dy, dz);
    }
}
