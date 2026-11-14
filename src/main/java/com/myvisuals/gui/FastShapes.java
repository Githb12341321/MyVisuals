package com.myvisuals.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.lang.reflect.Field;

/**
 * Высокопроизводительный движок рендеринга гладких фигур (Hardware-Filtered Shapes).
 * Решает проблему падения FPS и устраняет пиксели/лесенки на скруглениях и овалах (pills/badges).
 * Использует GPU-билинейную фильтрацию (FilterMode.LINEAR) и 64x64 субпиксельные атласы скруглений.
 */
public class FastShapes {

    public static final int TEX_SIZE = 64;

    // Идентификаторы текстур скруглений (Fill)
    public static final Identifier CORNER_TL_FILL = Identifier.of("myvisuals", "textures/gui/corner_tl_fill.png");
    public static final Identifier CORNER_TR_FILL = Identifier.of("myvisuals", "textures/gui/corner_tr_fill.png");
    public static final Identifier CORNER_BL_FILL = Identifier.of("myvisuals", "textures/gui/corner_bl_fill.png");
    public static final Identifier CORNER_BR_FILL = Identifier.of("myvisuals", "textures/gui/corner_br_fill.png");

    // Идентификаторы текстур контуров (Outline)
    public static final Identifier CORNER_TL_OUTLINE = Identifier.of("myvisuals", "textures/gui/corner_tl_outline.png");
    public static final Identifier CORNER_TR_OUTLINE = Identifier.of("myvisuals", "textures/gui/corner_tr_outline.png");
    public static final Identifier CORNER_BL_OUTLINE = Identifier.of("myvisuals", "textures/gui/corner_bl_outline.png");
    public static final Identifier CORNER_BR_OUTLINE = Identifier.of("myvisuals", "textures/gui/corner_br_outline.png");

    // Полные круги
    public static final Identifier CIRCLE_FILL = Identifier.of("myvisuals", "textures/gui/circle_fill.png");
    public static final Identifier CIRCLE_OUTLINE = Identifier.of("myvisuals", "textures/gui/circle_outline.png");

    // Мягкое свечение (Glow / Shadow)
    public static final Identifier GLOW_TL = Identifier.of("myvisuals", "textures/gui/glow_tl.png");
    public static final Identifier GLOW_TR = Identifier.of("myvisuals", "textures/gui/glow_tr.png");
    public static final Identifier GLOW_BL = Identifier.of("myvisuals", "textures/gui/glow_bl.png");
    public static final Identifier GLOW_BR = Identifier.of("myvisuals", "textures/gui/glow_br.png");

    private static boolean initialized = false;

    public static void ensureInitialized() {
        if (initialized) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.getTextureManager() == null) {
            return;
        }

