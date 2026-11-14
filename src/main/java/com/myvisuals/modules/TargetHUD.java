package com.myvisuals.modules;

import com.myvisuals.module.Module;
import com.myvisuals.module.ModuleCategory;
import com.myvisuals.setting.BooleanSetting;
import com.myvisuals.setting.ModeSetting;

public class TargetHUD extends Module {

    private final ModeSetting theme = new ModeSetting("Тема", "Цветовая тема виджета", "Фиолетовая", "Фиолетовая", "Черная", "Белая", "Неон", "Радуга", "Изумруд", "Коралл");
    private final BooleanSetting showArmor = new BooleanSetting("Броня", "Показывать экипировку и оружие цели", true);
    private final BooleanSetting showRank = new BooleanSetting("Донат", "Показывать донат / ранг игрока", true);
    private final BooleanSetting showDistance = new BooleanSetting("Дистанция", "Показывать расстояние до цели", true);

    public TargetHUD() {
        super("TargetHUD", "Стильный виджет цели с полоской здоровья, донатом и экипировкой", ModuleCategory.RENDER);
        addSetting(theme);
        addSetting(showArmor);
        addSetting(showRank);
        addSetting(showDistance);
        setEnabled(true);
    }

    public ModeSetting getTheme() {
        return theme;
    }

    public BooleanSetting getShowArmor() {
        return showArmor;
    }

    public BooleanSetting getShowRank() {
        return showRank;
    }

    public BooleanSetting getShowDistance() {
        return showDistance;
    }
}
