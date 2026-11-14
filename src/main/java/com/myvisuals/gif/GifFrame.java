package com.myvisuals.gif;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

/**
 * Отдельный кадр GIF-анимации с собственной GPU-текстурой и задержкой отображения.
 */
public class GifFrame {

    private final Identifier textureId;
    private final NativeImage nativeImage;
    private final int delayMs;
    private final int width;
    private final int height;
    private boolean uploaded = false;

    public GifFrame(Identifier textureId, NativeImage nativeImage, int delayMs, int width, int height) {
        this.textureId = textureId;
        this.nativeImage = nativeImage;
        this.delayMs = Math.max(10, delayMs);
        this.width = width;
        this.height = height;
    }

    public void ensureUploaded() {
        if (!uploaded && nativeImage != null) {
            try {
                NativeImageBackedTexture texture = new NativeImageBackedTexture(() -> textureId.toString(), nativeImage);
                texture.upload();
                MinecraftClient.getInstance().getTextureManager().registerTexture(textureId, texture);
                uploaded = true;
            } catch (Throwable ignored) {
            }
        }
    }

    public void draw(DrawContext context, int x, int y, int drawWidth, int drawHeight, int color) {
        ensureUploaded();
        if (!uploaded) return;

        context.drawTexture(
                RenderPipelines.GUI_TEXTURED,
                textureId,
                x, y,
                0.0f, 0.0f,
                drawWidth, drawHeight,
                width, height,
                color
        );
    }

    public void draw(DrawContext context, int x, int y, int drawWidth, int drawHeight) {
        draw(context, x, y, drawWidth, drawHeight, 0xFFFFFFFF);
    }

    public int getDelayMs() {
        return delayMs;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public Identifier getTextureId() {
        return textureId;
    }
}
