package com.myvisuals.gui;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Менеджер позиционирования элементов HUD (Watermark, ArrayList, TargetHUD, Potions, Keybinds).
 * Позволяет перетаскивать виджеты мышью при открытом чате и сохраняет их координаты в config/myvisuals_hud.json.
 */
public class HudPositionManager {

    private static final Logger LOGGER = LoggerFactory.getLogger("MyVisuals-HUD");
    private static final HudPositionManager INSTANCE = new HudPositionManager();

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Path configFile = FabricLoader.getInstance().getConfigDir().resolve("myvisuals_hud.json");

    // -1 означает автоматическое выравнивание по умолчанию
    private int watermarkX = -1;
    private int watermarkY = 8;
    private int watermarkWidth = 140;
    private int watermarkHeight = 22;

    private int arrayListX = -1;
    private int arrayListY = 8;
    private int arrayListWidth = 120;
    private int arrayListHeight = 40;

    private int targetHudX = -1;
    private int targetHudY = -1;
    private int targetHudWidth = 165;
    private int targetHudHeight = 52;

    private int potionsX = 8;
    private int potionsY = 120;
    private int potionsWidth = 145;
    private int potionsHeight = 80;

    private int keybindsX = 8;
    private int keybindsY = 220;
    private int keybindsWidth = 125;
    private int keybindsHeight = 80;

    private int gifX = 18;
    private int gifY = 220;
    private int gifWidth = 80;
    private int gifHeight = 80;

    // Состояние перетаскивания
    private boolean draggingWatermark = false;
    private boolean draggingArrayList = false;
    private boolean draggingTargetHud = false;
    private boolean draggingPotions = false;
    private boolean draggingKeybinds = false;
    private boolean draggingGif = false;
    private double dragOffsetX = 0;
    private double dragOffsetY = 0;

    private static class HudConfig {
        int watermarkX = -1;
        int watermarkY = 8;
        int arrayListX = -1;
        int arrayListY = 8;
        int targetHudX = -1;
        int targetHudY = -1;
        int potionsX = 8;
        int potionsY = 120;
        int keybindsX = 8;
        int keybindsY = 220;
        int gifX = 18;
        int gifY = 220;
    }

    private HudPositionManager() {
    }

    public static HudPositionManager getInstance() {
        return INSTANCE;
    }

