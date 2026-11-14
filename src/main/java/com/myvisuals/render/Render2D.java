package com.myvisuals.render;

import com.myvisuals.gui.FastShapes;
import com.myvisuals.gui.GlassRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.awt.Color;

/**
 * Универсальный высокопроизводительный движок 2D-рендеринга для Minecraft 1.21.11.
 * Предоставляет полный набор примитивов, сглаженных фигур (antialiasing),
 * градиентов, неоновых свечений, теней, обводки, арок и масок (scissoring)
 * для использования в любых GUI-меню, HUD-оверлеях, 2D ESP и виджетах.
 */
public class Render2D {

    // ==========================================
    // 🎨 ЦВЕТОВЫЕ УТИЛИТЫ И ГРАДИЕНТЫ
    // ==========================================

    public static int color(int r, int g, int b, int a) {
        return ((Math.clamp(a, 0, 255) & 0xFF) << 24) |
               ((Math.clamp(r, 0, 255) & 0xFF) << 16) |
               ((Math.clamp(g, 0, 255) & 0xFF) << 8)  |
               (Math.clamp(b, 0, 255) & 0xFF);
    }

    public static int color(int r, int g, int b) {
        return color(r, g, b, 255);
    }

    public static int modifyAlpha(int color, float alphaFactor) {
        return GlassRenderer.modifyAlpha(color, alphaFactor);
    }

