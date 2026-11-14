package com.myvisuals.gif;

import net.minecraft.client.gui.DrawContext;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Объект анимированной GIF с вычислением таймингов и отрисовкой текущего кадра.
 */
public class GifAnimation {

    private final String id;
    private final String name;
    private final File sourceFile;
    private final List<GifFrame> frames = new ArrayList<>();
    private int totalDurationMs = 0;
    private int width = 64;
    private int height = 64;

    public GifAnimation(String id, String name, File sourceFile) {
        this.id = id;
        this.name = name;
        this.sourceFile = sourceFile;
    }

    public void addFrame(GifFrame frame) {
        frames.add(frame);
        totalDurationMs += frame.getDelayMs();
        if (frames.size() == 1) {
            this.width = frame.getWidth();
            this.height = frame.getHeight();
        }
    }

    public GifFrame getCurrentFrame(long timeMs, float speed) {
        if (frames.isEmpty()) return null;
        if (frames.size() == 1 || totalDurationMs <= 0) return frames.get(0);

        float effSpeed = Math.max(0.1f, speed);
        long loopTime = (long) (timeMs * effSpeed) % Math.max(1, totalDurationMs);
        if (loopTime < 0) loopTime += totalDurationMs;

        long elapsed = 0;
        for (GifFrame frame : frames) {
            elapsed += frame.getDelayMs();
            if (loopTime < elapsed) {
                return frame;
            }
        }
        return frames.get(0);
    }

    public void draw(DrawContext context, int x, int y, int drawWidth, int drawHeight, long timeMs, float speed, int color) {
        GifFrame frame = getCurrentFrame(timeMs, speed);
        if (frame != null) {
            frame.draw(context, x, y, drawWidth, drawHeight, color);
        }
    }

    public void draw(DrawContext context, int x, int y, int drawWidth, int drawHeight, long timeMs) {
        draw(context, x, y, drawWidth, drawHeight, timeMs, 1.0f, 0xFFFFFFFF);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public File getSourceFile() {
        return sourceFile;
    }

    public List<GifFrame> getFrames() {
        return Collections.unmodifiableList(frames);
    }

    public int getFrameCount() {
        return frames.size();
    }

    public int getTotalDurationMs() {
        return totalDurationMs;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
