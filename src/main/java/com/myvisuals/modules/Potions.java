package com.myvisuals.modules;

import com.myvisuals.module.Module;
import com.myvisuals.module.ModuleCategory;
import com.myvisuals.setting.BooleanSetting;
import com.myvisuals.setting.ModeSetting;

public class Potions extends Module {

    private final ModeSetting theme = new ModeSetting("Тема", "Цветовая тема виджета", "Фиолетовая", "Фиолетовая", "Черная", "Белая", "Неон", "Радуга", "Изумруд", "Коралл");
    private final BooleanSetting showHeader = new BooleanSetting("Шапка", "Показывать заголовок 'Potions'", true);

    public Potions() {
        super("Potions", "Отображение активных эффектов зелий с таймером на экране", ModuleCategory.RENDER);
        addSetting(theme);
        addSetting(showHeader);
        setEnabled(true);
    }

    public ModeSetting getTheme() {
        return theme;
    }

    public BooleanSetting getShowHeader() {
        return showHeader;
    }
}
