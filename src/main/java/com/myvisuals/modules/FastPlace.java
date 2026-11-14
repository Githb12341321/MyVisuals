package com.myvisuals.modules;

import com.myvisuals.mixin.MinecraftClientAccessor;
import com.myvisuals.module.Module;
import com.myvisuals.module.ModuleCategory;
import com.myvisuals.setting.SliderSetting;
import net.minecraft.client.MinecraftClient;

public class FastPlace extends Module {

    private final SliderSetting delay = new SliderSetting("Задержка", "Задержка установки блоков в тиках", 0.0, 0.0, 3.0, 1.0);

    public FastPlace() {
        super("FastPlace", "Мгновенное строительство блоков и бросок предметов без задержки", ModuleCategory.PVE);
        addSetting(delay);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        try {
            ((MinecraftClientAccessor) mc).setItemUseCooldown(delay.getValue().intValue());
        } catch (Throwable ignored) {}
    }

    public SliderSetting getDelay() {
        return delay;
    }
}