        try {
            initTextures();
            initialized = true;
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    private static void initTextures() {
        // Заливки углов (Fill)
        registerTexture(CORNER_TL_FILL, generateCorner(false, false, false));
        registerTexture(CORNER_TR_FILL, generateCorner(true, false, false));
        registerTexture(CORNER_BL_FILL, generateCorner(false, true, false));
        registerTexture(CORNER_BR_FILL, generateCorner(true, true, false));

        // Контуры углов (Outline)
        registerTexture(CORNER_TL_OUTLINE, generateCorner(false, false, true));
        registerTexture(CORNER_TR_OUTLINE, generateCorner(true, false, true));
        registerTexture(CORNER_BL_OUTLINE, generateCorner(false, true, true));
        registerTexture(CORNER_BR_OUTLINE, generateCorner(true, true, true));

        // Полные окружности
        registerTexture(CIRCLE_FILL, generateCircle(false));
        registerTexture(CIRCLE_OUTLINE, generateCircle(true));

        // Свечение и тени
        registerTexture(GLOW_TL, generateGlow(false, false));
        registerTexture(GLOW_TR, generateGlow(true, false));
        registerTexture(GLOW_BL, generateGlow(false, true));
        registerTexture(GLOW_BR, generateGlow(true, true));
    }

    private static NativeImage generateCorner(boolean flipX, boolean flipY, boolean outline) {
        NativeImage img = new NativeImage(TEX_SIZE, TEX_SIZE, false);
        float cx = flipX ? 0.5f : (TEX_SIZE - 0.5f);
        float cy = flipY ? 0.5f : (TEX_SIZE - 0.5f);
        float rOut = TEX_SIZE - 1.0f; // 63.0f
        float rIn = rOut - 6.5f;       // 56.5f

        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                float dx = Math.abs(x + 0.5f - cx);
                float dy = Math.abs(y + 0.5f - cy);
                float dist = (float) Math.sqrt(dx * dx + dy * dy);

                float alpha;
                if (!outline) {
                    alpha = Math.clamp(rOut + 0.5f - dist, 0.0f, 1.0f);
                } else {
                    float dOut = rOut + 0.5f - dist;
                    float dIn = dist - (rIn - 0.5f);
                    alpha = Math.clamp(Math.min(dOut, dIn), 0.0f, 1.0f);
                }

                int a = Math.round(alpha * 255.0f);
                int argb = (a << 24) | 0x00FFFFFF;
                img.setColorArgb(x, y, argb);
            }
        }
        return img;
    }

    private static NativeImage generateCircle(boolean outline) {
        NativeImage img = new NativeImage(TEX_SIZE, TEX_SIZE, false);
        float cx = TEX_SIZE / 2.0f;
        float cy = TEX_SIZE / 2.0f;
        float rOut = (TEX_SIZE / 2.0f) - 1.0f; // 31.0f
        float rIn = rOut - 4.5f;

        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                float dx = x + 0.5f - cx;
                float dy = y + 0.5f - cy;
                float dist = (float) Math.sqrt(dx * dx + dy * dy);

                float alpha;
                if (!outline) {
                    alpha = Math.clamp(rOut + 0.5f - dist, 0.0f, 1.0f);
                } else {
                    float dOut = rOut + 0.5f - dist;
                    float dIn = dist - (rIn - 0.5f);
                    alpha = Math.clamp(Math.min(dOut, dIn), 0.0f, 1.0f);
                }

                int a = Math.round(alpha * 255.0f);
                int argb = (a << 24) | 0x00FFFFFF;
                img.setColorArgb(x, y, argb);
            }
        }
        return img;
    }

    private static NativeImage generateGlow(boolean flipX, boolean flipY) {
        NativeImage img = new NativeImage(TEX_SIZE, TEX_SIZE, false);
        float cx = flipX ? 0.5f : (TEX_SIZE - 0.5f);
        float cy = flipY ? 0.5f : (TEX_SIZE - 0.5f);
        float r = TEX_SIZE - 1.0f;

        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                float dx = Math.abs(x + 0.5f - cx);
                float dy = Math.abs(y + 0.5f - cy);
                float dist = (float) Math.sqrt(dx * dx + dy * dy);
                float factor = Math.clamp(1.0f - dist / r, 0.0f, 1.0f);
                float alpha = factor * factor; // Квадратичное мягкое затухание

                int a = Math.round(alpha * 255.0f);
                int argb = (a << 24) | 0x00FFFFFF;
                img.setColorArgb(x, y, argb);
            }
        }
        return img;
    }

    private static void registerTexture(Identifier id, NativeImage image) {
        try {
            NativeImageBackedTexture tex = new NativeImageBackedTexture(() -> id.toString(), image);
            tex.upload();

            // Активация билинейной аппаратной фильтрации (LINEAR) для идеальной гладкости без пикселей
            try {
                Field samplerField = AbstractTexture.class.getDeclaredField("sampler");
                samplerField.setAccessible(true);
                samplerField.set(tex, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
            } catch (Throwable ignored) {
            }

            MinecraftClient.getInstance().getTextureManager().registerTexture(id, tex);
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    // =========================================================================
    // 🎨 РЕНДЕРИНГ СКРУГЛЕННЫХ ФИГУР, ОВАЛОВ (PILLS) И КОНТУРОВ
    // =========================================================================

    /**
     * Скругленный прямоугольник / овал со 100% субпиксельным сглаживанием без ступеней и пикселей.
     */
    public static void drawRoundedRect(DrawContext context, int x, int y, int width, int height, int radius, int color) {
        if (width <= 0 || height <= 0 || (color & 0xFF000000) == 0) return;
        radius = Math.min(radius, Math.min(width / 2, height / 2));
        if (radius <= 0) {
            context.fill(x, y, x + width, y + height, color);
            return;
        }

        ensureInitialized();
        if (!initialized) {
            fallbackFill(context, x, y, width, height, radius, color);
            return;
        }

        int r = radius;

        // 4 скругленных угла с аппаратным сглаживанием
        context.drawTexture(RenderPipelines.GUI_TEXTURED, CORNER_TL_FILL, x, y, 0.0f, 0.0f, r, r, TEX_SIZE, TEX_SIZE, color);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, CORNER_TR_FILL, x + width - r, y, 0.0f, 0.0f, r, r, TEX_SIZE, TEX_SIZE, color);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, CORNER_BL_FILL, x, y + height - r, 0.0f, 0.0f, r, r, TEX_SIZE, TEX_SIZE, color);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, CORNER_BR_FILL, x + width - r, y + height - r, 0.0f, 0.0f, r, r, TEX_SIZE, TEX_SIZE, color);

        // Центральная сплошная часть во всю высоту
        if (width > r * 2) {
            context.fill(x + r, y, x + width - r, y + height, color);
        }

        // Боковые полосы между углами (если высота больше диаметра скругления, т.е. не идеальный овал)
        if (height > r * 2) {
            context.fill(x, y + r, x + r, y + height - r, color);
            context.fill(x + width - r, y + r, x + width, y + height - r, color);
        }
    }

    /**
     * Скругленный прямоугольник с вертикальным градиентом без единого микролага.
     */
    public static void drawRoundedGradientRect(DrawContext context, int x, int y, int width, int height, int radius, int colorTop, int colorBottom) {
        if (width <= 0 || height <= 0) return;
        radius = Math.min(radius, Math.min(width / 2, height / 2));
        if (radius <= 0) {
            context.fillGradient(x, y, x + width, y + height, colorTop, colorBottom);
            return;
        }

        ensureInitialized();
        if (!initialized) {
            context.fillGradient(x, y, x + width, y + height, colorTop, colorBottom);
            return;
        }

        int r = radius;

        // Верхние и нижние углы с тонированием по градиенту
        context.drawTexture(RenderPipelines.GUI_TEXTURED, CORNER_TL_FILL, x, y, 0.0f, 0.0f, r, r, TEX_SIZE, TEX_SIZE, colorTop);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, CORNER_TR_FILL, x + width - r, y, 0.0f, 0.0f, r, r, TEX_SIZE, TEX_SIZE, colorTop);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, CORNER_BL_FILL, x, y + height - r, 0.0f, 0.0f, r, r, TEX_SIZE, TEX_SIZE, colorBottom);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, CORNER_BR_FILL, x + width - r, y + height - r, 0.0f, 0.0f, r, r, TEX_SIZE, TEX_SIZE, colorBottom);

        // Центральная вертикальная часть с градиентом
        if (width > r * 2) {
            context.fillGradient(x + r, y, x + width - r, y + height, colorTop, colorBottom);
        }

        // Боковые части с плавной интерполяцией
        if (height > r * 2) {
            float tTop = (float) r / height;
            float tBottom = (float) (height - r) / height;
            int midTop = lerpColor(colorTop, colorBottom, tTop);
            int midBottom = lerpColor(colorTop, colorBottom, tBottom);
            context.fillGradient(x, y + r, x + r, y + height - r, midTop, midBottom);
            context.fillGradient(x + width - r, y + r, x + width, y + height - r, midTop, midBottom);
        }
    }

    /**
     * Скругленный непрерывный контур (окантовка) со 100% плавными переходами без пиксельных ступеней и дыр.
     */
    public static void drawRoundedOutline(DrawContext context, int x, int y, int width, int height, int radius, int colorTop, int colorBottom) {
        if (width <= 0 || height <= 0) return;
        radius = Math.min(radius, Math.min(width / 2, height / 2));
        if (radius <= 0) {
            context.fill(x, y, x + width, y + 1, colorTop);
            context.fill(x, y + height - 1, x + width, y + height, colorBottom);
            context.fillGradient(x, y + 1, x + 1, y + height - 1, colorTop, colorBottom);
            context.fillGradient(x + width - 1, y + 1, x + width, y + height - 1, colorTop, colorBottom);
            return;
        }

        ensureInitialized();
        if (!initialized) {
            context.fill(x + radius, y, x + width - radius, y + 1, colorTop);
            context.fill(x + radius, y + height - 1, x + width - radius, y + height, colorBottom);
            return;
        }

        int r = radius;

        // 4 скругленных контура углов
        context.drawTexture(RenderPipelines.GUI_TEXTURED, CORNER_TL_OUTLINE, x, y, 0.0f, 0.0f, r, r, TEX_SIZE, TEX_SIZE, colorTop);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, CORNER_TR_OUTLINE, x + width - r, y, 0.0f, 0.0f, r, r, TEX_SIZE, TEX_SIZE, colorTop);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, CORNER_BL_OUTLINE, x, y + height - r, 0.0f, 0.0f, r, r, TEX_SIZE, TEX_SIZE, colorBottom);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, CORNER_BR_OUTLINE, x + width - r, y + height - r, 0.0f, 0.0f, r, r, TEX_SIZE, TEX_SIZE, colorBottom);

        int strokeW = (r >= 16) ? 2 : 1;

        // Верхний и нижний прямолинейные края, точно стыкующиеся с дугами
        if (width > r * 2) {
            context.fill(x + r, y, x + width - r, y + strokeW, colorTop);
            context.fill(x + r, y + height - strokeW, x + width - r, y + height, colorBottom);
        }

        // Боковые прямолинейные края (только если высота больше диаметра)
        if (height > r * 2) {
            float tTop = (float) r / height;
            float tBottom = (float) (height - r) / height;
            int midTop = lerpColor(colorTop, colorBottom, tTop);
            int midBottom = lerpColor(colorTop, colorBottom, tBottom);
            context.fillGradient(x, y + r, x + strokeW, y + height - r, midTop, midBottom);
            context.fillGradient(x + width - strokeW, y + r, x + width, y + height - r, midTop, midBottom);
        }
    }

    /**
     * Идеальный гладкий круг за 1 GPU draw call
     */
    public static void drawCircle(DrawContext context, float centerX, float centerY, float radius, int color) {
        if (radius <= 0) return;
        ensureInitialized();
        int r = (int) Math.round(radius);
        int d = r * 2;
        int x = (int) Math.round(centerX - r);
        int y = (int) Math.round(centerY - r);

        if (!initialized) {
            context.fill(x, y, x + d, y + d, color);
            return;
        }

        context.drawTexture(RenderPipelines.GUI_TEXTURED, CIRCLE_FILL, x, y, 0.0f, 0.0f, d, d, TEX_SIZE, TEX_SIZE, color);
    }

    /**
     * Идеальный гладкий контур круга за 1 GPU draw call
     */
    public static void drawCircleOutline(DrawContext context, float centerX, float centerY, float radius, int color) {
        if (radius <= 0) return;
        ensureInitialized();
        int r = (int) Math.round(radius);
        int d = r * 2;
        int x = (int) Math.round(centerX - r);
        int y = (int) Math.round(centerY - r);

        if (!initialized) {
            context.fill(x, y, x + d, y + 1, color);
            context.fill(x, y + d - 1, x + d, y + d, color);
            return;
        }

        context.drawTexture(RenderPipelines.GUI_TEXTURED, CIRCLE_OUTLINE, x, y, 0.0f, 0.0f, d, d, TEX_SIZE, TEX_SIZE, color);
    }

    /**
     * Высокопроизводительное неоновое свечение (Glow) за один проход вместо вложенных циклов.
     */
    public static void drawGlow(DrawContext context, int x, int y, int width, int height, int radius, int glowColor, float intensity) {
        if (width <= 0 || height <= 0 || intensity <= 0.01f) return;
        ensureInitialized();
        if (!initialized) return;

        int spread = Math.max(3, (int) (radius * 0.75f));
        int alpha = (int) (Math.clamp(intensity, 0.05f, 1.0f) * 80);
        int c = (glowColor & 0x00FFFFFF) | (alpha << 24);

        int gx = x - spread;
        int gy = y - spread;
        int gw = width + spread * 2;
        int gh = height + spread * 2;
        int gr = radius + spread;

        context.drawTexture(RenderPipelines.GUI_TEXTURED, GLOW_TL, gx, gy, 0.0f, 0.0f, gr, gr, TEX_SIZE, TEX_SIZE, c);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, GLOW_TR, gx + gw - gr, gy, 0.0f, 0.0f, gr, gr, TEX_SIZE, TEX_SIZE, c);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, GLOW_BL, gx, gy + gh - gr, 0.0f, 0.0f, gr, gr, TEX_SIZE, TEX_SIZE, c);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, GLOW_BR, gx + gw - gr, gy + gh - gr, 0.0f, 0.0f, gr, gr, TEX_SIZE, TEX_SIZE, c);

        // Граничные градиенты
        if (gw > gr * 2) {
            context.fillGradient(gx + gr, gy, gx + gw - gr, gy + gr, 0x00000000, c);
            context.fillGradient(gx + gr, gy + gh - gr, gx + gw - gr, gy + gh, c, 0x00000000);
        }
        if (gh > gr * 2) {
            context.fill(gx, gy + gr, gx + gr, gy + gh - gr, c);
            context.fill(gx + gw - gr, gy + gr, gx + gw, gy + gh - gr, c);
        }
    }

    /**
     * Мягкая тень (Drop Shadow) за один проход.
     */
    public static void drawDropShadow(DrawContext context, int x, int y, int width, int height, int radius, float blur, int shadowColor) {
        drawGlow(context, x, (int) (y + blur * 0.4f), width, height, (int) (radius + blur * 0.35f), shadowColor, 0.65f);
    }

    private static void fallbackFill(DrawContext context, int x, int y, int width, int height, int radius, int color) {
        context.fill(x + radius, y, x + width - radius, y + height, color);
        if (height > radius * 2) {
            context.fill(x, y + radius, x + radius, y + height - radius, color);
            context.fill(x + width - radius, y + radius, x + width, y + height - radius, color);
        }
    }

    public static int modifyAlpha(int color, float alphaFactor) {
        int a = (color >> 24) & 0xFF;
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        int newAlpha = Math.clamp((int) (a * alphaFactor), 0, 255);
        return (newAlpha << 24) | (r << 16) | (g << 8) | b;
    }

    public static int lerpColor(int c1, int c2, float t) {
        t = Math.clamp(t, 0.0f, 1.0f);
        int a1 = (c1 >> 24) & 0xFF, r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >> 24) & 0xFF, r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
        int a = (int) (a1 + (a2 - a1) * t);
        int r = (int) (r1 + (r2 - r1) * t);
        int g = (int) (g1 + (g2 - g1) * t);
        int b = (int) (b1 + (b2 - b1) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
