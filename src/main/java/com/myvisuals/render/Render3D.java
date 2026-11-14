package com.myvisuals.render;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Профессиональный движок 3D-рендеринга для Minecraft 1.21.11.
 * Поддерживает:
 * - Рендеринг в 3D мире (Bounding Box, BlockBox, EntityBox, Tracers, 3D Circles, Cylinders, Beacon Beams)
 * - 3D Billboard текст (парящие в мире плашки с именами и дистанцией)
 * - Проекцию 3D координат в 2D экранные координаты (World to Screen) с определением видимости и стрелками
 * - Модульную подписку на отрисовку через единый пайплайн WorldRenderEvents.AFTER_ENTITIES
 */
public class Render3D {

    private static boolean initialized = false;
    private static final List<Render3DCallback> CALLBACKS = new CopyOnWriteArrayList<>();

    @FunctionalInterface
    public interface Render3DCallback {
        void render(MatrixStack matrices, VertexConsumerProvider consumers, Camera camera, float tickDelta);
    }

    public static void init() {
        if (initialized) return;
        WorldRenderEvents.AFTER_ENTITIES.register(Render3D::onRenderWorld);
        initialized = true;
    }

    public static void register(Render3DCallback callback) {
        if (!CALLBACKS.contains(callback)) {
            CALLBACKS.add(callback);
        }
    }

    public static void unregister(Render3DCallback callback) {
        CALLBACKS.remove(callback);
    }

    private static void onRenderWorld(WorldRenderContext context) {
        if (CALLBACKS.isEmpty()) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;

        MatrixStack matrices = context.matrices();
        VertexConsumerProvider consumers = context.consumers();
        if (matrices == null || consumers == null) return;

        Camera camera = client.gameRenderer.getCamera();
        float tickDelta = client.getRenderTickCounter().getTickProgress(true);

        for (Render3DCallback callback : CALLBACKS) {
            matrices.push();
            try {
                callback.render(matrices, consumers, camera, tickDelta);
            } catch (Throwable t) {
                t.printStackTrace();
            } finally {
                matrices.pop();
            }
        }
    }

    // ==========================================
    // 📦 3D БОКСЫ И ХИТБОКСЫ (BOX & BLOCK ESP)
    // ==========================================

    public static void drawBox(MatrixStack matrices, VertexConsumerProvider consumers, Box box, int fillColor, int outlineColor, float lineWidth) {
        MinecraftClient client = MinecraftClient.getInstance();
        Camera camera = client.gameRenderer.getCamera();
        Vec3d camPos = camera.getCameraPos();

        float minX = (float) (box.minX - camPos.x);
        float minY = (float) (box.minY - camPos.y);
        float minZ = (float) (box.minZ - camPos.z);
        float maxX = (float) (box.maxX - camPos.x);
        float maxY = (float) (box.maxY - camPos.y);
        float maxZ = (float) (box.maxZ - camPos.z);

        MatrixStack.Entry entry = matrices.peek();

        // 1. Заливка (если задан цвет с альфой > 0)
        if ((fillColor & 0xFF000000) != 0) {
            VertexConsumer fillBuffer = consumers.getBuffer(RenderLayers.debugFilledBox());
            putBoxQuads(fillBuffer, entry, minX, minY, minZ, maxX, maxY, maxZ, fillColor);
        }

        // 2. Обводка граней (Wireframe)
        if ((outlineColor & 0xFF000000) != 0) {
            VertexConsumer lineBuffer = consumers.getBuffer(RenderLayers.lines());
            putBoxLines(lineBuffer, entry, minX, minY, minZ, maxX, maxY, maxZ, outlineColor, lineWidth);
        }
    }

    public static void drawBlockBox(MatrixStack matrices, VertexConsumerProvider consumers, BlockPos pos, int fillColor, int outlineColor, float lineWidth) {
        drawBox(matrices, consumers, new Box(pos), fillColor, outlineColor, lineWidth);
    }

