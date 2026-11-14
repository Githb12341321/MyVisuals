package com.myvisuals.render;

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

        int steps = (int) Math.ceil(dist);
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
    // 🔘 СКРУГЛЕННЫЕ ФИГУРЫ И КРУГИ (ANTIALIASING)
    // ==========================================

    public static void drawRoundedRect(DrawContext context, float x, float y, float width, float height, float radius, int color) {
        GlassRenderer.drawRoundedRect(context, (int) Math.round(x), (int) Math.round(y), (int) Math.round(width), (int) Math.round(height), (int) Math.round(radius), color);
    }

    public static void drawRoundedOutline(DrawContext context, float x, float y, float width, float height, float radius, float lineWidth, int color) {
        if (width <= 0 || height <= 0) return;
        int r = (int) Math.round(radius);
        int lw = Math.max(1, (int) Math.round(lineWidth));

        // Внешнее скругление
        drawRoundedRect(context, x, y, width, height, r, color);
        // Внутренняя вырезка обратным цветом или наложением контуров
        if (width > lw * 2 && height > lw * 2) {
            int innerR = Math.max(0, r - lw);
            drawRoundedRect(context, x + lw, y + lw, width - lw * 2, height - lw * 2, innerR, 0x00000000);
        }
    }

    public static void drawCircle(DrawContext context, float centerX, float centerY, float radius, int color) {
        if (radius <= 0) return;
        int r = (int) Math.ceil(radius);
        int cx = (int) Math.round(centerX);
        int cy = (int) Math.round(centerY);

        for (int y = -r; y <= r; y++) {
            float distY = (float) Math.sqrt(Math.max(0, radius * radius - y * y));
            int dx = (int) Math.floor(distY);
            float frac = distY - dx;

            if (dx > 0) {
                context.fill(cx - dx, cy + y, cx + dx + 1, cy + y + 1, color);
            }
            int edgeColor = modifyAlpha(color, frac);
            context.fill(cx - dx - 1, cy + y, cx - dx, cy + y + 1, edgeColor);
            context.fill(cx + dx + 1, cy + y, cx + dx + 2, cy + y + 1, edgeColor);
        }
    }

    public static void drawCircleOutline(DrawContext context, float centerX, float centerY, float radius, float lineWidth, int color) {
        if (radius <= 0 || lineWidth <= 0) return;
        float rOut = radius + lineWidth / 2.0f;
        float rIn = Math.max(0, radius - lineWidth / 2.0f);
        int maxR = (int) Math.ceil(rOut);
        int cx = (int) Math.round(centerX);
        int cy = (int) Math.round(centerY);

        for (int y = -maxR; y <= maxR; y++) {
            for (int x = -maxR; x <= maxR; x++) {
                float distSq = x * x + y * y;
                if (distSq <= rOut * rOut && distSq >= rIn * rIn) {
                    float dist = (float) Math.sqrt(distSq);
                    float edgeOut = rOut - dist;
                    float edgeIn = dist - rIn;
                    float factor = Math.clamp(Math.min(edgeOut, edgeIn), 0.0f, 1.0f);
                    context.fill(cx + x, cy + y, cx + x + 1, cy + y + 1, modifyAlpha(color, factor));
                }
            }
        }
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
            int steps = Math.max(1, (int) width);
            for (int i = 0; i < steps; i++) {
                float t = (float) i / steps;
                int c = lerpColor(startColor, endColor, t);
                context.fill((int) (x + i), (int) y, (int) (x + i + 1), (int) (y + height), c);
            }
        }
    }

    public static void drawGradientRoundedRect(DrawContext context, float x, float y, float width, float height, float radius, int startColor, int endColor, boolean vertical) {
        if (width <= 0 || height <= 0) return;
        int r = (int) Math.round(radius);
        int h = (int) height;

        for (int i = 0; i < h; i++) {
            float t = (float) i / Math.max(1, h - 1);
            int rowColor = vertical ? lerpColor(startColor, endColor, t) : startColor;
            float rowCut = 0;

            if (i < r) {
                float dy = r - i;
                rowCut = r - (float) Math.sqrt(Math.max(0, r * r - dy * dy));
            } else if (i >= h - r) {
                float dy = (i - (h - r) + 1);
                rowCut = r - (float) Math.sqrt(Math.max(0, r * r - dy * dy));
            }

            int rowX = (int) (x + rowCut);
            int rowW = (int) (width - rowCut * 2);
            if (rowW > 0) {
                if (!vertical) {
                    drawGradientRect(context, rowX, y + i, rowW, 1, startColor, endColor, false);
                } else {
                    context.fill(rowX, (int) (y + i), rowX + rowW, (int) (y + i + 1), rowColor);
                }
            }
        }
    }

    public static void drawDropShadow(DrawContext context, float x, float y, float width, float height, float radius, float blur, int shadowColor) {
        int layers = Math.max(1, (int) blur);
        for (int i = layers; i >= 1; i--) {
            float spread = i * 1.5f;
            float alphaFactor = (1.0f - (float) i / (layers + 1)) * 0.35f;
            int c = modifyAlpha(shadowColor, alphaFactor);
            drawRoundedRect(context, x - spread, y - spread * 0.7f, width + spread * 2, height + spread * 1.7f, radius + spread * 0.6f, c);
        }
    }

    public static void drawGlow(DrawContext context, float x, float y, float width, float height, float radius, int glowColor, float intensity) {
        int steps = 5;
        for (int i = steps; i >= 1; i--) {
            float spread = i * 2.0f;
            float factor = (1.0f - (float) i / (steps + 1)) * Math.clamp(intensity, 0.05f, 1.0f) * 0.28f;
            drawRoundedRect(context, x - spread, y - spread, width + spread * 2, height + spread * 2, radius + spread * 0.5f, modifyAlpha(glowColor, factor));
        }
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
