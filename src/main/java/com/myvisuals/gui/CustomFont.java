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
import org.joml.Matrix3x2fStack;

import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

public class CustomFont {

    public static final float SCALE = 2.0f;

    public static CustomFont REGULAR;
    public static CustomFont BOLD;
    public static CustomFont TITLE;
    public static CustomFont SMALL;

    private static boolean initialized = false;

    private final Font font;
    private final Identifier textureId;
    private final int atlasSize = 1024;
    private final Map<Character, Glyph> glyphMap = new HashMap<>();
    private static final int FAST_TABLE_SIZE = 1200;
    private final Glyph[] fastGlyphs = new Glyph[FAST_TABLE_SIZE];
    private final Map<String, Integer> widthCache = new HashMap<>(256);
    private int fontHeight = 16;
    private NativeImage nativeImage;
    private boolean textureRegistered = false;

    public record Glyph(int x, int y, int width, int height, int advance) {}

    public static void init() {
        if (initialized) return;

        try {
            Font baseFont = null;
            java.io.InputStream rawStream = CustomFont.class.getResourceAsStream("/assets/myvisuals/font/comic_sans.ttf");
            if (rawStream == null) {
                rawStream = CustomFont.class.getResourceAsStream("/assets/myvisuals/font/ComicSansMS.ttf");
            }
            if (rawStream == null) {
                rawStream = CustomFont.class.getResourceAsStream("/assets/myvisuals/font/comic.ttf");
            }
            if (rawStream != null) {
                try (java.io.InputStream stream = rawStream) {
                    baseFont = Font.createFont(Font.TRUETYPE_FONT, stream);
                    GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(baseFont);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }

            if (baseFont == null) {
                baseFont = new Font("Comic Sans MS", Font.PLAIN, 18);
                if (!baseFont.getFamily().toLowerCase().contains("comic")) {
                    baseFont = new Font("Comic Sans", Font.PLAIN, 18);
                    if (!baseFont.getFamily().toLowerCase().contains("comic")) {
                        baseFont = new Font(Font.SANS_SERIF, Font.PLAIN, 18);
                    }
                }
            }

            // Идеальные пропорции Comic Sans MS со сглаживанием 2x HiDPI
            REGULAR = new CustomFont(baseFont.deriveFont(Font.PLAIN, 12.5f * SCALE), "regular");
            BOLD = new CustomFont(baseFont.deriveFont(Font.BOLD, 12.5f * SCALE), "bold");
            TITLE = new CustomFont(baseFont.deriveFont(Font.BOLD, 15.5f * SCALE), "title");
            SMALL = new CustomFont(baseFont.deriveFont(Font.PLAIN, 10.0f * SCALE), "small");

            initialized = true;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public CustomFont(Font font, String name) {
        this.font = font;
        this.textureId = Identifier.of("myvisuals", "font_" + name);
        buildAtlas();
    }

    private void buildAtlas() {
        BufferedImage image = new BufferedImage(atlasSize, atlasSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();

        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2d.setFont(this.font);

        FontMetrics metrics = g2d.getFontMetrics();
        this.fontHeight = metrics.getHeight();

        int curX = 6;
        int curY = 6;
        int rowHeight = 0;

        StringBuilder sb = new StringBuilder();
        // ASCII
        for (char c = 32; c <= 126; c++) sb.append(c);
        // Кириллица
        for (char c = 1040; c <= 1103; c++) sb.append(c);
        sb.append('Ё').append('ё');
        // Специальные векторные символы и кастомные иконки интерфейса
        sb.append("✦✧⚡❖⚙●○✕✓‹›▲▼⏱◈♨⌨|[]()+-/*=!?@#$%^&_{}:;\"'<>,.~`\\");

        String charset = sb.toString();

        for (int i = 0; i < charset.length(); i++) {
            char c = charset.charAt(i);
            int w = metrics.charWidth(c);
            int h = metrics.getHeight();

            if (isCustomVectorSymbol(c)) {
                w = Math.max((int) (14 * SCALE), metrics.charWidth('M'));
            } else if (w <= 0) {
                w = (int) (8 * SCALE);
            }

            if (curX + w + 8 >= atlasSize) {
                curX = 6;
                curY += rowHeight + 8;
                rowHeight = 0;
            }

            rowHeight = Math.max(rowHeight, h);

            g2d.setColor(Color.WHITE);

            if (isCustomVectorSymbol(c)) {
                drawCustomVectorSymbol(g2d, c, curX + 1, curY + 1, w - 2, h - 2);
            } else {
                g2d.drawString(String.valueOf(c), curX, curY + metrics.getAscent());
            }

            Glyph g = new Glyph(curX, curY, w, h, w);
            glyphMap.put(c, g);
            if (c < FAST_TABLE_SIZE) {
                fastGlyphs[c] = g;
            }
            curX += w + 8;
        }

        g2d.dispose();

        this.nativeImage = new NativeImage(atlasSize, atlasSize, false);
        for (int y = 0; y < atlasSize; y++) {
            for (int x = 0; x < atlasSize; x++) {
                int argb = image.getRGB(x, y);
                this.nativeImage.setColorArgb(x, y, argb);
            }
        }
    }

    private void ensureTexture() {
        if (!textureRegistered && nativeImage != null) {
            try {
                NativeImageBackedTexture texture = new NativeImageBackedTexture(() -> textureId.toString(), nativeImage);
                texture.upload();

                // Активация билинейной фильтрации (LINEAR) для идеальной гладкости без пикселей
                try {
                    Field samplerField = AbstractTexture.class.getDeclaredField("sampler");
                    samplerField.setAccessible(true);
                    samplerField.set(texture, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
                } catch (Throwable ignored) {
                }

                MinecraftClient.getInstance().getTextureManager().registerTexture(textureId, texture);
                textureRegistered = true;
                nativeImage.close();
                nativeImage = null;
            } catch (Throwable ignored) {
            }
        }
    }

    private boolean isCustomVectorSymbol(char c) {
        return c == '✦' || c == '✧' || c == '⚡' || c == '❖' || c == '⚙'
                || c == '●' || c == '○' || c == '✕' || c == '✓' || c == '‹' || c == '›'
                || c == '▲' || c == '▼' || c == '⏱' || c == '◈' || c == '♨' || c == '⌨';
    }

    private void drawCustomVectorSymbol(Graphics2D g, char c, int x, int y, int w, int h) {
        float cx = x + w / 2.0f;
        float cy = y + h / 2.0f;
        float r = Math.min(w, h) * 0.44f;

        switch (c) {
            case '✦' -> {
                // Премиальная 4-конечная звезда с вогнутыми гранями
                Path2D.Float path = new Path2D.Float();
                path.moveTo(cx, cy - r);
                path.quadTo(cx, cy, cx + r, cy);
                path.quadTo(cx, cy, cx, cy + r);
                path.quadTo(cx, cy, cx - r, cy);
                path.quadTo(cx, cy, cx, cy - r);
                path.closePath();
                g.fill(path);

                // Центральный акцентный ромбик
                Path2D.Float core = new Path2D.Float();
                float cr = r * 0.28f;
                core.moveTo(cx, cy - cr);
                core.lineTo(cx + cr, cy);
                core.lineTo(cx, cy + cr);
                core.lineTo(cx - cr, cy);
                core.closePath();
                g.setColor(new Color(255, 255, 255, 220));
                g.fill(core);
                g.setColor(Color.WHITE);
            }
            case '✧' -> {
                // Иконка категории RENDER / Визуалы: глаз-линза со световым блеском
                g.setStroke(new BasicStroke(Math.max(1.5f, r * 0.24f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D.Float eye = new Path2D.Float();
                eye.moveTo(cx - r * 0.95f, cy);
                eye.quadTo(cx, cy - r * 0.75f, cx + r * 0.95f, cy);
                eye.quadTo(cx, cy + r * 0.75f, cx - r * 0.95f, cy);
                eye.closePath();
                g.draw(eye);

                // Зрачок / диафрагма
                float pupilR = r * 0.35f;
                g.fillOval((int) (cx - pupilR), (int) (cy - pupilR), (int) (pupilR * 2), (int) (pupilR * 2));
            }
            case '⚡' -> {
                // Иконка категории MOVEMENT: динамичная неоновая молния скорости
                Path2D.Float bolt = new Path2D.Float();
                bolt.moveTo(cx + r * 0.25f, cy - r);
                bolt.lineTo(cx - r * 0.65f, cy + r * 0.05f);
                bolt.lineTo(cx - r * 0.05f, cy + r * 0.05f);
                bolt.lineTo(cx - r * 0.3f, cy + r);
                bolt.lineTo(cx + r * 0.75f, cy - r * 0.15f);
                bolt.lineTo(cx + r * 0.12f, cy - r * 0.15f);
                bolt.closePath();
                g.fill(bolt);
            }
            case '❖' -> {
                // Элегантный сияющий ромб / кристал категории Рендер
                Path2D.Float gem = new Path2D.Float();
                gem.moveTo(cx, cy - r * 1.1f);
                gem.lineTo(cx + r * 0.95f, cy);
                gem.lineTo(cx, cy + r * 1.1f);
                gem.lineTo(cx - r * 0.95f, cy);
                gem.closePath();
                g.fill(gem);
            }
            case '⚙' -> {
                // Прецизионная шестеренка настроек с 6 зубьями
                float outR = r * 0.88f;
                float inR = r * 0.62f;
                Path2D.Float gear = new Path2D.Float();
                int teeth = 6;
                for (int t = 0; t < teeth; t++) {
                    double a1 = (t * 2 * Math.PI) / teeth;
                    double a2 = a1 + (Math.PI / teeth) * 0.45;
                    double a3 = a1 + (Math.PI / teeth) * 0.85;
                    double a4 = (t + 1) * 2 * Math.PI / teeth;

                    float p1x = (float) (cx + Math.cos(a1) * inR);
                    float p1y = (float) (cy + Math.sin(a1) * inR);
                    float p2x = (float) (cx + Math.cos(a2) * outR);
                    float p2y = (float) (cy + Math.sin(a2) * outR);
                    float p3x = (float) (cx + Math.cos(a3) * outR);
                    float p3y = (float) (cy + Math.sin(a3) * outR);
                    float p4x = (float) (cx + Math.cos(a4) * inR);
                    float p4y = (float) (cy + Math.sin(a4) * inR);

                    if (t == 0) gear.moveTo(p1x, p1y);
                    else gear.lineTo(p1x, p1y);
                    gear.lineTo(p2x, p2y);
                    gear.lineTo(p3x, p3y);
                    gear.lineTo(p4x, p4y);
                }
                gear.closePath();
                g.fill(gear);

                // Внутреннее отверстие
                float holeR = r * 0.28f;
                g.setComposite(AlphaComposite.Clear);
                g.fillOval((int) (cx - holeR), (int) (cy - holeR), (int) (holeR * 2), (int) (holeR * 2));
                g.setComposite(AlphaComposite.SrcOver);
            }
            case '●' -> {
                // Сглаженная активная точка-индикатор
                float dotR = r * 0.65f;
                g.fillOval((int) (cx - dotR), (int) (cy - dotR), (int) (dotR * 2), (int) (dotR * 2));
            }
            case '○' -> {
                // Неактивное кольцо-индикатор
                float ringR = r * 0.65f;
                g.setStroke(new BasicStroke(Math.max(1.5f, r * 0.22f)));
                g.drawOval((int) (cx - ringR), (int) (cy - ringR), (int) (ringR * 2), (int) (ringR * 2));
            }
            case '✕' -> {
                // Крестик закрытия со скругленными концами
                g.setStroke(new BasicStroke(Math.max(2.0f, r * 0.32f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                float k = r * 0.65f;
                g.drawLine((int) (cx - k), (int) (cy - k), (int) (cx + k), (int) (cy + k));
                g.drawLine((int) (cx + k), (int) (cy - k), (int) (cx - k), (int) (cy + k));
            }
            case '✓' -> {
                // Галочка подтверждения
                g.setStroke(new BasicStroke(Math.max(2.0f, r * 0.32f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine((int) (cx - r * 0.75f), (int) (cy), (int) (cx - r * 0.15f), (int) (cy + r * 0.65f));
                g.drawLine((int) (cx - r * 0.15f), (int) (cy + r * 0.65f), (int) (cx + r * 0.85f), (int) (cy - r * 0.65f));
            }
            case '‹' -> {
                g.setStroke(new BasicStroke(Math.max(1.8f, r * 0.28f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine((int) (cx + r * 0.35f), (int) (cy - r * 0.55f), (int) (cx - r * 0.35f), (int) (cy));
                g.drawLine((int) (cx - r * 0.35f), (int) (cy), (int) (cx + r * 0.35f), (int) (cy + r * 0.55f));
            }
            case '›' -> {
                g.setStroke(new BasicStroke(Math.max(1.8f, r * 0.28f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine((int) (cx - r * 0.35f), (int) (cy - r * 0.55f), (int) (cx + r * 0.35f), (int) (cy));
                g.drawLine((int) (cx + r * 0.35f), (int) (cy), (int) (cx - r * 0.35f), (int) (cy + r * 0.55f));
            }
            case '▲' -> {
                Path2D.Float tri = new Path2D.Float();
                tri.moveTo(cx, cy - r * 0.6f);
                tri.lineTo(cx + r * 0.65f, cy + r * 0.5f);
                tri.lineTo(cx - r * 0.65f, cy + r * 0.5f);
                tri.closePath();
                g.fill(tri);
            }
            case '▼' -> {
                Path2D.Float tri = new Path2D.Float();
                tri.moveTo(cx - r * 0.65f, cy - r * 0.5f);
                tri.lineTo(cx + r * 0.65f, cy - r * 0.5f);
                tri.lineTo(cx, cy + r * 0.6f);
                tri.closePath();
                g.fill(tri);
            }
            case '⏱' -> {
                // Иконка часов для времени ватермарки
                float clockR = r * 0.85f;
                g.setStroke(new BasicStroke(Math.max(1.5f, r * 0.22f)));
                g.drawOval((int) (cx - clockR), (int) (cy - clockR), (int) (clockR * 2), (int) (clockR * 2));
                g.drawLine((int) cx, (int) cy, (int) cx, (int) (cy - clockR * 0.55f));
                g.drawLine((int) cx, (int) cy, (int) (cx + clockR * 0.45f), (int) cy);
            }
            case '◈' -> {
                // Алмазный спидометр / индикатор производительности (FPS)
                float dR = r * 0.85f;
                Path2D.Float diamond = new Path2D.Float();
                diamond.moveTo(cx, cy - dR);
                diamond.lineTo(cx + dR, cy);
                diamond.lineTo(cx, cy + dR);
                diamond.lineTo(cx - dR, cy);
                diamond.closePath();
                g.setStroke(new BasicStroke(Math.max(1.5f, r * 0.22f)));
                g.draw(diamond);
                float dotR = r * 0.3f;
                g.fillOval((int) (cx - dotR), (int) (cy - dotR), (int) (dotR * 2), (int) (dotR * 2));
            }
            case '♨' -> {
                // Иконка пламени / зелья (для виджета Potions)
                Path2D.Float flame = new Path2D.Float();
                flame.moveTo(cx, cy - r * 0.95f);
                flame.quadTo(cx + r * 0.85f, cy - r * 0.05f, cx + r * 0.75f, cy + r * 0.55f);
                flame.quadTo(cx + r * 0.55f, cy + r * 0.98f, cx, cy + r * 0.98f);
                flame.quadTo(cx - r * 0.55f, cy + r * 0.98f, cx - r * 0.75f, cy + r * 0.55f);
                flame.quadTo(cx - r * 0.85f, cy - r * 0.05f, cx, cy - r * 0.95f);
                flame.closePath();
                g.fill(flame);

                Path2D.Float core = new Path2D.Float();
                core.moveTo(cx, cy + r * 0.15f);
                core.quadTo(cx + r * 0.38f, cy + r * 0.45f, cx, cy + r * 0.82f);
                core.quadTo(cx - r * 0.38f, cy + r * 0.45f, cx, cy + r * 0.15f);
                core.closePath();
                g.setColor(new Color(255, 255, 255, 210));
                g.fill(core);
                g.setColor(Color.WHITE);
            }
            case '⌨' -> {
                // Иконка клавиатуры / биндов (для виджета Keybinds)
                g.setStroke(new BasicStroke(Math.max(1.5f, r * 0.24f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                float kw = r * 0.85f;
                float kh = r * 0.55f;
                g.drawRoundRect((int) (cx - kw / 2.0f), (int) (cy - kh / 2.0f), (int) kw, (int) kh, (int) (r * 0.2f), (int) (r * 0.2f));

                float d = r * 0.85f;
                float s = r * 0.32f;
                // Верх-лево
                g.drawLine((int) (cx - d), (int) (cy - d + s), (int) (cx - d), (int) (cy - d));
                g.drawLine((int) (cx - d), (int) (cy - d), (int) (cx - d + s), (int) (cy - d));
                // Верх-право
                g.drawLine((int) (cx + d - s), (int) (cy - d), (int) (cx + d), (int) (cy - d));
                g.drawLine((int) (cx + d), (int) (cy - d), (int) (cx + d), (int) (cy - d + s));
                // Низ-лево
                g.drawLine((int) (cx - d), (int) (cy + d - s), (int) (cx - d), (int) (cy + d));
                g.drawLine((int) (cx - d), (int) (cy + d), (int) (cx - d + s), (int) (cy + d));
                // Низ-право
                g.drawLine((int) (cx + d - s), (int) (cy + d), (int) (cx + d), (int) (cy + d));
                g.drawLine((int) (cx + d), (int) (cy + d), (int) (cx + d), (int) (cy + d - s));
            }
        }
    }

    public void drawString(DrawContext context, String text, float x, float y, int color) {
        if (text == null || text.isEmpty() || (color & 0xFF000000) == 0) return;
        ensureTexture();
        if (!textureRegistered) return;

        Matrix3x2fStack matrices = context.getMatrices();
        matrices.pushMatrix();
        matrices.translate(x, y);
        matrices.scale(1.0f / SCALE, 1.0f / SCALE);

        int curX = 0;
        int currentColor = color;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            // Обработка цветовых кодов §
            if (c == '§' && i + 1 < text.length()) {
                char code = Character.toLowerCase(text.charAt(i + 1));
                currentColor = switch (code) {
                    case '0' -> 0xFF000000;
                    case '1' -> 0xFF0000AA;
                    case '2' -> 0xFF00AA00;
                    case '3' -> 0xFF00AAAA;
                    case '4' -> 0xFFAA0000;
                    case '5' -> 0xFFAA00AA;
                    case '6' -> 0xFFFFAA00;
                    case '7' -> 0xFFAAAAAA;
                    case '8' -> 0xFF555555;
                    case '9' -> 0xFF5555FF;
                    case 'a' -> 0xFF55FF55;
                    case 'b' -> 0xFF55FFFF;
                    case 'c' -> 0xFFFF5555;
                    case 'd' -> 0xFFFF55FF;
                    case 'e' -> 0xFFFFFF55;
                    case 'f' -> 0xFFFFFFFF;
                    case 'r' -> color;
                    default -> currentColor;
                };
                i++;
                continue;
            }

            Glyph glyph = (c < FAST_TABLE_SIZE) ? fastGlyphs[c] : glyphMap.get(c);
            if (glyph == null) {
                glyph = fastGlyphs['?'];
                if (glyph == null) continue;
            }

            context.drawTexture(
                    RenderPipelines.GUI_TEXTURED,
                    textureId,
                    curX,
                    0,
                    (float) glyph.x(),
                    (float) glyph.y(),
                    glyph.width(),
                    glyph.height(),
                    atlasSize,
                    atlasSize,
                    currentColor
            );

            curX += glyph.advance();
        }

        matrices.popMatrix();
    }

    public void drawStringWithShadow(DrawContext context, String text, float x, float y, int color) {
        if (text == null || text.isEmpty() || (color & 0xFF000000) == 0) return;
        drawString(context, text, x + 0.6f, y + 0.6f, 0x55000000);
        drawString(context, text, x, y, color);
    }

    public void drawCenteredString(DrawContext context, String text, float x, float y, int color) {
        float width = getStringWidth(text);
        drawString(context, text, x - width / 2.0f, y, color);
    }

    public void drawCenteredStringWithShadow(DrawContext context, String text, float x, float y, int color) {
        float width = getStringWidth(text);
        drawStringWithShadow(context, text, x - width / 2.0f, y, color);
    }

    public int getStringWidth(String text) {
        if (text == null || text.isEmpty()) return 0;
        Integer cached = widthCache.get(text);
        if (cached != null) return cached;

        int width = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '§' && i + 1 < text.length()) {
                i++;
                continue;
            }
            Glyph glyph = (c < FAST_TABLE_SIZE) ? fastGlyphs[c] : glyphMap.get(c);
            if (glyph != null) {
                width += glyph.advance();
            } else {
                width += (int) (8 * SCALE);
            }
        }
        int result = (int) Math.ceil(width / SCALE);
        if (widthCache.size() < 1024) {
            widthCache.put(text, result);
        }
        return result;
    }

    public int getFontHeight() {
        return (int) Math.ceil(fontHeight / SCALE);
    }
}