    public static void drawEntityBox(MatrixStack matrices, VertexConsumerProvider consumers, Entity entity, float tickDelta, int fillColor, int outlineColor, float lineWidth) {
        Vec3d lerped = entity.getLerpedPos(tickDelta);
        Box box = entity.getBoundingBox().offset(lerped.subtract(entity.getEntityPos()));
        drawBox(matrices, consumers, box, fillColor, outlineColor, lineWidth);
    }

    private static void putBoxQuads(VertexConsumer buffer, MatrixStack.Entry entry, float minX, float minY, float minZ, float maxX, float maxY, float maxZ, int color) {
        // Bottom (-Y)
        putQuad(buffer, entry, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ, color);
        // Top (+Y)
        putQuad(buffer, entry, minX, maxY, minZ, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, color);
        // North (-Z)
        putQuad(buffer, entry, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ, maxX, minY, minZ, color);
        // South (+Z)
        putQuad(buffer, entry, minX, minY, maxZ, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ, color);
        // West (-X)
        putQuad(buffer, entry, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ, minX, minY, minZ, color);
        // East (+X)
        putQuad(buffer, entry, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, maxX, minY, maxZ, color);
    }

    private static void putQuad(VertexConsumer buffer, MatrixStack.Entry entry, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, int color) {
        buffer.vertex(entry, x1, y1, z1).color(color);
        buffer.vertex(entry, x2, y2, z2).color(color);
        buffer.vertex(entry, x3, y3, z3).color(color);
        buffer.vertex(entry, x4, y4, z4).color(color);
    }

    private static void putBoxLines(VertexConsumer buffer, MatrixStack.Entry entry, float minX, float minY, float minZ, float maxX, float maxY, float maxZ, int color, float lineWidth) {
        // 4 нижних ребра
        putLine(buffer, entry, minX, minY, minZ, maxX, minY, minZ, color, lineWidth);
        putLine(buffer, entry, maxX, minY, minZ, maxX, minY, maxZ, color, lineWidth);
        putLine(buffer, entry, maxX, minY, maxZ, minX, minY, maxZ, color, lineWidth);
        putLine(buffer, entry, minX, minY, maxZ, minX, minY, minZ, color, lineWidth);

        // 4 верхних ребра
        putLine(buffer, entry, minX, maxY, minZ, maxX, maxY, minZ, color, lineWidth);
        putLine(buffer, entry, maxX, maxY, minZ, maxX, maxY, maxZ, color, lineWidth);
        putLine(buffer, entry, maxX, maxY, maxZ, minX, maxY, maxZ, color, lineWidth);
        putLine(buffer, entry, minX, maxY, maxZ, minX, maxY, minZ, color, lineWidth);

        // 4 вертикальных ребра
        putLine(buffer, entry, minX, minY, minZ, minX, maxY, minZ, color, lineWidth);
        putLine(buffer, entry, maxX, minY, minZ, maxX, maxY, minZ, color, lineWidth);
        putLine(buffer, entry, maxX, minY, maxZ, maxX, maxY, maxZ, color, lineWidth);
        putLine(buffer, entry, minX, minY, maxZ, minX, maxY, maxZ, color, lineWidth);
    }

    public static void putLine(VertexConsumer buffer, MatrixStack.Entry entry, float x1, float y1, float z1, float x2, float y2, float z2, int color, float lineWidth) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float dz = z2 - z1;
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        float nx = len > 0.0001f ? dx / len : 0f;
        float ny = len > 0.0001f ? dy / len : 1f;
        float nz = len > 0.0001f ? dz / len : 0f;