    public synchronized void load() {
        try {
            if (Files.exists(configFile)) {
                try (Reader reader = Files.newBufferedReader(configFile)) {
                    HudConfig config = gson.fromJson(reader, HudConfig.class);
                    if (config != null) {
                        this.watermarkX = config.watermarkX;
                        this.watermarkY = config.watermarkY;
                        this.arrayListX = config.arrayListX;
                        this.arrayListY = config.arrayListY;
                        this.targetHudX = config.targetHudX;
                        this.targetHudY = config.targetHudY;
                        this.potionsX = config.potionsX;
                        this.potionsY = config.potionsY;
                        this.keybindsX = config.keybindsX;
                        this.keybindsY = config.keybindsY;
                        this.gifX = config.gifX;
                        this.gifY = config.gifY;
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.error("Не удалось загрузить координаты HUD из {}", configFile, e);
        }
    }

    public synchronized void save() {
        try {
            if (configFile.getParent() != null && !Files.exists(configFile.getParent())) {
                Files.createDirectories(configFile.getParent());
            }
            try (Writer writer = Files.newBufferedWriter(configFile)) {
                HudConfig config = new HudConfig();
                config.watermarkX = this.watermarkX;
                config.watermarkY = this.watermarkY;
                config.arrayListX = this.arrayListX;
                config.arrayListY = this.arrayListY;
                config.targetHudX = this.targetHudX;
                config.targetHudY = this.targetHudY;
                config.potionsX = this.potionsX;
                config.potionsY = this.potionsY;
                config.keybindsX = this.keybindsX;
                config.keybindsY = this.keybindsY;
                config.gifX = this.gifX;
                config.gifY = this.gifY;
                gson.toJson(config, writer);
            }
        } catch (Exception e) {
            LOGGER.error("Не удалось сохранить координаты HUD в {}", configFile, e);
        }
    }

    public int getWatermarkX(int screenWidth, int width) {
        this.watermarkWidth = width;
        if (watermarkX < 0) {
            return (screenWidth - width) / 2;
        }
        return Math.clamp(watermarkX, 0, Math.max(0, screenWidth - width));
    }

    public int getWatermarkY(int screenHeight, int height) {
        this.watermarkHeight = height;
        return Math.clamp(watermarkY, 0, Math.max(0, screenHeight - height));
    }

    public int getArrayListX(int screenWidth, int width) {
        this.arrayListWidth = width;
        if (arrayListX < 0) {
            return screenWidth - width - 8;
        }
        return Math.clamp(arrayListX, 0, Math.max(0, screenWidth - width));
    }

    public int getArrayListY(int screenHeight, int height) {
        this.arrayListHeight = height;
        return Math.clamp(arrayListY, 0, Math.max(0, screenHeight - height));
    }

    public int getTargetHudX(int screenWidth, int width) {
        this.targetHudWidth = width;
        if (targetHudX < 0) {
            return (screenWidth - width) / 2;
        }
        return Math.clamp(targetHudX, 0, Math.max(0, screenWidth - width));
    }

    public int getTargetHudY(int screenHeight, int height) {
        this.targetHudHeight = height;
        if (targetHudY < 0) {
            return screenHeight / 2 + 35;
        }
        return Math.clamp(targetHudY, 0, Math.max(0, screenHeight - height));
    }

    public int getPotionsX(int screenWidth, int width) {
        this.potionsWidth = width;
        return Math.clamp(potionsX, 0, Math.max(0, screenWidth - width));
    }

    public int getPotionsY(int screenHeight, int height) {
        this.potionsHeight = height;
        return Math.clamp(potionsY, 0, Math.max(0, screenHeight - height));
    }

    public int getKeybindsX(int screenWidth, int width) {
        this.keybindsWidth = width;
        return Math.clamp(keybindsX, 0, Math.max(0, screenWidth - width));
    }

    public int getKeybindsY(int screenHeight, int height) {
        this.keybindsHeight = height;
        return Math.clamp(keybindsY, 0, Math.max(0, screenHeight - height));
    }

    public int getGifX(int screenWidth, int width) {
        this.gifWidth = width;
        return Math.clamp(gifX, 0, Math.max(0, screenWidth - width));
    }

    public int getGifY(int screenHeight, int height) {
        this.gifHeight = height;
        return Math.clamp(gifY, 0, Math.max(0, screenHeight - height));
    }

    public boolean isMouseOverWatermark(double mouseX, double mouseY, int screenWidth, int screenHeight) {
        int x = getWatermarkX(screenWidth, watermarkWidth);
        int y = getWatermarkY(screenHeight, watermarkHeight);
        return mouseX >= x - 2 && mouseX <= x + watermarkWidth + 2 && mouseY >= y - 2 && mouseY <= y + watermarkHeight + 2;
    }

    public boolean isMouseOverArrayList(double mouseX, double mouseY, int screenWidth, int screenHeight) {
        int x = getArrayListX(screenWidth, arrayListWidth);
        int y = getArrayListY(screenHeight, arrayListHeight);
        return mouseX >= x - 2 && mouseX <= x + arrayListWidth + 2 && mouseY >= y - 2 && mouseY <= y + arrayListHeight + 2;
    }

    public boolean isMouseOverTargetHud(double mouseX, double mouseY, int screenWidth, int screenHeight) {
        int x = getTargetHudX(screenWidth, targetHudWidth);
        int y = getTargetHudY(screenHeight, targetHudHeight);
        return mouseX >= x - 2 && mouseX <= x + targetHudWidth + 2 && mouseY >= y - 2 && mouseY <= y + targetHudHeight + 2;
    }

    public boolean isMouseOverPotions(double mouseX, double mouseY, int screenWidth, int screenHeight) {
        int x = getPotionsX(screenWidth, potionsWidth);
        int y = getPotionsY(screenHeight, potionsHeight);
        return mouseX >= x - 2 && mouseX <= x + potionsWidth + 2 && mouseY >= y - 2 && mouseY <= y + potionsHeight + 2;
    }

    public boolean isMouseOverKeybinds(double mouseX, double mouseY, int screenWidth, int screenHeight) {
        int x = getKeybindsX(screenWidth, keybindsWidth);
        int y = getKeybindsY(screenHeight, keybindsHeight);
        return mouseX >= x - 2 && mouseX <= x + keybindsWidth + 2 && mouseY >= y - 2 && mouseY <= y + keybindsHeight + 2;
    }

    public boolean isMouseOverGif(double mouseX, double mouseY, int screenWidth, int screenHeight) {
        int x = getGifX(screenWidth, gifWidth);
        int y = getGifY(screenHeight, gifHeight);
        return mouseX >= x - 2 && mouseX <= x + gifWidth + 2 && mouseY >= y - 2 && mouseY <= y + gifHeight + 2;
    }

    public boolean isDragging() {
        return draggingWatermark || draggingArrayList || draggingTargetHud || draggingPotions || draggingKeybinds || draggingGif;
    }

    public boolean isDraggingWatermark() { return draggingWatermark; }
    public boolean isDraggingArrayList() { return draggingArrayList; }
    public boolean isDraggingTargetHud() { return draggingTargetHud; }
    public boolean isDraggingPotions() { return draggingPotions; }
    public boolean isDraggingKeybinds() { return draggingKeybinds; }
    public boolean isDraggingGif() { return draggingGif; }

    public boolean onMouseClicked(double mouseX, double mouseY, int button, int screenWidth, int screenHeight) {
        if (button == 0) { // ЛКМ - начало перетаскивания
            if (isMouseOverWatermark(mouseX, mouseY, screenWidth, screenHeight)) {
                int x = getWatermarkX(screenWidth, watermarkWidth);
                int y = getWatermarkY(screenHeight, watermarkHeight);
                this.draggingWatermark = true;
                this.dragOffsetX = mouseX - x;
                this.dragOffsetY = mouseY - y;
                return true;
            }

            if (isMouseOverArrayList(mouseX, mouseY, screenWidth, screenHeight)) {
                int x = getArrayListX(screenWidth, arrayListWidth);
                int y = getArrayListY(screenHeight, arrayListHeight);
                this.draggingArrayList = true;
                this.dragOffsetX = mouseX - x;
                this.dragOffsetY = mouseY - y;
                return true;
            }

            if (isMouseOverTargetHud(mouseX, mouseY, screenWidth, screenHeight)) {
                int x = getTargetHudX(screenWidth, targetHudWidth);
                int y = getTargetHudY(screenHeight, targetHudHeight);
                this.draggingTargetHud = true;
                this.dragOffsetX = mouseX - x;
                this.dragOffsetY = mouseY - y;
                return true;
            }

            if (isMouseOverPotions(mouseX, mouseY, screenWidth, screenHeight)) {
                int x = getPotionsX(screenWidth, potionsWidth);
                int y = getPotionsY(screenHeight, potionsHeight);
                this.draggingPotions = true;
                this.dragOffsetX = mouseX - x;
                this.dragOffsetY = mouseY - y;
                return true;
            }

            if (isMouseOverKeybinds(mouseX, mouseY, screenWidth, screenHeight)) {
                int x = getKeybindsX(screenWidth, keybindsWidth);
                int y = getKeybindsY(screenHeight, keybindsHeight);
                this.draggingKeybinds = true;
                this.dragOffsetX = mouseX - x;
                this.dragOffsetY = mouseY - y;
                return true;
            }

            if (isMouseOverGif(mouseX, mouseY, screenWidth, screenHeight)) {
                int x = getGifX(screenWidth, gifWidth);
                int y = getGifY(screenHeight, gifHeight);
                this.draggingGif = true;
                this.dragOffsetX = mouseX - x;
                this.dragOffsetY = mouseY - y;
                return true;
            }
        } else if (button == 1) { // ПКМ - сброс позиции по умолчанию
            if (isMouseOverWatermark(mouseX, mouseY, screenWidth, screenHeight)) {
                this.watermarkX = -1;
                this.watermarkY = 8;
                save();
                return true;
            }

            if (isMouseOverArrayList(mouseX, mouseY, screenWidth, screenHeight)) {
                this.arrayListX = -1;
                this.arrayListY = 8;
                save();
                return true;
            }

            if (isMouseOverTargetHud(mouseX, mouseY, screenWidth, screenHeight)) {
                this.targetHudX = -1;
                this.targetHudY = -1;
                save();
                return true;
            }

            if (isMouseOverPotions(mouseX, mouseY, screenWidth, screenHeight)) {
                this.potionsX = 8;
                this.potionsY = 120;
                save();
                return true;
            }

            if (isMouseOverKeybinds(mouseX, mouseY, screenWidth, screenHeight)) {
                this.keybindsX = 8;
                this.keybindsY = 220;
                save();
                return true;
            }

            if (isMouseOverGif(mouseX, mouseY, screenWidth, screenHeight)) {
                this.gifX = 18;
                this.gifY = 220;
                save();
                return true;
            }
        }
        return false;
    }

    public boolean onMouseDragged(double mouseX, double mouseY, int screenWidth, int screenHeight) {
        if (draggingWatermark) {
            this.watermarkX = Math.clamp((int) Math.round(mouseX - dragOffsetX), 0, Math.max(0, screenWidth - watermarkWidth));
            this.watermarkY = Math.clamp((int) Math.round(mouseY - dragOffsetY), 0, Math.max(0, screenHeight - watermarkHeight));
            return true;
        }

        if (draggingArrayList) {
            this.arrayListX = Math.clamp((int) Math.round(mouseX - dragOffsetX), 0, Math.max(0, screenWidth - arrayListWidth));
            this.arrayListY = Math.clamp((int) Math.round(mouseY - dragOffsetY), 0, Math.max(0, screenHeight - arrayListHeight));
            return true;
        }

        if (draggingTargetHud) {
            this.targetHudX = Math.clamp((int) Math.round(mouseX - dragOffsetX), 0, Math.max(0, screenWidth - targetHudWidth));
            this.targetHudY = Math.clamp((int) Math.round(mouseY - dragOffsetY), 0, Math.max(0, screenHeight - targetHudHeight));
            return true;
        }

        if (draggingPotions) {
            this.potionsX = Math.clamp((int) Math.round(mouseX - dragOffsetX), 0, Math.max(0, screenWidth - potionsWidth));
            this.potionsY = Math.clamp((int) Math.round(mouseY - dragOffsetY), 0, Math.max(0, screenHeight - potionsHeight));
            return true;
        }

        if (draggingKeybinds) {
            this.keybindsX = Math.clamp((int) Math.round(mouseX - dragOffsetX), 0, Math.max(0, screenWidth - keybindsWidth));
            this.keybindsY = Math.clamp((int) Math.round(mouseY - dragOffsetY), 0, Math.max(0, screenHeight - keybindsHeight));
            return true;
        }

        if (draggingGif) {
            this.gifX = Math.clamp((int) Math.round(mouseX - dragOffsetX), 0, Math.max(0, screenWidth - gifWidth));
            this.gifY = Math.clamp((int) Math.round(mouseY - dragOffsetY), 0, Math.max(0, screenHeight - gifHeight));
            return true;
        }

        return false;
    }

    public boolean onMouseReleased(int button) {
        if (button == 0 && isDragging()) {
            this.draggingWatermark = false;
            this.draggingArrayList = false;
            this.draggingTargetHud = false;
            this.draggingPotions = false;
            this.draggingKeybinds = false;
            this.draggingGif = false;
            save();
            return true;
        }
        return false;
    }
}
