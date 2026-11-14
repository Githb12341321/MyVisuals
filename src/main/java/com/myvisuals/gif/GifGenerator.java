package com.myvisuals.gif;

import net.minecraft.client.texture.NativeImage;
import net.minecraft.util.Identifier;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Генератор встроенных процедурных GIF-анимаций.
 * Гарантирует наличие высококачественных стилизованных анимаций в моде «из коробки»,
 * даже если пользователь еще не добавил собственные файлы.
 */
public class GifGenerator {

    public static List<GifAnimation> createBuiltinPresets() {
        List<GifAnimation> list = new ArrayList<>();
        list.add(createCyberOrb());
        list.add(createCatVibing());
        list.add(createPixelHeart());
        list.add(createSonicWaves());
        list.add(createMagicStar());
        list.add(createRetroFlame());
        return list;
    }

    public static GifAnimation createCyberOrb() {
        int size = 96;
        int frameCount = 18;
        int delay = 60;
        GifAnimation anim = new GifAnimation("cyber_orb", "Cyber Orb (VisionOS)", null);

        for (int i = 0; i < frameCount; i++) {
            BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            float t = (float) i / frameCount;
            float cx = size / 2.0f;
            float cy = size / 2.0f;

            // Внешнее неоновое свечение
            float pulse = (float) Math.sin(t * Math.PI * 2) * 4.0f;
            float r = size * 0.35f + pulse;

            // Вращающиеся энергетические кольца
            double angle = t * Math.PI * 2;
            g.setColor(new Color(0, 229, 255, 60));
            g.setStroke(new BasicStroke(3.0f));
            g.draw(new Ellipse2D.Float(cx - r - 4, cy - (r + 4) * 0.4f, (r + 4) * 2, (r + 4) * 0.8f));

            // Центральная сфера с радиальным градиентом
            Color c1 = new Color(0, 229, 255, 230);
            Color c2 = new Color(124, 77, 255, 200);
            Color c3 = new Color(10, 20, 40, 240);

            float[] dist = {0.0f, 0.65f, 1.0f};
            Color[] colors = {c1, c2, c3};
            float lightX = cx - r * 0.35f + (float) Math.cos(angle) * 3f;
            float lightY = cy - r * 0.35f + (float) Math.sin(angle) * 3f;

            RadialGradientPaint paint = new RadialGradientPaint(lightX, lightY, r * 1.2f, dist, colors);
            g.setPaint(paint);
            g.fill(new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2));

            // Орбитальная частица
            float ox = cx + (float) Math.cos(angle) * (r + 6);
            float oy = cy + (float) Math.sin(angle) * (r + 6) * 0.4f;
            g.setColor(Color.WHITE);
            g.fill(new Ellipse2D.Float(ox - 3, oy - 3, 6, 6));

            g.dispose();
            anim.addFrame(toFrame(img, "cyber_orb", i, delay, size, size));
        }
        return anim;
    }

    public static GifAnimation createCatVibing() {
        int size = 96;
        int frameCount = 14;
        int delay = 75;
        GifAnimation anim = new GifAnimation("cat_vibing", "Cat Jam (Vibing)", null);

        for (int i = 0; i < frameCount; i++) {
            BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            float t = (float) i / frameCount;
            // Ритмичное покачивание головы вверх-вниз
            float bob = (float) Math.sin(t * Math.PI * 2) * 5.0f;
            float tilt = (float) Math.sin(t * Math.PI * 2) * 0.08f;

            g.translate(size / 2.0, size / 2.0);
            g.rotate(tilt);
            g.translate(-size / 2.0, -size / 2.0 + bob);

            // Тело
            g.setColor(new Color(245, 247, 250));
            g.fill(new RoundRectangle2D.Float(26, 46, 44, 40, 24, 24));

            // Голова
            g.fill(new RoundRectangle2D.Float(20, 24, 56, 40, 28, 28));

            // Ушки
            Path2D.Float leftEar = new Path2D.Float();
            leftEar.moveTo(24, 30);
            leftEar.lineTo(34, 10);
            leftEar.lineTo(44, 26);
            leftEar.closePath();
            g.fill(leftEar);

            Path2D.Float rightEar = new Path2D.Float();
            rightEar.moveTo(52, 26);
            rightEar.lineTo(62, 10);
            rightEar.lineTo(72, 30);
            rightEar.closePath();
            g.fill(rightEar);

            // Розовые внутренности ушек
            g.setColor(new Color(255, 140, 180));
            Path2D.Float inLeft = new Path2D.Float();
            inLeft.moveTo(28, 28);
            inLeft.lineTo(34, 16);
            inLeft.lineTo(40, 26);
            inLeft.closePath();
            g.fill(inLeft);

            Path2D.Float inRight = new Path2D.Float();
            inRight.moveTo(56, 26);
            inRight.lineTo(62, 16);
            inRight.lineTo(68, 28);
            inRight.closePath();
            g.fill(inRight);

            // Закрытые довольные глаза ^ ^
            g.setColor(new Color(30, 41, 59));
            g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawArc(32, 36, 10, 8, 0, 180);
            g.drawArc(54, 36, 10, 8, 0, 180);

            // Носик и ротик :3
            g.setColor(new Color(255, 120, 160));
            g.fillOval(46, 43, 4, 3);
            g.setColor(new Color(51, 65, 85));
            g.drawArc(42, 44, 6, 6, 180, 180);
            g.drawArc(48, 44, 6, 6, 180, 180);

            // Музыкальные ноты над котом ♪ ♫
            float noteY = 20 - (t * 18);
            float noteAlpha = Math.max(0, 1.0f - t);
            g.setColor(new Color(0, 229, 255, (int) (noteAlpha * 255)));
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
            g.drawString("♪", 68 + bob, noteY);

            g.dispose();
            anim.addFrame(toFrame(img, "cat_vibing", i, delay, size, size));
        }
        return anim;
    }

    public static GifAnimation createPixelHeart() {
        int size = 80;
        int frameCount = 12;
        int delay = 70;
        GifAnimation anim = new GifAnimation("pixel_heart", "Pixel Heart Pulse", null);

        for (int i = 0; i < frameCount; i++) {
            BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            float t = (float) i / frameCount;
            float beat = (float) Math.pow(Math.sin(t * Math.PI), 3) * 0.22f;
            float scale = 0.88f + beat;

            g.translate(size / 2.0, size / 2.0);
            g.scale(scale, scale);
            g.translate(-size / 2.0, -size / 2.0);

            // Внешнее неоновое сияние
            g.setColor(new Color(255, 45, 85, 90));
            drawHeartPath(g, size, 4.0f);

            // Основное сердце
            g.setColor(new Color(255, 45, 85));
            drawHeartPath(g, size, 0.0f);

            // Блик сверху слева
            g.setColor(new Color(255, 255, 255, 200));
            g.fillOval(26, 26, 8, 8);

            g.dispose();
            anim.addFrame(toFrame(img, "pixel_heart", i, delay, size, size));
        }
        return anim;
    }

    private static void drawHeartPath(Graphics2D g, int size, float expand) {
        float cx = size / 2.0f;
        float cy = size / 2.0f;
        float s = (size * 0.32f) + expand;

        Path2D.Float p = new Path2D.Float();
        p.moveTo(cx, cy + s * 0.85f);
        p.curveTo(cx - s * 1.3f, cy - s * 0.2f, cx - s * 1.1f, cy - s * 1.1f, cx, cy - s * 0.4f);
        p.curveTo(cx + s * 1.1f, cy - s * 1.1f, cx + s * 1.3f, cy - s * 0.2f, cx, cy + s * 0.85f);
        p.closePath();
        g.fill(p);
    }

    public static GifAnimation createSonicWaves() {
        int size = 96;
        int frameCount = 14;
        int delay = 60;
        GifAnimation anim = new GifAnimation("sonic_waves", "Sonic Visualizer", null);

        int bars = 5;
        float barW = 10;
        float gap = 5;
        float totalW = bars * barW + (bars - 1) * gap;
        float startX = (size - totalW) / 2.0f;
        float baseY = size * 0.75f;

        for (int i = 0; i < frameCount; i++) {
            BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            float t = (float) i / frameCount;

            for (int b = 0; b < bars; b++) {
                double offset = (b * 1.25);
                float h = (float) (Math.sin((t * Math.PI * 2) + offset) * 0.5 + 0.5) * 42.0f + 10.0f;

                float bx = startX + b * (barW + gap);
                float by = baseY - h;

                // Неоновый градиент для каждого столбика
                Color topColor = new Color(0, 229, 255);
                Color botColor = new Color(124, 77, 255);
                GradientPaint gp = new GradientPaint(bx, by, topColor, bx, baseY, botColor);
                g.setPaint(gp);
                g.fill(new RoundRectangle2D.Float(bx, by, barW, h, 6, 6));

                // Белая макушка
                g.setColor(Color.WHITE);
                g.fill(new RoundRectangle2D.Float(bx, by, barW, 3, 2, 2));
            }

            g.dispose();
            anim.addFrame(toFrame(img, "sonic_waves", i, delay, size, size));
        }
        return anim;
    }

    public static GifAnimation createMagicStar() {
        int size = 80;
        int frameCount = 12;
        int delay = 80;
        GifAnimation anim = new GifAnimation("magic_star", "Magic Sparkle", null);

        for (int i = 0; i < frameCount; i++) {
            BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            float t = (float) i / frameCount;
            float rot = t * (float) (Math.PI * 0.5);
            float r = (float) (Math.sin(t * Math.PI * 2) * 4.0 + 26.0);
            float cx = size / 2.0f;
            float cy = size / 2.0f;

            // Звезда с 4 вогнутыми лучами
            Path2D.Float star = new Path2D.Float();
            for (int a = 0; a < 4; a++) {
                double ang = rot + a * (Math.PI / 2.0);
                double nextAng = ang + (Math.PI / 2.0);
                float x1 = cx + (float) Math.cos(ang) * r;
                float y1 = cy + (float) Math.sin(ang) * r;
                float x2 = cx + (float) Math.cos(nextAng) * r;
                float y2 = cy + (float) Math.sin(nextAng) * r;

                if (a == 0) star.moveTo(x1, y1);
                star.quadTo(cx, cy, x2, y2);
            }
            star.closePath();

            // Ореол
            g.setColor(new Color(255, 215, 0, 80));
            g.fill(star);

            // Ядро
            g.setColor(new Color(255, 235, 120));
            g.fill(star);

            // Белый блик
            g.setColor(Color.WHITE);
            g.fillOval((int) cx - 4, (int) cy - 4, 8, 8);

            g.dispose();
            anim.addFrame(toFrame(img, "magic_star", i, delay, size, size));
        }
        return anim;
    }

    public static GifAnimation createRetroFlame() {
        int size = 80;
        int frameCount = 14;
        int delay = 70;
        GifAnimation anim = new GifAnimation("retro_flame", "Retro Flame", null);

        for (int i = 0; i < frameCount; i++) {
            BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            float t = (float) i / frameCount;
            float wave = (float) Math.sin(t * Math.PI * 2) * 5.0f;
            float cx = size / 2.0f;
            float cy = size * 0.78f;

            // Внешнее пламя
            Path2D.Float flame = new Path2D.Float();
            flame.moveTo(cx, cy - 46 + wave);
            flame.quadTo(cx + 22, cy - 20, cx + 18, cy);
            flame.quadTo(cx, cy + 6, cx - 18, cy);
            flame.quadTo(cx - 22, cy - 20, cx, cy - 46 + wave);
            flame.closePath();

            g.setColor(new Color(255, 87, 34));
            g.fill(flame);

            // Внутреннее яркое ядро
            Path2D.Float core = new Path2D.Float();
            core.moveTo(cx, cy - 28 + wave * 0.7f);
            core.quadTo(cx + 12, cy - 10, cx + 10, cy);
            core.quadTo(cx, cy + 3, cx - 10, cy);
            core.quadTo(cx - 12, cy - 10, cx, cy - 28 + wave * 0.7f);
            core.closePath();

            g.setColor(new Color(255, 214, 0));
            g.fill(core);

            g.dispose();
            anim.addFrame(toFrame(img, "retro_flame", i, delay, size, size));
        }
        return anim;
    }

    private static GifFrame toFrame(BufferedImage img, String animId, int index, int delay, int w, int h) {
        NativeImage nativeImage = new NativeImage(w, h, false);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                nativeImage.setColorArgb(x, y, img.getRGB(x, y));
            }
        }
        Identifier frameId = Identifier.of("myvisuals", "builtin_gif_" + animId + "_" + index);
        return new GifFrame(frameId, nativeImage, delay, w, h);
    }
}
