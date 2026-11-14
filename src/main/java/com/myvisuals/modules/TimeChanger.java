package com.myvisuals.modules;

import com.myvisuals.module.Module;
import com.myvisuals.module.ModuleCategory;
import com.myvisuals.setting.ModeSetting;
import com.myvisuals.setting.SliderSetting;
import net.minecraft.client.MinecraftClient;

public class TimeChanger extends Module {

    private final ModeSetting mode = new ModeSetting("Режим", "Выбор времени суток", "День", "День", "Закат", "Ночь", "Кастом");
    private final SliderSetting customTime = new SliderSetting("Время", "Пользовательское время мира", 6000.0, 0.0, 24000.0, 500.0);

    public TimeChanger() {
        super("TimeChanger", "Визуальное изменение времени суток в мире", ModuleCategory.MISC);
        addSetting(mode);
        addSetting(customTime);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return;

        long time = switch (mode.getValue()) {
            case "День" -> 6000L;
            case "Закат" -> 12000L;
            case "Ночь" -> 18000L;
            default -> customTime.getValue().longValue();
        };

        mc.world.setTime(mc.world.getTime(), time, false);
    }

    public ModeSetting getMode() {
        return mode;
    }

    public SliderSetting getCustomTime() {
        return customTime;
    }
}
