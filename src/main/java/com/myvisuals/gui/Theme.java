package com.myvisuals.gui;

import java.awt.Color;

public enum Theme {
    PURPLE("Фиолетовая", 0xFF7C4DFF, 0xFF9965FF, 0xF010111A, 0x356C47FF, 0xFFFFFFFF, 0xFF6C47FF, 0x551C1D2A, 0x1AFFFFFF),
    BLACK("Черная", 0xFFE2E8F0, 0xFFA0AEC0, 0xF608080C, 0x22FFFFFF, 0xFFFFFFFF, 0xFFE2E8F0, 0x5016161E, 0x15FFFFFF),
    WHITE("Белая", 0xFF2563EB, 0xFF3B82F6, 0xF6F3F5FA, 0x5094A3B8, 0xFF0F172A, 0xFF3B82F6, 0x60E2E8F0, 0x18000000),
    CYAN("Неон", 0xFF00E5FF, 0xFF00B0FF, 0xF008101C, 0x4000E5FF, 0xFFFFFFFF, 0xFF00E5FF, 0x500C1C2C, 0x1A00E5FF),
    RAINBOW("Радуга", 0xFF00E5FF, 0xFFFF5252, 0xF00D0F18, 0x30FFFFFF, 0xFFFFFFFF, 0xFF00E5FF, 0x501E1C28, 0x1AFFFFFF),
    EMERALD("Изумруд", 0xFF00E676, 0xFF00C853, 0xF008140D, 0x4000E676, 0xFFFFFFFF, 0xFF00E676, 0x500C2214, 0x1A00E676),
    CORAL("Коралл", 0xFFFF5252, 0xFFFF1744, 0xF0160A0C, 0x40FF5252, 0xFFFFFFFF, 0xFFFF5252, 0x50281215, 0x1AFF5252);

    private final String displayName;
    private final int accent;
    private final int accentSecondary;
    private final int cardBg;
    private final int cardBorder;
    private final int text;
    private final int barFill;
    private final int pillBg;
    private final int divider;

    Theme(String displayName, int accent, int accentSecondary, int cardBg, int cardBorder, int text, int barFill, int pillBg, int divider) {
        this.displayName = displayName;
        this.accent = accent;
        this.accentSecondary = accentSecondary;
        this.cardBg = cardBg;
        this.cardBorder = cardBorder;
        this.text = text;
        this.barFill = barFill;
        this.pillBg = pillBg;
        this.divider = divider;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getAccent(long time) {
        if (this == RAINBOW) {
            float hue = (time % 4000L) / 4000.0f;
            return Color.HSBtoRGB(hue, 0.75f, 1.0f);
        }
        return accent;
    }

    public int getAccentSecondary(long time) {
        if (this == RAINBOW) {
            float hue = ((time + 800L) % 4000L) / 4000.0f;
            return Color.HSBtoRGB(hue, 0.75f, 1.0f);
        }
        return accentSecondary;
    }

    public int getCardBg() {
        return cardBg;
    }

    public int getCardBorder(long time) {
        if (this == RAINBOW) {
            float hue = (time % 4000L) / 4000.0f;
            int rgb = Color.HSBtoRGB(hue, 0.75f, 1.0f) & 0x00FFFFFF;
            return 0x50000000 | rgb;
        }
        return cardBorder;
    }

    public int getText() {
        return text;
    }

    public int getTextDim() {
        return isLight() ? 0xFF64748B : 0xFF6C6E82;
    }

    public int getBarFill(long time) {
        if (this == RAINBOW) {
            float hue = (time % 3000L) / 3000.0f;
            return Color.HSBtoRGB(hue, 0.8f, 1.0f);
        }
        return barFill;
    }

    public int getPillBg() {
        return pillBg;
    }

    public int getDivider() {
        return divider;
    }

    public boolean isLight() {
        return this == WHITE;
    }

    public static Theme fromName(String name) {
        if (name == null) return PURPLE;
        for (Theme t : values()) {
            if (t.displayName.equalsIgnoreCase(name) || t.name().equalsIgnoreCase(name)) {
                return t;
            }
        }
        return PURPLE;
    }
}
