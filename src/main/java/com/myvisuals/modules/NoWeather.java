package com.myvisuals.modules;

import com.myvisuals.module.Module;
import com.myvisuals.module.ModuleCategory;
import net.minecraft.client.MinecraftClient;

public class NoWeather extends Module {

    public NoWeather() {
        super("NoWeather", "Всегда ясная погода без дождя, снега и грозы", ModuleCategory.MISC);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world != null) {
            mc.world.setRainGradient(0.0f);
            mc.world.setThunderGradient(0.0f);
        }
    }
}
