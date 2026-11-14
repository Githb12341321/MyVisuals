package com.myvisuals.gui;

import net.minecraft.client.gui.DrawContext;

/**
 * Специализированный визуальный движок стекла (Apple VisionOS / Glassmorphism).
 * Обеспечивает интеграцию с ReGlass шейдерами, гладкое субпиксельное сглаживание (antialiasing),
 * многослойную светопроницаемость, зеркальные световые фаски и объемные отражения.
 */
public class GlassRenderer {

    // Градиенты и неоновые акценты
    public static final int ACCENT_CYAN = 0xFF00E5FF;
    public static final int ACCENT_PURPLE = 0xFF7C4DFF;
    public static final int ACCENT_BLUE = 0xFF2979FF;
    public static final int ACCENT_EMERALD = 0xFF00E676;
    public static final int ACCENT_CORAL = 0xFFFF5252;

    // Стеклянная палитра (приглушенная темная основа для контрастной читаемости текста)
    public static final int GLASS_BG_DEEP = 0xD8050912;
    public static final int GLASS_BG_LIGHT = 0xC0080E1A;
    public static final int GLASS_CARD_IDLE = 0x5509101C;
    public static final int GLASS_CARD_HOVER = 0x6E101D30;
    public static final int GLASS_CARD_ACTIVE = 0x8014243C;
    public static final int GLASS_SUB_PANEL = 0x75040810;

    // Мягкие ненавязчивые окантовки
    public static final int GLASS_BORDER_TOP = 0x24FFFFFF;
    public static final int GLASS_BORDER_BOTTOM = 0x0AFFFFFF;
    public static final int GLASS_BORDER_MUTED = 0x14FFFFFF;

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

    public static int getLiquidColor(long time, float offset) {
        double t = (time / 1000.0 * 1.5 + offset) % (Math.PI * 2);
        int r = (int) (Math.sin(t) * 45 + 50);
        int g = (int) (Math.sin(t + 2.0) * 75 + 175);
        int b = (int) (Math.sin(t + 4.0) * 40 + 215);
        return (0xFF << 24) | (Math.clamp(r, 0, 255) << 16) | (Math.clamp(g, 0, 255) << 8) | Math.clamp(b, 0, 255);
    }

    /**
     * Скругленный прямоугольник со 100% субпиксельным сглаживанием без ступеней и пикселей (FastShapes GPU).
     */
    public static void drawRoundedRect(DrawContext context, int x, int y, int width, int height, int radius, int color) {
        FastShapes.drawRoundedRect(context, x, y, width, height, radius, color);
    }

    /**
     * Скругленный прямоугольник с вертикальным градиентом без единого микролага (FastShapes GPU).
     */
    public static void drawRoundedGradientRect(DrawContext context, int x, int y, int width, int height, int radius, int colorTop, int colorBottom) {
        FastShapes.drawRoundedGradientRect(context, x, y, width, height, radius, colorTop, colorBottom);
    }

    /**
     * Стеклянная фаска/окантовка со сглаживанием без ступеней, дыр и мусорных пикселей (FastShapes GPU).
     */
    public static void drawRoundedOutline(DrawContext context, int x, int y, int width, int height, int radius, int colorTop, int colorBottom) {
        FastShapes.drawRoundedOutline(context, x, y, width, height, radius, colorTop, colorBottom);
    }

    /**
     * Полноценная стеклянная панель:
     * 1. Подключение шейдера ReGlass (размытие фона + рефракция мира)
     * 2. Полупрозрачное сапфировое стекло
     * 3. Зеркальный верхний отблеск
     * 4. Стеклянная фаска со светящимся акцентом
     */
    public static void drawGlassPanel(DrawContext context, int x, int y, int width, int height, int radius, long time) {
        // 1. Активация ReGlass шейдера если доступен
        ReGlassBridge.renderPanel(context, x, y, width, height, radius);

        // 2. Полупрозрачное темное стекло
        drawRoundedGradientRect(context, x, y, width, height, radius, GLASS_BG_LIGHT, GLASS_BG_DEEP);

        // 3. Мягкий рассеянный отблеск
        int sheenHeight = Math.min(height / 4, 30);
        drawRoundedGradientRect(context, x + 1, y + 1, width - 2, sheenHeight, radius - 1, 0x10FFFFFF, 0x00FFFFFF);
        context.fill(x + radius + 2, y + 1, x + width - radius - 2, y + 2, 0x1EFFFFFF);

        // 4. Мягкий световой акцент по кромке
        int fluidAccent = getLiquidColor(time, 0.0f);
        int fluidAccentFaded = modifyAlpha(fluidAccent, 0.22f);
        context.fill(x + radius + 6, y + 1, x + radius + 70, y + 2, fluidAccentFaded);

        // 5. Преломляющая сглаженная окантовка (Border)
        drawRoundedOutline(context, x, y, width, height, radius, GLASS_BORDER_TOP, GLASS_BORDER_BOTTOM);
    }

