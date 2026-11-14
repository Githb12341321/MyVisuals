package com.myvisuals.modules;

import com.myvisuals.gui.GifScreen;
import com.myvisuals.module.Module;
import com.myvisuals.module.ModuleCategory;
import com.myvisuals.setting.BooleanSetting;
import com.myvisuals.setting.SliderSetting;
import net.minecraft.client.MinecraftClient;

/**
 * Модуль отображения пользовательской GIF-анимации на HUD с интерактивным перетаскиванием.
 */
public class GifOverlay extends Module {

    private final SliderSetting scale = new SliderSetting("Масштаб", "Размер гифки на экране", 1.0, 0.4, 2.5, 0.1);
    private final SliderSetting opacity = new SliderSetting("Прозрачность", "Прозрачность анимации (%)", 100, 20, 100, 5);
    private final SliderSetting speed = new SliderSetting("Скорость", "Множитель скорости воспроизведения", 1.0, 0.25, 2.5, 0.25);
    private final BooleanSetting glow = new BooleanSetting("Неон", "Мягкое неоновое свечение вокруг гифки", true);
    private final BooleanSetting background = new BooleanSetting("Стеклянный фон", "Акриловая VisionOS подложка", false);

    public GifOverlay() {
        super("GifOverlay", "Отображение анимированной GIF на экране с выбором и поиском", ModuleCategory.RENDER);
        addSetting(scale);
        addSetting(opacity);
        addSetting(speed);
        addSetting(glow);
        addSetting(background);
        setEnabled(true);
    }

    public static void openScreen() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null) {
            mc.setScreen(new GifScreen(mc.currentScreen));
        }
    }

    public SliderSetting getScale() {
        return scale;
    }

    public SliderSetting getOpacity() {
        return opacity;
    }

    public SliderSetting getSpeed() {
        return speed;
    }

    public BooleanSetting getGlow() {
        return glow;
    }

    public BooleanSetting getBackground() {
        return background;
    }
}
