package com.myvisuals.modules;

import com.myvisuals.mixin.MinecraftClientAccessor;
import com.myvisuals.module.Module;
import com.myvisuals.module.ModuleCategory;
import com.myvisuals.setting.BooleanSetting;
import com.myvisuals.setting.ModeSetting;
import com.myvisuals.setting.SliderSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;

public class TapeMouse extends Module {

    private final ModeSetting mode = new ModeSetting("Режим", "Условие срабатывания клика", "Только мобы", "Только мобы", "Всегда (PVE)", "Зажатие ЛКМ");
    private final SliderSetting cps = new SliderSetting("CPS", "Скорость кликов в секунду", 10.0, 1.0, 20.0, 1.0);
    private final BooleanSetting cooldownMode = new BooleanSetting("По кулдауну", "Бить только при 100% зарядке оружия (максимальный урон)", false);

    private long lastClickTime = 0;

    public TapeMouse() {
        super("TapeMouse", "Автоматическая атака мобов (PVE) с блокировкой ударов по игрокам", ModuleCategory.PVE);
        addSetting(mode);
        addSetting(cps);
        addSetting(cooldownMode);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;

        Entity target = getTarget(mc);

        // 1. АБСОЛЮТНАЯ ЗАЩИТА: Если в прицеле игрок — НИКОГДА не атакуем!
        if (target != null && isPlayer(target)) {
            return;
        }

        // 2. Проверка режима работы
        switch (mode.getValue()) {
            case "Только мобы" -> {
                // Атакуем только если в прицеле живой моб (не игрок)
                if (!isMob(target)) {
                    return;
                }
            }
            case "Зажатие ЛКМ" -> {
                // Работает только при физическом удержании ЛКМ
                if (!mc.options.attackKey.isPressed()) {
                    return;
                }
            }
            case "Всегда (PVE)" -> {
                // Кликает непрерывно (для AFK-ферм мобов), проверка игрока уже выполнена выше
            }
        }

        // 3. Проверка кулдауна оружия или скорости CPS
        if (cooldownMode.getValue()) {
            if (mc.player.getAttackCooldownProgress(0.0f) < 1.0f) {
                return;
            }
        } else {
            long now = System.currentTimeMillis();
            long delay = (long) (1000.0 / cps.getValue());
            if (now - lastClickTime < delay) {
                return;
            }
        }

        lastClickTime = System.currentTimeMillis();

        // 4. Выполнение удара по мобу или клика
        try {
            if (target != null && isMob(target)) {
                if (mc.interactionManager != null) {
                    mc.interactionManager.attackEntity(mc.player, target);
                    mc.player.swingHand(Hand.MAIN_HAND);
                }
            } else {
                ((MinecraftClientAccessor) mc).invokeDoAttack();
            }
        } catch (Throwable t) {
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }

    private Entity getTarget(MinecraftClient mc) {
        if (mc.targetedEntity != null) {
            return mc.targetedEntity;
        }
        if (mc.crosshairTarget instanceof EntityHitResult ehr) {
            return ehr.getEntity();
        }
        return null;
    }

    private boolean isPlayer(Entity entity) {
        return entity instanceof PlayerEntity;
    }

    private boolean isMob(Entity entity) {
        if (entity instanceof LivingEntity living) {
            if (entity instanceof PlayerEntity || entity instanceof ArmorStandEntity) {
                return false;
            }
            return living.isAlive() && living.getHealth() > 0.0f;
        }
        return false;
    }

    public ModeSetting getMode() {
        return mode;
    }

    public SliderSetting getCps() {
        return cps;
    }

    public BooleanSetting getCooldownMode() {
        return cooldownMode;
    }
}
