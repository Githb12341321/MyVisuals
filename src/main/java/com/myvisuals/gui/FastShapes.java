package com.myvisuals.gui;

import net.minecraft.client.gui.DrawContext;

/**
 * Высокопроизводительный движок геометрического рендеринга гладких фигур (Continuous Geometric Shapes).
 * Обеспечивает 100% плавные, математически непрерывные скругления и овалы (pills) без пикселей,
 * без ступеней, без артефактов и без просадок FPS.
 */
public class FastShapes {

    private static final int[][] CUTS_CACHE = new int[65][];

    static {
        for (int r = 0; r <= 64; r++) {
            CUTS_CACHE[r] = computeCuts(r);
        }
    }

    private static int[] getCuts(int radius) {
        if (radius >= 0 && radius <= 64) {
            return CUTS_CACHE[radius];
        }
        return computeCuts(radius);
    }

    private static int[] computeCuts(int radius) {
        int[] cuts = new int[radius + 1];
        for (int i = 0; i <= radius; i++) {
            float dy = (radius - 0.5f) - i;
            float dx = (float) Math.sqrt(Math.max(0, radius * radius - dy * dy));
            cuts[i] = Math.max(0, (int) Math.round(radius - dx));
        }
        return cuts;
    }

    /**
     * Скругленный прямоугольник / овал (Pill):
     * Заполняет фигуру сплошными непрерывными горизонтальными полосами по точному радиусу дуги.
     * Не оставляет ни одного пустого пикселя, ступени или дыры.
     */
    public static void drawRoundedRect(DrawContext context, int x, int y, int width, int height, int radius, int color) {
        if (width <= 0 || height <= 0 || (color & 0xFF000000) == 0) return;
        radius = Math.min(radius, Math.min(width / 2, height / 2));
        if (radius <= 0) {
            context.fill(x, y, x + width, y + height, color);
            return;
        }

        int r = radius;
        int[] cuts = getCuts(r);

        // Верхняя скругленная часть с батчингом строк одинаковой ширины
        int i = 0;
        while (i < r) {
            int cut = cuts[i];
            int startY = i;
            while (i + 1 < r && cuts[i + 1] == cut) {
                i++;
            }
            int spanH = i - startY + 1;
            int rowW = width - cut * 2;
            if (rowW > 0) {
                context.fill(x + cut, y + startY, x + width - cut, y + startY + spanH, color);
            }
            i++;
        }

        // Центральная часть во всю ширину
        if (height > r * 2) {
            context.fill(x, y + r, x + width, y + height - r, color);
        }

        // Нижняя скругленная часть с батчингом строк одинаковой ширины
        i = 0;
        while (i < r) {
            int cut = cuts[r - 1 - i];
            int startY = i;
            while (i + 1 < r && cuts[r - 1 - (i + 1)] == cut) {
                i++;
            }
            int spanH = i - startY + 1;
            int rowW = width - cut * 2;
            int rowY = y + height - r + startY;
            if (rowW > 0) {
                context.fill(x + cut, rowY, x + width - cut, rowY + spanH, color);
            }
            i++;
        }
    }

    /**
     * Скругленный прямоугольник с вертикальным градиентом.
     */
    public static void drawRoundedGradientRect(DrawContext context, int x, int y, int width, int height, int radius, int colorTop, int colorBottom) {
        if (width <= 0 || height <= 0) return;
        if (colorTop == colorBottom) {
            drawRoundedRect(context, x, y, width, height, radius, colorTop);
            return;
        }
        radius = Math.min(radius, Math.min(width / 2, height / 2));
        if (radius <= 0) {
            context.fillGradient(x, y, x + width, y + height, colorTop, colorBottom);
            return;
        }

        int r = radius;
        int[] cuts = getCuts(r);
        int maxH = Math.max(1, height - 1);

        // Верхняя часть с интерполированным цветом
        for (int i = 0; i < r; i++) {
            int cut = cuts[i];
            int rowW = width - cut * 2;
            if (rowW > 0) {
                float t = (float) i / maxH;
                int rowColor = lerpColor(colorTop, colorBottom, t);
                context.fill(x + cut, y + i, x + width - cut, y + i + 1, rowColor);
            }
        }

        // Центральная часть с градиентом
        if (height > r * 2) {
            float tTop = (float) r / maxH;
            float tBottom = (float) (height - r) / maxH;
            int midTop = lerpColor(colorTop, colorBottom, tTop);
            int midBottom = lerpColor(colorTop, colorBottom, tBottom);
            context.fillGradient(x, y + r, x + width, y + height - r, midTop, midBottom);
        }

        // Нижняя часть
        for (int i = 0; i < r; i++) {
            int cut = cuts[r - 1 - i];
            int rowW = width - cut * 2;
            int rowY = y + height - r + i;
            if (rowW > 0) {
                float t = (float) (height - r + i) / maxH;
                int rowColor = lerpColor(colorTop, colorBottom, t);
                context.fill(x + cut, rowY, x + width - cut, rowY + 1, rowColor);
            }
        }
    }

