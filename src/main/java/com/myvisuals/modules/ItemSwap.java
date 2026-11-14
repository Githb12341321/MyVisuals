package com.myvisuals.modules;

import com.myvisuals.module.Module;
import com.myvisuals.module.ModuleCategory;
import com.myvisuals.setting.ModeSetting;
import com.myvisuals.setting.SliderSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PlayerHeadItem;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

public class ItemSwap extends Module {

    private final SliderSetting delayTicks = new SliderSetting("Задержка", "Время открытия инвентаря в тиках", 2.0, 1.0, 3.0, 1.0);
    private final ModeSetting mode = new ModeSetting("Режим", "Алгоритм замены предметов", "Сфера-Тотем", "Сфера-Тотем", "Тотем-Тотем", "Сфера-Сфера");
    private final ModeSetting preference = new ModeSetting("Предпочтение", "Приоритетная сфера или талисман FunTime", "Любая",
            "Любая",
            "Крушитель",
            "Каратель",
            "Сфера Ареса",
            "Сфера Бестии",
            "Сфера Хаоса",
            "Сфера Икара",
            "Сфера Гидры",
            "Сфера Эрида",
            "Сфера Сатиры",
            "Талисман Мрака",
            "Талисман Вихря",
            "Талисман Тирана",
            "Талисман Ярости",
            "Талисман Раздора",
            "Талисман Демона",
            "Только Сферы",
            "Только Талисманы"
    );

    private boolean isSwapping = false;
    private boolean swapped = false;
    private int ticksRemaining = 0;

    public ItemSwap() {
        super("ItemSwap", "Быстрый свап тотема, сфер и талисманов FunTime в левую руку на 1-3 тика", ModuleCategory.PVE);
        addSetting(delayTicks);
        addSetting(mode);
        addSetting(preference);
    }

    @Override
    protected void onEnable() {
        triggerSwap();
    }