        buffer.vertex(entry, x1, y1, z1).color(color).normal(entry, nx, ny, nz).lineWidth(lineWidth);
        buffer.vertex(entry, x2, y2, z2).color(color).normal(entry, nx, ny, nz).lineWidth(lineWidth);
    }

    // ==========================================
    // ⚡ ЛИНИИ И ТРЕЙСЕРЫ (TRACERS & LINES)
    // ==========================================

    public static void drawLine(MatrixStack matrices, VertexConsumerProvider consumers, Vec3d start, Vec3d end, int color, float lineWidth) {
        Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        Vec3d camPos = camera.getCameraPos();

        float x1 = (float) (start.x - camPos.x);
        float y1 = (float) (start.y - camPos.y);
        float z1 = (float) (start.z - camPos.z);
        float x2 = (float) (end.x - camPos.x);
        float y2 = (float) (end.y - camPos.y);
        float z2 = (float) (end.z - camPos.z);

        VertexConsumer buffer = consumers.getBuffer(RenderLayers.lines());
        putLine(buffer, matrices.peek(), x1, y1, z1, x2, y2, z2, color, lineWidth);
    }

    public static void drawTracer(MatrixStack matrices, VertexConsumerProvider consumers, Vec3d target, int color, float lineWidth) {
        Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        Vec3d camPos = camera.getCameraPos();

        // Смещение от глаз игрока вперед в сторону прицела
        Vec3d forward = Vec3d.fromPolar(camera.getPitch(), camera.getYaw()).multiply(0.25);
        float x1 = (float) forward.x;
        float y1 = (float) forward.y;
        float z1 = (float) forward.z;

        float x2 = (float) (target.x - camPos.x);
        float y2 = (float) (target.y - camPos.y);
        float z2 = (float) (target.z - camPos.z);

        VertexConsumer buffer = consumers.getBuffer(RenderLayers.lines());
        putLine(buffer, matrices.peek(), x1, y1, z1, x2, y2, z2, color, lineWidth);
    }

    // ==========================================
    // ⭕ 3D КРУГИ, ЦИЛИНДРЫ И МАЯКИ (AURA & BEAMS)
    // ==========================================

    public static void drawCircle3D(MatrixStack matrices, VertexConsumerProvider consumers, Vec3d center, double radius, int color, float lineWidth, int segments) {
        Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        Vec3d camPos = camera.getCameraPos();
        float relX = (float) (center.x - camPos.x);
        float relY = (float) (center.y - camPos.y);
        float relZ = (float) (center.z - camPos.z);

        VertexConsumer buffer = consumers.getBuffer(RenderLayers.lines());
        MatrixStack.Entry entry = matrices.peek();
        double step = (Math.PI * 2) / Math.max(8, segments);

        for (int i = 0; i < segments; i++) {
            double a1 = i * step;
            double a2 = (i + 1) * step;

            float x1 = relX + (float) (Math.cos(a1) * radius);
            float z1 = relZ + (float) (Math.sin(a1) * radius);
            float x2 = relX + (float) (Math.cos(a2) * radius);
            float z2 = relZ + (float) (Math.sin(a2) * radius);

            putLine(buffer, entry, x1, relY, z1, x2, relY, z2, color, lineWidth);
        }
    }

    public static void drawCylinder(MatrixStack matrices, VertexConsumerProvider consumers, Vec3d center, double radius, double height, int color, int segments) {
        Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        Vec3d camPos = camera.getCameraPos();
        float relX = (float) (center.x - camPos.x);
        float relY = (float) (center.y - camPos.y);
        float relZ = (float) (center.z - camPos.z);
        float h = (float) height;

        MatrixStack.Entry entry = matrices.peek();
        double step = (Math.PI * 2) / Math.max(8, segments);

        // Боковые полигоны
        if ((color & 0xFF000000) != 0) {
            VertexConsumer fillBuffer = consumers.getBuffer(RenderLayers.debugFilledBox());
            for (int i = 0; i < segments; i++) {
                double a1 = i * step;
                double a2 = (i + 1) * step;

                float x1 = relX + (float) (Math.cos(a1) * radius);
                float z1 = relZ + (float) (Math.sin(a1) * radius);
                float x2 = relX + (float) (Math.cos(a2) * radius);
                float z2 = relZ + (float) (Math.sin(a2) * radius);

                putQuad(fillBuffer, entry, x1, relY, z1, x2, relY, z2, x2, relY + h, z2, x1, relY + h, z1, color);
            }
        }

        // Обводка верхнего и нижнего кольца
        drawCircle3D(matrices, consumers, center, radius, color, 1.5f, segments);
        drawCircle3D(matrices, consumers, center.add(0, height, 0), radius, color, 1.5f, segments);
    }

    public static void drawBeaconBeam(MatrixStack matrices, VertexConsumerProvider consumers, Vec3d basePos, double height, double radius, int color) {
        // Полупрозрачный луч, поднимающийся в небо
        int outerColor = Render2D.modifyAlpha(color, 0.25f);
        int innerColor = Render2D.modifyAlpha(color, 0.65f);
        drawCylinder(matrices, consumers, basePos, radius, height, outerColor, 16);
        drawCylinder(matrices, consumers, basePos, radius * 0.45, height, innerColor, 12);
    }

    // ==========================================
    // 🏷 3D BILLBOARD ТЕКСТ (FLOATING NAMETAGS)
    // ==========================================

    public static void drawBillboardText(MatrixStack matrices, VertexConsumerProvider consumers, String text, Vec3d pos, float scale, int textColor, int bgColor, boolean seeThrough) {
        if (text == null || text.isEmpty()) return;
        MinecraftClient client = MinecraftClient.getInstance();
        Camera camera = client.gameRenderer.getCamera();
        Vec3d camPos = camera.getCameraPos();

        float relX = (float) (pos.x - camPos.x);
        float relY = (float) (pos.y - camPos.y);
        float relZ = (float) (pos.z - camPos.z);

        matrices.push();
        matrices.translate(relX, relY, relZ);
        matrices.multiply(camera.getRotation());
        matrices.scale(-scale, -scale, scale);

        int width = client.textRenderer.getWidth(text);
        client.textRenderer.draw(
                text,
                -width / 2.0f,
                0,
                textColor,
                false,
                matrices.peek().getPositionMatrix(),
                consumers,
                seeThrough ? TextRenderer.TextLayerType.SEE_THROUGH : TextRenderer.TextLayerType.NORMAL,
                bgColor,
                0xF000F0
        );

        matrices.pop();
    }

    // ==========================================
    // 🎯 3D -> 2D ПРОЕКЦИЯ (WORLD TO SCREEN)
    // ==========================================

    public record ProjectionResult(
            float screenX,
            float screenY,
            boolean onScreen,
            double distance,
            double diffYaw,
            double diffPitch,
            float arrowAngle
    ) {}

    public static ProjectionResult project(Vec3d worldPos) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) {
            return new ProjectionResult(0, 0, false, 0, 0, 0, 0);
        }

        Camera camera = client.gameRenderer.getCamera();
        Vec3d camPos = camera.getCameraPos();

        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        double dx = worldPos.x - camPos.x;
        double dy = worldPos.y - camPos.y;
        double dz = worldPos.z - camPos.z;
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);

        float playerYaw = camera.getYaw();
        float playerPitch = camera.getPitch();

        double horizDist = Math.sqrt(dx * dx + dz * dz);
        double targetYaw = Math.toDegrees(Math.atan2(dz, dx)) - 90.0;
        double targetPitch = -Math.toDegrees(Math.atan2(dy, horizDist));

        double diffYaw = MathHelper.wrapDegrees(targetYaw - playerYaw);
        double diffPitch = MathHelper.wrapDegrees(targetPitch - playerPitch);

        double fov = 70.0;
        double fovRad = Math.toRadians(fov);
        double hFovRad = 2.0 * Math.atan(Math.tan(fovRad / 2.0) * ((double) screenWidth / (double) screenHeight));

        boolean inFov = Math.abs(diffYaw) < Math.toDegrees(hFovRad / 1.5) && Math.abs(diffPitch) < fov;

        float screenX = (float) (screenWidth / 2.0 + (Math.tan(Math.toRadians(diffYaw)) / Math.tan(hFovRad / 2.0)) * (screenWidth / 2.0));
        float screenY = (float) (screenHeight / 2.0 - (Math.tan(Math.toRadians(diffPitch)) / Math.tan(fovRad / 2.0)) * (screenHeight / 2.0));

        boolean onScreen = inFov && screenX >= 10 && screenX <= screenWidth - 10 && screenY >= 10 && screenY <= screenHeight - 10;
        float arrowAngle = (float) Math.toDegrees(Math.atan2(diffPitch, diffYaw));

        return new ProjectionResult(screenX, screenY, onScreen, dist, diffYaw, diffPitch, arrowAngle);
    }
}
