package com.myvisuals.modules;

import com.myvisuals.module.Module;
import com.myvisuals.module.ModuleCategory;
import com.myvisuals.setting.BooleanSetting;
import com.myvisuals.setting.ModeSetting;
import com.myvisuals.setting.SliderSetting;

public class Watermark extends Module {

    private final SliderSetting hudHeight = new SliderSetting("HUD Height", "Высота виджета HUD", 22.0, 16.0, 32.0, 1.0);
    private final ModeSetting position = new ModeSetting("Позиция", "Расположение на экране", "Центр", "Центр", "Слева");
    private final BooleanSetting showFps = new BooleanSetting("FPS", "Показывать счетчик кадров в секунду", true);
    private final BooleanSetting showTime = new BooleanSetting("Часы", "Показывать текущее реальное время", true);
    private final ModeSetting style = new ModeSetting("Стиль", "Цветовая тема оверлея", "Фиолетовая", "Фиолетовая", "Черная", "Белая", "Неон", "Радуга", "Изумруд", "Коралл");

    public Watermark() {
        super("Watermark", "Стильный информационный виджет на экране", ModuleCategory.RENDER);
        addSetting(hudHeight);
        addSetting(position);
        addSetting(showFps);
        addSetting(showTime);
        addSetting(style);
        setEnabled(true);
    }

    public SliderSetting getHudHeight() { return hudHeight; }
    public ModeSetting getPosition() { return position; }
    public BooleanSetting getShowFps() { return showFps; }
    public BooleanSetting getShowTime() { return showTime; }
    public ModeSetting getStyle() { return style; }
}
