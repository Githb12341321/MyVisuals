package com.myvisuals.modules;

import com.myvisuals.module.Module;
import com.myvisuals.module.ModuleCategory;
import com.myvisuals.setting.BooleanSetting;
import com.myvisuals.setting.ModeSetting;

public class Keybinds extends Module {

    private final ModeSetting theme = new ModeSetting("Тема", "Цветовая тема виджета", "Фиолетовая", "Фиолетовая", "Черная", "Белая", "Неон", "Радуга", "Изумруд", "Коралл");
    private final BooleanSetting onlyActive = new BooleanSetting("Только активные", "Показывать только включенные модули", false);

    public Keybinds() {
        super("Keybinds", "Отображение назначенных горячих клавиш (биндов) на экране", ModuleCategory.RENDER);
        addSetting(theme);
        addSetting(onlyActive);
        setEnabled(true);
    }

    public ModeSetting getTheme() {
        return theme;
    }

    public BooleanSetting getOnlyActive() {
        return onlyActive;
    }
}