    public static int setAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((Math.clamp(alpha, 0, 255) & 0xFF) << 24);
    }

    public static int lerpColor(int c1, int c2, float t) {
        return GlassRenderer.lerpColor(c1, c2, t);
    }

    public static int rainbow(long time, float offset, float speed) {
        float hue = ((time * speed * 0.001f) + offset) % 1.0f;
        if (hue < 0) hue += 1.0f;
        int rgb = Color.HSBtoRGB(hue, 0.85f, 1.0f);
        return 0xFF000000 | (rgb & 0x00FFFFFF);
    }

    public static int gradientWave(long time, float offset, int color1, int color2, float speed) {
        double sin = Math.sin((time * speed * 0.002) + offset);
        float t = (float) ((sin + 1.0) / 2.0);
        return lerpColor(color1, color2, t);
    }

    public static int hsvToRgb(float hue, float saturation, float value, float alpha) {
        int rgb = Color.HSBtoRGB(hue % 1.0f, Math.clamp(saturation, 0f, 1f), Math.clamp(value, 0f, 1f));
        int a = Math.clamp((int) (alpha * 255), 0, 255);
        return (a << 24) | (rgb & 0x00FFFFFF);
    }

    // ==========================================
    // 📐 БАЗОВЫЕ ПРИМИТИВЫ (ПРЯМОУГОЛЬНИКИ, ЛИНИИ)
    // ==========================================

    public static void drawRect(DrawContext context, float x, float y, float width, float height, int color) {
        if (width <= 0 || height <= 0) return;
        context.fill((int) Math.floor(x), (int) Math.floor(y), (int) Math.ceil(x + width), (int) Math.ceil(y + height), color);
    }

    public static void drawOutline(DrawContext context, float x, float y, float width, float height, float lineWidth, int color) {
        if (width <= 0 || height <= 0 || lineWidth <= 0) return;
        int lw = Math.max(1, Math.round(lineWidth));
        drawRect(context, x, y, width, lw, color); // Верх
        drawRect(context, x, y + height - lw, width, lw, color); // Низ
        drawRect(context, x, y + lw, lw, height - lw * 2, color); // Лево
        drawRect(context, x + width - lw, y + lw, lw, height - lw * 2, color); // Право
    }

    public static void drawLine(DrawContext context, float x1, float y1, float x2, float y2, float thickness, int color) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float dist = (float) Math.hypot(dx, dy);
        if (dist <= 0.001f) return;

        // Быстрый путь для горизонтальных и вертикальных линий (99% случаев)
        if (Math.abs(dy) < 0.001f) {
            float minX = Math.min(x1, x2);
            float maxX = Math.max(x1, x2);
            drawRect(context, minX, y1 - thickness / 2.0f, maxX - minX, thickness, color);
            return;
        }
        if (Math.abs(dx) < 0.001f) {
            float minY = Math.min(y1, y2);
            float maxY = Math.max(y1, y2);
            drawRect(context, x1 - thickness / 2.0f, minY, thickness, maxY - minY, color);
            return;
        }

        int steps = Math.min(128, (int) Math.ceil(dist));
        float stepX = dx / steps;
        float stepY = dy / steps;
        float halfThick = Math.max(0.5f, thickness / 2.0f);

        for (int i = 0; i <= steps; i++) {
            float cx = x1 + stepX * i;
            float cy = y1 + stepY * i;
            drawRect(context, cx - halfThick, cy - halfThick, halfThick * 2, halfThick * 2, color);
        }
    }

    public static void drawTriangle(DrawContext context, float x1, float y1, float x2, float y2, float x3, float y3, int color) {
        float minX = Math.min(x1, Math.min(x2, x3));
        float maxX = Math.max(x1, Math.max(x2, x3));
        float minY = Math.min(y1, Math.min(y2, y3));
        float maxY = Math.max(y1, Math.max(y2, y3));

        for (float py = minY; py <= maxY; py += 1.0f) {
            for (float px = minX; px <= maxX; px += 1.0f) {
                if (isPointInTriangle(px, py, x1, y1, x2, y2, x3, y3)) {
                    drawRect(context, px, py, 1, 1, color);
                }
            }
        }
    }

    private static boolean isPointInTriangle(float px, float py, float x1, float y1, float x2, float y2, float x3, float y3) {
        float d1 = (px - x2) * (y1 - y2) - (x1 - x2) * (py - y2);
        float d2 = (px - x3) * (y2 - y3) - (x2 - x3) * (py - y3);
        float d3 = (px - x1) * (y3 - y1) - (x3 - x1) * (py - y1);
        boolean hasNeg = (d1 < 0) || (d2 < 0) || (d3 < 0);
        boolean hasPos = (d1 > 0) || (d2 > 0) || (d3 > 0);
        return !(hasNeg && hasPos);
    }

    // ==========================================
    // 🔘 СКРУГЛЕННЫЕ ФИГУРЫ И КРУГИ (FASTSHAPES GPU)
    // ==========================================

    public static void drawRoundedRect(DrawContext context, float x, float y, float width, float height, float radius, int color) {
        FastShapes.drawRoundedRect(context, (int) Math.round(x), (int) Math.round(y), (int) Math.round(width), (int) Math.round(height), (int) Math.round(radius), color);
    }

    public static void drawRoundedOutline(DrawContext context, float x, float y, float width, float height, float radius, float lineWidth, int color) {
        FastShapes.drawRoundedOutline(context, (int) Math.round(x), (int) Math.round(y), (int) Math.round(width), (int) Math.round(height), (int) Math.round(radius), color, color);
    }

    public static void drawCircle(DrawContext context, float centerX, float centerY, float radius, int color) {
        FastShapes.drawCircle(context, centerX, centerY, radius, color);
    }

    public static void drawCircleOutline(DrawContext context, float centerX, float centerY, float radius, float lineWidth, int color) {
        FastShapes.drawCircleOutline(context, centerX, centerY, radius, color);
    }

    public static void drawArc(DrawContext context, float cx, float cy, float radius, float startAngle, float endAngle, float lineWidth, int color) {
        if (radius <= 0 || lineWidth <= 0) return;
        float halfW = lineWidth / 2.0f;
        float step = 1.0f / radius;

        for (float a = startAngle; a <= endAngle; a += Math.toDegrees(step)) {
            double rad = Math.toRadians(a);
            float px = (float) (cx + Math.cos(rad) * radius);
            float py = (float) (cy + Math.sin(rad) * radius);
            drawRect(context, px - halfW, py - halfW, lineWidth, lineWidth, color);
        }
    }

    public static void drawPie(DrawContext context, float cx, float cy, float radius, float startAngle, float endAngle, int color) {
        if (radius <= 0) return;
        float step = 1.0f / radius;

        for (float a = startAngle; a <= endAngle; a += Math.toDegrees(step)) {
            double rad = Math.toRadians(a);
            float px = (float) (cx + Math.cos(rad) * radius);
            float py = (float) (cy + Math.sin(rad) * radius);
            drawLine(context, cx, cy, px, py, 1.5f, color);
        }
    }

    // ==========================================
    // 🌈 ГРАДИЕНТЫ И ЭФФЕКТЫ СВЕЧЕНИЯ
    // ==========================================

    public static void drawGradientRect(DrawContext context, float x, float y, float width, float height, int startColor, int endColor, boolean vertical) {
        if (width <= 0 || height <= 0) return;
        if (vertical) {
            context.fillGradient((int) x, (int) y, (int) (x + width), (int) (y + height), startColor, endColor);
        } else {
            // Оптимизация: интерполяция полосами вместо 1-пиксельных вызовов
            int steps = Math.min(32, Math.max(1, (int) (width / 2)));
            float stepW = width / steps;
            for (int i = 0; i < steps; i++) {
                float t1 = (float) i / steps;
                float t2 = (float) (i + 1) / steps;
                int c1 = lerpColor(startColor, endColor, t1);
                int c2 = lerpColor(startColor, endColor, t2);
                int midColor = lerpColor(c1, c2, 0.5f);
                float rx = x + i * stepW;
                context.fill((int) rx, (int) y, (int) Math.ceil(rx + stepW), (int) (y + height), midColor);
            }
        }
    }

    public static void drawGradientRoundedRect(DrawContext context, float x, float y, float width, float height, float radius, int startColor, int endColor, boolean vertical) {
        if (vertical) {
            FastShapes.drawRoundedGradientRect(context, (int) Math.round(x), (int) Math.round(y), (int) Math.round(width), (int) Math.round(height), (int) Math.round(radius), startColor, endColor);
        } else {
            FastShapes.drawRoundedRect(context, (int) Math.round(x), (int) Math.round(y), (int) Math.round(width), (int) Math.round(height), (int) Math.round(radius), startColor);
        }
    }

    public static void drawDropShadow(DrawContext context, float x, float y, float width, float height, float radius, float blur, int shadowColor) {
        FastShapes.drawDropShadow(context, (int) Math.round(x), (int) Math.round(y), (int) Math.round(width), (int) Math.round(height), (int) Math.round(radius), blur, shadowColor);
    }

    public static void drawGlow(DrawContext context, float x, float y, float width, float height, float radius, int glowColor, float intensity) {
        FastShapes.drawGlow(context, (int) Math.round(x), (int) Math.round(y), (int) Math.round(width), (int) Math.round(height), (int) Math.round(radius), glowColor, intensity);
    }

    public static void drawGlassCard(DrawContext context, float x, float y, float width, float height, float radius, int fillColor, int borderColor) {
        drawRoundedRect(context, x, y, width, height, radius, fillColor);
        GlassRenderer.drawRoundedOutline(context, (int) x, (int) y, (int) width, (int) height, (int) radius, borderColor, modifyAlpha(borderColor, 0.4f));
    }

    // ==========================================
    // ✂ МАСКИРОВАНИЕ И ОБРЕЗКА (SCISSORING)
    // ==========================================

    public static void pushScissor(DrawContext context, int x, int y, int width, int height) {
        context.enableScissor(x, y, x + width, y + height);
    }

    public static void popScissor(DrawContext context) {
        context.disableScissor();
    }
}