    public void triggerSwap() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.interactionManager == null) {
            this.setEnabled(false);
            return;
        }

        if (this.isSwapping) return;

        // 1. Открытие инвентаря для безопасного обхода античита FunTime
        mc.setScreen(new InventoryScreen(mc.player));
        this.isSwapping = true;
        this.swapped = false;
        this.ticksRemaining = Math.max(1, delayTicks.getValue().intValue());
    }

    @Override
    public void onTick() {
        if (!isSwapping) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.interactionManager == null) {
            this.isSwapping = false;
            this.setEnabled(false);
            return;
        }

        ticksRemaining--;

        // Выполняем замену перед закрытием инвентаря
        if (!swapped && (ticksRemaining <= 1 || ticksRemaining <= 0)) {
            executeSwap(mc);
            swapped = true;
        }

        // По истечении тиков закрываем инвентарь и выключаем модуль
        if (ticksRemaining <= 0) {
            mc.player.closeHandledScreen();
            mc.setScreen(null);
            this.isSwapping = false;
            this.setEnabled(false);
        }
    }

    private void executeSwap(MinecraftClient mc) {
        ItemStack offhandStack = mc.player.getOffHandStack();
        boolean wantTotem;

        switch (mode.getValue()) {
            case "Тотем-Тотем" -> wantTotem = true;
            case "Сфера-Сфера" -> wantTotem = false;
            default -> { // "Сфера-Тотем"
                // Если сейчас в левой руке сфера или талисман FunTime, берем тотем; иначе сферу
                wantTotem = isFunTimeSphereOrTalisman(offhandStack);
            }
        }

        int targetSlot = findSlot(mc, wantTotem);
        if (targetSlot != -1) {
            int syncId = mc.player.currentScreenHandler.syncId;

            // Замена через подбор и помещение в слот левой руки (слот 45)
            mc.interactionManager.clickSlot(syncId, targetSlot, 0, SlotActionType.PICKUP, mc.player);
            mc.interactionManager.clickSlot(syncId, PlayerScreenHandler.OFFHAND_ID, 0, SlotActionType.PICKUP, mc.player);
            mc.interactionManager.clickSlot(syncId, targetSlot, 0, SlotActionType.PICKUP, mc.player);
        }
    }

    private int findSlot(MinecraftClient mc, boolean findTotem) {
        // Поиск тотема бессмертия
        if (findTotem) {
            for (int i = 9; i <= 44; i++) {
                ItemStack stack = mc.player.playerScreenHandler.getSlot(i).getStack();
                if (!stack.isEmpty() && stack.isOf(Items.TOTEM_OF_UNDYING)) {
                    return i;
                }
            }
            return -1;
        }

        String pref = preference.getValue();

        // 1. Поиск предмета с учетом предпочтения игрока
        if (!pref.equals("Любая")) {
            for (int i = 9; i <= 44; i++) {
                ItemStack stack = mc.player.playerScreenHandler.getSlot(i).getStack();
                if (matchesPreference(stack, pref)) {
                    return i;
                }
            }
        }

        // 2. Если конкретный не найден или выбрана "Любая" — берем любую сферу/талисман FunTime
        for (int i = 9; i <= 44; i++) {
            ItemStack stack = mc.player.playerScreenHandler.getSlot(i).getStack();
            if (isFunTimeSphereOrTalisman(stack)) {
                return i;
            }
        }

        return -1;
    }

    public static boolean matchesPreference(ItemStack stack, String pref) {
        if (stack.isEmpty()) return false;
        String name = stack.getName().getString().toLowerCase();

        return switch (pref) {
            case "Крушитель" -> name.contains("крушител");
            case "Каратель" -> name.contains("карател");
            case "Сфера Ареса" -> name.contains("арес");
            case "Сфера Бестии" -> name.contains("бести");
            case "Сфера Хаоса" -> name.contains("хаос");
            case "Сфера Икара" -> name.contains("икар");
            case "Сфера Гидры" -> name.contains("гидр");
            case "Сфера Эрида" -> name.contains("эрид");
            case "Сфера Сатиры" -> name.contains("сатир");
            case "Талисман Мрака" -> name.contains("мрак");
            case "Талисман Вихря" -> name.contains("вихр");
            case "Талисман Тирана" -> name.contains("тиран");
            case "Талисман Ярости" -> name.contains("ярост");
            case "Талисман Раздора" -> name.contains("раздор");
            case "Талисман Демона" -> name.contains("демон");
            case "Только Сферы" -> isFunTimeSphere(stack);
            case "Только Талисманы" -> isFunTimeTalisman(stack);
            default -> isFunTimeSphereOrTalisman(stack);
        };
    }

    /**
     * Актуальные сферы FunTime: Крушитель, Каратель, Сфера Эрида, Икара, Гидры, Ареса, Бестии, Хаоса, Сатиры.
     */
    public static boolean isFunTimeSphere(ItemStack stack) {
        if (stack.isEmpty()) return false;
        String name = stack.getName().getString().toLowerCase();
        return name.contains("крушител") || name.contains("карател")
                || name.contains("эрид") || name.contains("икар")
                || name.contains("гидр") || name.contains("арес")
                || name.contains("бести") || name.contains("хаос")
                || name.contains("сатир") || name.contains("сфер");
    }

    /**
     * Актуальные талисманы FunTime: Мрака, Вихря, Тирана, Ярости, Раздора, Демона.
     */
    public static boolean isFunTimeTalisman(ItemStack stack) {
        if (stack.isEmpty()) return false;
        String name = stack.getName().getString().toLowerCase();
        return name.contains("мрак") || name.contains("вихр")
                || name.contains("тиран") || name.contains("ярост")
                || name.contains("раздор") || name.contains("демон")
                || name.contains("талисман");
    }

    /**
     * Проверка на любую сферу или талисман FunTime (включая головы игроков со скинами).
     */
    public static boolean isFunTimeSphereOrTalisman(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (isFunTimeSphere(stack) || isFunTimeTalisman(stack)) {
            return true;
        }
        return stack.getItem() instanceof PlayerHeadItem || stack.isOf(Items.PLAYER_HEAD);
    }

    public SliderSetting getDelayTicks() {
        return delayTicks;
    }

    public ModeSetting getMode() {
        return mode;
    }

    public ModeSetting getPreference() {
        return preference;
    }
}
