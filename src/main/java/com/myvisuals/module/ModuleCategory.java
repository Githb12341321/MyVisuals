package com.myvisuals.module;

public enum ModuleCategory {
    PVE("PVE", "§c", "✦"),
    MOVEMENT("Движение", "§b", "⚡"),
    RENDER("Рендер", "§d", "❖"),
    PLAYER("Игрок", "§6", "●"),
    MISC("Разное", "§f", "◈");

    private final String displayName;
    private final String colorCode;
    private final String icon;

    ModuleCategory(String displayName, String colorCode, String icon) {
        this.displayName = displayName;
        this.colorCode = colorCode;
        this.icon = icon;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getColorCode() {
        return colorCode;
    }

    public String getIcon() {
        return icon;
    }
}