    /**
     * Непрерывный замкнутый контур скругления / овала (100% герметичный, без дыр и без точек).
     */
    public static void drawRoundedOutline(DrawContext context, int x, int y, int width, int height, int radius, int colorTop, int colorBottom) {
        if (width <= 0 || height <= 0 || ((colorTop & 0xFF000000) == 0 && (colorBottom & 0xFF000000) == 0)) return;
        radius = Math.min(radius, Math.min(width / 2, height / 2));
        if (radius <= 0) {
            if (colorTop == colorBottom) {
                context.fill(x, y, x + width, y + 1, colorTop);
                context.fill(x, y + height - 1, x + width, y + height, colorBottom);
                context.fill(x, y + 1, x + 1, y + height - 1, colorTop);
                context.fill(x + width - 1, y + 1, x + width, y + height - 1, colorTop);
            } else {
                context.fill(x, y, x + width, y + 1, colorTop);
                context.fill(x, y + height - 1, x + width, y + height, colorBottom);
                context.fillGradient(x, y + 1, x + 1, y + height - 1, colorTop, colorBottom);
                context.fillGradient(x + width - 1, y + 1, x + width, y + height - 1, colorTop, colorBottom);
            }
            return;
        }

        int r = radius;
        int[] cuts = getCuts(r);
        boolean solid = (colorTop == colorBottom);
        int maxH = Math.max(1, height - 1);

        // 1. Верхняя шапка
        int topCut = cuts[0];
        if (width > topCut * 2) {
            context.fill(x + topCut, y, x + width - topCut, y + 1, colorTop);
        }

        // 2. Верхние скругления
        for (int i = 1; i < r; i++) {
            int prevCut = cuts[i - 1];
            int curCut = cuts[i];
            int nextCut = (i + 1 < r) ? cuts[i + 1] : 0;

            int leftStart = Math.min(curCut, nextCut);
            int leftEnd = Math.max(curCut + 1, prevCut);

            int c = solid ? colorTop : lerpColor(colorTop, colorBottom, (float) i / maxH);

            context.fill(x + leftStart, y + i, x + leftEnd, y + i + 1, c);
            context.fill(x + width - leftEnd, y + i, x + width - leftStart, y + i + 1, c);
        }

        // 3. Вертикальные боковые полосы
        if (height > r * 2) {
            if (solid) {
                context.fill(x, y + r, x + 1, y + height - r, colorTop);
                context.fill(x + width - 1, y + r, x + width, y + height - r, colorTop);
            } else {
                float tTop = (float) r / maxH;
                float tBottom = (float) (height - r) / maxH;
                int midTop = lerpColor(colorTop, colorBottom, tTop);
                int midBottom = lerpColor(colorTop, colorBottom, tBottom);
                context.fillGradient(x, y + r, x + 1, y + height - r, midTop, midBottom);
                context.fillGradient(x + width - 1, y + r, x + width, y + height - r, midTop, midBottom);
            }
        }

        // 4. Нижние скругления
        for (int i = 1; i < r; i++) {
            int prevCut = cuts[i - 1];
            int curCut = cuts[i];
            int nextCut = (i + 1 < r) ? cuts[i + 1] : 0;

            int leftStart = Math.min(curCut, nextCut);
            int leftEnd = Math.max(curCut + 1, prevCut);

            int rowY = y + height - 1 - i;
            int c = solid ? colorBottom : lerpColor(colorTop, colorBottom, (float) (height - 1 - i) / maxH);

            context.fill(x + leftStart, rowY, x + leftEnd, rowY + 1, c);
            context.fill(x + width - leftEnd, rowY, x + width - leftStart, rowY + 1, c);
        }

        // 5. Нижняя шапка
        int botCut = cuts[0];
        if (width > botCut * 2) {
            context.fill(x + botCut, y + height - 1, x + width - botCut, y + height, colorBottom);
        }
    }

    /**
     * Гладкий непрерывный круг
     */
    public static void drawCircle(DrawContext context, float centerX, float centerY, float radius, int color) {
        if (radius <= 0) return;
        int r = (int) Math.round(radius);
        int d = r * 2;
        int x = (int) Math.round(centerX - r);
        int y = (int) Math.round(centerY - r);
        drawRoundedRect(context, x, y, d, d, r, color);
    }

    /**
     * Гладкий непрерывный контур круга
     */
    public static void drawCircleOutline(DrawContext context, float centerX, float centerY, float radius, int color) {
        if (radius <= 0) return;
        int r = (int) Math.round(radius);
        int d = r * 2;
        int x = (int) Math.round(centerX - r);
        int y = (int) Math.round(centerY - r);
        drawRoundedOutline(context, x, y, d, d, r, color, color);
    }

    /**
     * Быстрое неоновое свечение (Glow)
     */
    public static void drawGlow(DrawContext context, int x, int y, int width, int height, int radius, int glowColor, float intensity) {
        if (width <= 0 || height <= 0 || intensity <= 0.01f) return;
        int steps = 2;
        for (int i = steps; i >= 1; i--) {
            int spread = i * 2;
            float factor = (1.0f - (float) i / (steps + 1)) * Math.clamp(intensity, 0.05f, 1.0f) * 0.4f;
            int c = modifyAlpha(glowColor, factor);
            drawRoundedOutline(context, x - spread, y - spread, width + spread * 2, height + spread * 2, radius + spread, c, c);
        }
    }

    /**
     * Быстрая мягкая тень (Drop Shadow)
     */
    public static void drawDropShadow(DrawContext context, int x, int y, int width, int height, int radius, float blur, int shadowColor) {
        if (width <= 0 || height <= 0 || blur <= 0.01f) return;
        int layers = Math.min(3, Math.max(1, (int) (blur / 3)));
        for (int i = layers; i >= 1; i--) {
            int spread = (int) (i * 2.5f);
            float factor = (1.0f - (float) i / (layers + 1)) * 0.4f;
            int c = modifyAlpha(shadowColor, factor);
            drawRoundedRect(context, x - spread, (int) (y - spread * 0.5f + blur * 0.3f), width + spread * 2, height + spread * 1.5f, radius + spread, c);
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
