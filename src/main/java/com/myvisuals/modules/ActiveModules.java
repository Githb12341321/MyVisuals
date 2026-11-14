package com.myvisuals.modules;

import com.myvisuals.module.Module;
import com.myvisuals.module.ModuleCategory;
import com.myvisuals.setting.BooleanSetting;
import com.myvisuals.setting.ModeSetting;
import com.myvisuals.setting.SliderSetting;

public class ActiveModules extends Module {

    private final SliderSetting hudHeight = new SliderSetting("HUD Height", "Высота элементов списка", 18.0, 14.0, 26.0, 1.0);
    private final ModeSetting colorMode = new ModeSetting("Цвет", "Цветовая схема", "Фиолетовая", "Фиолетовая", "Черная", "Белая", "Неон", "Радуга", "Изумруд", "Коралл");
    private final BooleanSetting showCategory = new BooleanSetting("Категория", "Показывать категорию модуля", false);

    public ActiveModules() {
        super("ArrayList", "Отображает список включенных модулей в углу экрана", ModuleCategory.RENDER);
        addSetting(hudHeight);
        addSetting(colorMode);
        addSetting(showCategory);
        setEnabled(true);
    }

    public SliderSetting getHudHeight() { return hudHeight; }
    public ModeSetting getColorMode() { return colorMode; }
    public BooleanSetting getShowCategory() { return showCategory; }
}