    /**
     * Стеклянная карточка модуля
     */
    public static void drawGlassCard(DrawContext context, int x, int y, int width, int height, int radius, boolean hovered, boolean enabled, boolean expanded) {
        ReGlassBridge.renderCard(context, x, y, width, height, radius, hovered, enabled);

        int bgTop;
        int bgBottom;
        int borderTop;
        int borderBottom;

        if (enabled) {
            bgTop = expanded ? 0x75122238 : 0x650E1B2C;
            bgBottom = expanded ? 0x850C1625 : 0x7509121E;
            borderTop = hovered ? 0x7000E5FF : 0x456C5CE7;
            borderBottom = hovered ? 0x406C5CE7 : 0x2000E5FF;
        } else if (hovered) {
            bgTop = GLASS_CARD_HOVER;
            bgBottom = 0x550B1422;
            borderTop = 0x30FFFFFF;
            borderBottom = 0x0EFFFFFF;
        } else {
            bgTop = GLASS_CARD_IDLE;
            bgBottom = 0x45060B14;
            borderTop = GLASS_BORDER_MUTED;
            borderBottom = 0x08FFFFFF;
        }

        drawRoundedGradientRect(context, x, y, width, height, radius, bgTop, bgBottom);

        // Тонкий внутренний блик стекла
        int sheenColor = enabled ? 0x1C00E5FF : (hovered ? 0x14FFFFFF : 0x0AFFFFFF);
        context.fill(x + radius + 1, y + 1, x + width - radius - 1, y + 2, sheenColor);

        // Сглаженная окантовка карточки
        drawRoundedOutline(context, x, y, width, height, radius, borderTop, borderBottom);
    }

    /**
     * Стеклянная капсула / таблетка (Pill)
     */
    public static void drawGlassPill(DrawContext context, int x, int y, int width, int height, int bgColor, int borderColor) {
        int radius = height / 2;
        ReGlassBridge.renderPill(context, x, y, width, height, radius);

        drawRoundedRect(context, x, y, width, height, radius, bgColor);
        // Верхний микро-блик (только на достаточной ширине)
        if (width > radius * 2 + 2) {
            context.fill(x + radius + 1, y + 1, x + width - radius - 1, y + 2, 0x30FFFFFF);
        }
        drawRoundedOutline(context, x, y, width, height, radius, borderColor, modifyAlpha(borderColor, 0.40f));
    }

    /**
     * Современный компактный свитч в стиле VisionOS / iOS
     */
    public static void drawLiquidSwitch(DrawContext context, int x, int y, int width, int height, boolean enabled, boolean hovered) {
        int radius = height / 2;

        if (enabled) {
            int gradLeft = hovered ? 0xFF00F0FF : 0xFF00E5FF;
            int gradRight = hovered ? 0xFF9965FF : 0xFF7C4DFF;

            drawRoundedGradientRect(context, x, y, width, height, radius, gradLeft, gradRight);
            drawRoundedOutline(context, x, y, width, height, radius, 0x90FFFFFF, 0x40FFFFFF);

            // Белая жемчужина (Knob)
            int knobSize = height - 4;
            int knobX = x + width - knobSize - 2;
            int knobY = y + 2;
            int knobRadius = knobSize / 2;

            drawRoundedGradientRect(context, knobX, knobY, knobSize, knobSize, knobRadius, 0xFFFFFFFF, 0xFFE2E8F0);
            context.fill(knobX + 1, knobY + 1, knobX + knobSize - 1, knobY + 2, 0x80FFFFFF);
        } else {
            int bg = hovered ? 0x4D1E3250 : 0x38121E32;
            drawRoundedRect(context, x, y, width, height, radius, bg);
            drawRoundedOutline(context, x, y, width, height, radius, hovered ? 0x45FFFFFF : 0x22FFFFFF, 0x10FFFFFF);

            int knobSize = height - 4;
            int knobX = x + 2;
            int knobY = y + 2;
            int knobRadius = knobSize / 2;

            drawRoundedRect(context, knobX, knobY, knobSize, knobSize, knobRadius, hovered ? 0xFFCBD5E1 : 0xFF94A3B8);
            context.fill(knobX + 1, knobY + 1, knobX + knobSize - 1, knobY + 2, 0x55FFFFFF);
        }
    }

    /**
     * Слайдер с градиентной жидкой шкалой
     */
    public static void drawLiquidSlider(DrawContext context, int trackX, int trackY, int trackWidth, int trackHeight, double normalized, boolean hovered, boolean dragging) {
        int radius = trackHeight / 2;

        drawRoundedRect(context, trackX, trackY, trackWidth, trackHeight, radius, 0x4808101E);
        drawRoundedOutline(context, trackX, trackY, trackWidth, trackHeight, radius, 0x20FFFFFF, 0x0EFFFFFF);

        int fillWidth = Math.clamp((int) Math.round(trackWidth * normalized), 0, trackWidth);
        if (fillWidth > 0) {
            int fillRadius = Math.min(radius, fillWidth / 2);
            int gradStart = 0xFF00E5FF;
            int gradEnd = dragging ? 0xFFB388FF : 0xFF7C4DFF;
            drawRoundedGradientRect(context, trackX, trackY, fillWidth, trackHeight, fillRadius, gradStart, gradEnd);

            if (fillWidth > 3) {
                context.fill(trackX + 2, trackY + 1, trackX + fillWidth - 2, trackY + 2, 0x50FFFFFF);
            }
        }

        int knobWidth = 6;
        int knobHeight = trackHeight + 4;
        int knobX = trackX + fillWidth - knobWidth / 2;
        int knobY = trackY - 2;
        int knobRadius = 2;

        int knobColorTop = (dragging || hovered) ? 0xFFFFFFFF : 0xFFF1F5F9;
        int knobColorBottom = (dragging || hovered) ? 0xFFE2E8F0 : 0xFFCBD5E1;
        drawRoundedGradientRect(context, knobX, knobY, knobWidth, knobHeight, knobRadius, knobColorTop, knobColorBottom);

        int dotColor = dragging ? 0xFF00E5FF : 0xFF7C4DFF;
        context.fill(knobX + knobWidth / 2 - 1, knobY + knobHeight / 2 - 1, knobX + knobWidth / 2 + 1, knobY + knobHeight / 2 + 1, dotColor);
        drawRoundedOutline(context, knobX, knobY, knobWidth, knobHeight, knobRadius, 0x85FFFFFF, 0x35FFFFFF);
    }
}
