package com.myvisuals.modules;

import com.myvisuals.module.Module;
import com.myvisuals.module.ModuleCategory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;

public class AutoRespawn extends Module {

    public AutoRespawn() {
        super("AutoRespawn", "Мгновенное автоматическое возрождение при смерти", ModuleCategory.PLAYER);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        if (mc.currentScreen instanceof DeathScreen || mc.player.isDead()) {
            mc.player.requestRespawn();
            mc.setScreen(null);
        }
    }
}
