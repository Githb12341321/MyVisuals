package com.myvisuals.gui;

import com.myvisuals.module.Module;
import com.myvisuals.module.ModuleManager;
import com.myvisuals.modules.*;
import com.myvisuals.gif.GifAnimation;
import com.myvisuals.gif.GifManager;
import com.myvisuals.render.Render2D;
import com.myvisuals.waypoint.Waypoint;
import com.myvisuals.waypoint.WaypointManager;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Внутриигровой оверлей в стиле Glassmorphism (VisionOS).
 * Включает TargetHUD, Potions, Keybinds, Watermark, ArrayList и Waypoints.
 * Поддерживает цветовые темы (Фиолетовая, Черная, Белая, Неон, Радуга, Изумруд, Коралл)
 * и интерактивное перетаскивание при открытом чате.
 */
public class HudOverlay {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    private static LivingEntity lastTarget = null;
    private static long lastTargetTime = 0;
    private static float animatedHealth = 20.0f;

    // Кэш для Watermark
    private static String cachedSubInfo = "";
    private static int cachedSubWidth = 0;
    private static long lastWatermarkUpdate = 0;

    // Кэш для ArrayList
    public record ArrayListItem(Module mod, String title, String cat, int titleW, int catW, int itemW) {}
    private static List<ArrayListItem> cachedArrayList = Collections.emptyList();
    private static long lastArrayListUpdate = 0;
    private static int lastArrayListHash = 0;
    private static int cachedMaxItemW = 0;

    // Кэш для TargetHUD доната
    private static LivingEntity lastTargetRankEntity = null;
    private static String cachedDonateRank = "Игрок";
    private static long lastRankCheckTime = 0;

    // Кэш для Keybinds
    public record KeybindEntry(String name, String keyStr, boolean enabled, int keyWidth) {}
    private static List<KeybindEntry> cachedKeybindEntries = Collections.emptyList();
    private static long lastKeybindsUpdate = 0;
    private static int lastKeybindsHash = 0;

    public static void init() {
        HudPositionManager.getInstance().load();
        WaypointManager.getInstance().load();
        HudRenderCallback.EVENT.register(HudOverlay::onHudRender);
    }

    private static void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options.hudHidden || client.currentScreen instanceof MenuScreen) {
            return;
        }

        CustomFont.init();
        long time = System.currentTimeMillis();

        boolean isChatOpen = client.currentScreen instanceof ChatScreen;
        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        // Непрерывное обновление перетаскивания при открытом чате
        if (isChatOpen) {
            double mouseX = getMouseX(client, screenWidth);
            double mouseY = getMouseY(client, screenHeight);
            boolean lmbPressed = GLFW.glfwGetMouseButton(client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;

            if (HudPositionManager.getInstance().isDragging()) {
                if (!lmbPressed) {
                    HudPositionManager.getInstance().onMouseReleased(0);
                } else {
                    HudPositionManager.getInstance().onMouseDragged(mouseX, mouseY, screenWidth, screenHeight);
                }
            }
        }

        // 1. Watermark
        renderWatermark(context, client, time, isChatOpen);

        // 2. Список активных модулей (ArrayList)
        renderArrayList(context, client, time, isChatOpen);

        // 3. Виджет текущей цели (TargetHUD)
        renderTargetHud(context, client, time, isChatOpen);

        // 4. Активные эффекты зелий (Potions)
        renderPotions(context, client, time, isChatOpen);

        // 5. Назначенные клавиши (Keybinds)
        renderKeybinds(context, client, time, isChatOpen);

        // 6. Путевые точки (Waypoints)
        renderWaypoints(context, client, time);

        // 7. Пользовательская GIF-анимация (GifOverlay)
        renderGifOverlay(context, client, time, isChatOpen);
    }

    private static void renderWatermark(DrawContext context, MinecraftClient client, long time, boolean isChatOpen) {
        Watermark wmMod = (Watermark) ModuleManager.getInstance().getModule("Watermark");
        if (wmMod != null && !wmMod.isEnabled()) {
            return;
        }

        Theme theme = Theme.fromName(wmMod != null ? wmMod.getStyle().getValue() : "Фиолетовая");

        int height = wmMod != null ? wmMod.getHudHeight().getValue().intValue() : 22;
        int radius = height / 2;

        if (time - lastWatermarkUpdate > 250 || cachedSubInfo.isEmpty()) {
            StringBuilder sb = new StringBuilder();

            // Сервер FunTime
            String server = "FunTime";
            if (client.getCurrentServerEntry() != null) {
                String addr = client.getCurrentServerEntry().address.toLowerCase();
                if (addr.contains("funtime") || addr.contains("ft")) {
                    server = "FunTime";
                } else {
                    server = client.getCurrentServerEntry().name;
                }
            }
            sb.append("§b").append(server);

            // Пинг игрока
            int ping = 0;
            if (client.player != null && client.getNetworkHandler() != null) {
                PlayerListEntry myEntry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
                if (myEntry != null) {
                    ping = myEntry.getLatency();
                }
            }
            if (ping > 0) {
                sb.append(" §8| §f").append(ping).append("ms");
            }

            if (wmMod != null) {
                if (wmMod.getShowFps().getValue()) {
                    sb.append(" §8| §f").append(client.getCurrentFps()).append(" §7FPS");
                }
                if (wmMod.getShowTime().getValue()) {
                    sb.append(" §8| §b⏱ §f").append(LocalTime.now().format(TIME_FORMATTER));
                }
            } else {
                sb.append(" §8| §f").append(client.getCurrentFps()).append(" §7FPS");
            }

            cachedSubInfo = sb.toString();
            cachedSubWidth = CustomFont.SMALL.getStringWidth(cachedSubInfo);
            lastWatermarkUpdate = time;
        }

        String subInfo = cachedSubInfo;
        int subWidth = cachedSubWidth;

        int accentColor = theme.getAccent(time);
        int iconW = CustomFont.BOLD.getStringWidth("✦");
        int nameW = CustomFont.REGULAR.getStringWidth("My Visuals");
        int brandW = iconW + 4 + nameW;

        int subWidth = CustomFont.SMALL.getStringWidth(subInfo);
        int sidePadding = Math.max(8, radius);
        int width = sidePadding + brandW + 4 + 1 + 5 + subWidth + sidePadding;

        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        int x = HudPositionManager.getInstance().getWatermarkX(screenWidth, width);
        int y = HudPositionManager.getInstance().getWatermarkY(screenHeight, height);

        // Подложка стекла
        ReGlassBridge.renderPill(context, x, y, width, height, radius);
        GlassRenderer.drawRoundedRect(context, x, y, width, height, radius, theme.getCardBg());
        GlassRenderer.drawRoundedOutline(context, x, y, width, height, radius, theme.getCardBorder(time), 0x10FFFFFF);

        // Иконка + название My Visuals
        int contentX = x + sidePadding;
        int textY = y + (height - CustomFont.REGULAR.getFontHeight()) / 2;

        CustomFont.BOLD.drawString(context, "✦", contentX, textY, accentColor);
        CustomFont.REGULAR.drawString(context, "My Visuals", contentX + iconW + 4, textY, theme.getText());

        // Разделитель
        int sepX = contentX + brandW + 4;
        context.fill(sepX, y + 3, sepX + 1, y + height - 3, theme.getDivider());

        // Дополнительная информация
        int subY = y + (height - CustomFont.SMALL.getFontHeight()) / 2;
        CustomFont.SMALL.drawString(context, subInfo, sepX + 5, subY, theme.isLight() ? 0xFF475569 : 0xFFCBD5E1);

        // Интерактивный контур в чате
        if (isChatOpen) {
            renderDraggableOutline(context, client, x, y, width, height, radius, "✦ Watermark", screenWidth, screenHeight,
                    HudPositionManager.getInstance().isMouseOverWatermark(getMouseX(client, screenWidth), getMouseY(client, screenHeight), screenWidth, screenHeight),
                    HudPositionManager.getInstance().isDraggingWatermark());
        }
    }

    private static void renderArrayList(DrawContext context, MinecraftClient client, long time, boolean isChatOpen) {
        ActiveModules activeModulesMod = (ActiveModules) ModuleManager.getInstance().getModule("ActiveModules");
        if (activeModulesMod == null) {
            activeModulesMod = (ActiveModules) ModuleManager.getInstance().getModule("ArrayList");
        }
        if (activeModulesMod == null || !activeModulesMod.isEnabled()) {
            return;
        }

        Theme theme = Theme.fromName(activeModulesMod.getColorMode().getValue());
        boolean showCat = activeModulesMod.getShowCategory().getValue();

        List<Module> allModules = ModuleManager.getInstance().getModules();
        int currentHash = showCat ? 1 : 0;
        for (int i = 0; i < allModules.size(); i++) {
            Module m = allModules.get(i);
            if (m.isEnabled()) {
                currentHash = 31 * currentHash + m.getName().hashCode();
            }
        }

        if (currentHash != lastArrayListHash || time - lastArrayListUpdate > 300 || cachedArrayList.isEmpty()) {
            lastArrayListHash = currentHash;
            lastArrayListUpdate = time;

            List<Module> active = new ArrayList<>();
            for (Module m : allModules) {
                if (m.isEnabled()
                        && !m.getName().equalsIgnoreCase("ArrayList")
                        && !m.getName().equalsIgnoreCase("ActiveModules")
                        && !m.getName().equalsIgnoreCase("Watermark")
                        && !m.getName().equalsIgnoreCase("TargetHUD")
                        && !m.getName().equalsIgnoreCase("Potions")
                        && !m.getName().equalsIgnoreCase("Keybinds")) {
                    active.add(m);
                }
            }

            active.sort((m1, m2) -> Integer.compare(CustomFont.REGULAR.getStringWidth(m2.getName()), CustomFont.REGULAR.getStringWidth(m1.getName())));

            List<ArrayListItem> items = new ArrayList<>(active.size());
            int maxW = 0;
            for (Module mod : active) {
                String title = mod.getName();
                String cat = showCat ? " [" + mod.getCategory().getDisplayName() + "]" : "";
                int titleW = CustomFont.REGULAR.getStringWidth(title);
                int catW = showCat ? CustomFont.SMALL.getStringWidth(cat) : 0;
                int itemW = titleW + catW + 20;
                if (itemW > maxW) maxW = itemW;
                items.add(new ArrayListItem(mod, title, cat, titleW, catW, itemW));
            }
            cachedArrayList = items;
            cachedMaxItemW = maxW;
        }

        if (cachedArrayList.isEmpty()) return;

        int itemH = activeModulesMod.getHudHeight().getValue().intValue();
        int radius = itemH / 2;
        int textY = (itemH - CustomFont.REGULAR.getFontHeight()) / 2;

        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        int maxItemW = cachedMaxItemW;
        int totalH = cachedArrayList.size() * (itemH + 3);
        int alX = HudPositionManager.getInstance().getArrayListX(screenWidth, maxItemW);
        int alY = HudPositionManager.getInstance().getArrayListY(screenHeight, totalH);

        for (int i = 0; i < cachedArrayList.size(); i++) {
            ArrayListItem item = cachedArrayList.get(i);
            int itemW = item.itemW();

            int x = alX + (maxItemW - itemW);
            int y = alY + i * (itemH + 3);

            int itemColor = theme.getAccent(time + i * 200L);

            // ReGlass подложка
            ReGlassBridge.renderPill(context, x, y, itemW, itemH, radius);
            GlassRenderer.drawRoundedRect(context, x, y, itemW, itemH, radius, theme.getCardBg());
            GlassRenderer.drawRoundedOutline(context, x, y, itemW, itemH, radius, theme.getCardBorder(time), 0x0EFFFFFF);

            // Название модуля
            CustomFont.REGULAR.drawString(context, item.title(), x + 7, y + textY, theme.isLight() ? 0xFF0F172A : itemColor);
            if (showCat && !item.cat().isEmpty()) {
                int catY = y + (itemH - CustomFont.SMALL.getFontHeight()) / 2;
                CustomFont.SMALL.drawString(context, item.cat(), x + 7 + item.titleW(), catY, theme.getTextDim());
            }

            // Точка активности справа
            CustomFont.BOLD.drawString(context, "●", x + itemW - 9, y + textY, itemColor);
        }

        // Интерактивный контур в чате
        if (isChatOpen) {
            renderDraggableOutline(context, client, alX, alY, maxItemW, totalH, 8, "❖ ArrayList", screenWidth, screenHeight,
                    HudPositionManager.getInstance().isMouseOverArrayList(getMouseX(client, screenWidth), getMouseY(client, screenHeight), screenWidth, screenHeight),
                    HudPositionManager.getInstance().isDraggingArrayList());
        }
    }

    private static void renderTargetHud(DrawContext context, MinecraftClient client, long time, boolean isChatOpen) {
        TargetHUD targetHudMod = (TargetHUD) ModuleManager.getInstance().getModule("TargetHUD");
        if (targetHudMod == null || !targetHudMod.isEnabled()) {
            return;
        }

        // Определение активной цели
        LivingEntity target = null;
        if (client.targetedEntity instanceof LivingEntity living && living.isAlive()) {
            target = living;
            lastTarget = living;
            lastTargetTime = System.currentTimeMillis();
        } else if (lastTarget != null && System.currentTimeMillis() - lastTargetTime < 3500 && lastTarget.isAlive()) {
            target = lastTarget;
        }

        // Если цели нет и чат не открыт, скрываем
        if (target == null && !isChatOpen) {
            return;
        }

        Theme theme = Theme.fromName(targetHudMod.getTheme().getValue());

        String name;
        float health;
        float maxHealth;
        String donateRank;

        if (target != null) {
            name = target.getName().getString();
            health = target.getHealth();
            maxHealth = target.getMaxHealth();
            if (target != lastTargetRankEntity || time - lastRankCheckTime > 1200) {
                cachedDonateRank = extractDonateRank(client, target);
                lastTargetRankEntity = target;
                lastRankCheckTime = time;
            }
            donateRank = cachedDonateRank;
        } else {
            // Тестовые данные как на скриншоте 1
            name = "cuttthroatik";
            health = 19.0f;
            maxHealth = 20.0f;
            donateRank = "Герцог";
        }

        // Плавная интерполяция здоровья
        animatedHealth = animatedHealth + (health - animatedHealth) * 0.18f;
        animatedHealth = Math.clamp(animatedHealth, 0.0f, maxHealth);

        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        int width = 165;
        int height = 48;
        int radius = 10;

        int x = HudPositionManager.getInstance().getTargetHudX(screenWidth, width);
        int y = HudPositionManager.getInstance().getTargetHudY(screenHeight, height);

        // 1. Основная карточка TargetHUD
        ReGlassBridge.renderCard(context, x, y, width, height, radius, false, true);
        GlassRenderer.drawRoundedRect(context, x, y, width, height, radius, theme.getCardBg());
        GlassRenderer.drawRoundedOutline(context, x, y, width, height, radius, theme.getCardBorder(time), 0x10FFFFFF);

        // 2. Голова цели (слева)
        int avSize = 24;
        int avX = x + 8;
        int avY = y + 8;
        int avRadius = 6;

        GlassRenderer.drawRoundedRect(context, avX, avY, avSize, avSize, avRadius, theme.getPillBg());
        GlassRenderer.drawRoundedOutline(context, avX, avY, avSize, avSize, avRadius, theme.getCardBorder(time), 0x0AFFFFFF);

        if (target instanceof AbstractClientPlayerEntity playerTarget) {
            PlayerSkinDrawer.draw(context, playerTarget.getSkin(), avX + 2, avY + 2, 20);
        } else if (client.player != null) {
            PlayerSkinDrawer.draw(context, client.player.getSkin(), avX + 2, avY + 2, 20);
        } else {
            CustomFont.BOLD.drawCenteredString(context, "C", avX + avSize / 2.0f, avY + 5, theme.getAccent(time));
        }

        // 3. Никнейм цели (по центру сверху)
        int nameX = avX + avSize + 6;
        int maxNameW = 75;
        String displayNick = name;
        if (CustomFont.BOLD.getStringWidth(displayNick) > maxNameW) {
            displayNick = displayNick.substring(0, Math.min(displayNick.length(), 9)) + "..";
        }
        CustomFont.BOLD.drawString(context, displayNick, nameX, y + 8, theme.getText());

        // Дистанция и пинг цели (под никнеймом)
        if (targetHudMod.getShowDistance().getValue()) {
            StringBuilder infoSb = new StringBuilder();
            if (target != null && client.player != null) {
                float dist = client.player.distanceTo(target);
                infoSb.append(String.format("%.1fm", dist));
                if (target instanceof AbstractClientPlayerEntity playerTarget && client.getNetworkHandler() != null) {
                    PlayerListEntry pEntry = client.getNetworkHandler().getPlayerListEntry(playerTarget.getUuid());
                    if (pEntry != null) {
                        infoSb.append("  ").append(pEntry.getLatency()).append("ms");
                    }
                }
            } else {
                infoSb.append("3.2m  18ms");
            }
            CustomFont.SMALL.drawString(context, infoSb.toString(), nameX, y + 21, theme.getTextDim());
        }

        // 4. Бейдж доната (справа сверху, e.g. [Герцог] как на скриншоте 1)
        if (targetHudMod.getShowRank().getValue() && !donateRank.isEmpty()) {
            int rankW = CustomFont.SMALL.getStringWidth(donateRank) + 10;
            int rankH = 14;
            int rankX = x + width - rankW - 8;
            int rankY = y + 8;

            int[] colors = getDonateColors(donateRank, theme);
            int rankBg = colors[0];
            int rankBorder = colors[1];
            int rankText = colors[2];

            GlassRenderer.drawGlassPill(context, rankX, rankY, rankW, rankH, rankBg, rankBorder);
            CustomFont.SMALL.drawCenteredString(context, donateRank, rankX + rankW / 2.0f, rankY + 3, rankText);
        }

        // 5. Полоска здоровья (Health Bar)
        int barX = x + 8;
        int barY = y + 35;
        int barH = 7;
        int barRadius = 3;

        int hpVal = (int) Math.ceil(health);
        String hpNumStr = String.valueOf(hpVal);
        int hpNumW = CustomFont.BOLD.getStringWidth(hpNumStr);
        int hpTextW = hpNumW + CustomFont.SMALL.getStringWidth("hp") + 1;
        int hpTotalSpace = hpTextW + 8;

        int barW = width - 16 - hpTotalSpace;

        // Дорожка полоски
        int trackBg = theme.isLight() ? 0x40CBD5E1 : 0x601B1C28;
        GlassRenderer.drawRoundedRect(context, barX, barY, barW, barH, barRadius, trackBg);

        // Заполнение полоски здоровья
        float fillPercent = Math.clamp(animatedHealth / maxHealth, 0.0f, 1.0f);
        int fillW = (int) Math.round(barW * fillPercent);
        if (fillW > 0) {
            int fillRad = Math.min(barRadius, fillW / 2);
            int barColor = theme.getBarFill(time);
            int barColorSec = theme.getAccentSecondary(time);
            GlassRenderer.drawRoundedGradientRect(context, barX, barY, fillW, barH, fillRad, barColor, barColorSec);
            if (fillW > 4) {
                context.fill(barX + 2, barY + 1, barX + fillW - 2, barY + 2, 0x45FFFFFF);
            }
        }

        // Числовое значение ХП (e.g. "19hp" в цвете темы как на скриншоте 1)
        int hpX = barX + barW + 5;
        int hpColor = theme.getBarFill(time);
        CustomFont.BOLD.drawString(context, hpNumStr, hpX, barY - 2, hpColor);
        CustomFont.SMALL.drawString(context, "hp", hpX + hpNumW + 1, barY, hpColor);

        // 6. Карточка экипировки цели снизу под TargetHUD (как на скриншоте 1)
        if (targetHudMod.getShowArmor().getValue()) {
            renderTargetEquipment(context, client, target, x, y + height + 4, width, theme, time);
        }

        // 7. Интерактивный контур в чате
        if (isChatOpen) {
            renderDraggableOutline(context, client, x, y, width, height, radius, "✦ TargetHUD", screenWidth, screenHeight,
                    HudPositionManager.getInstance().isMouseOverTargetHud(getMouseX(client, screenWidth), getMouseY(client, screenHeight), screenWidth, screenHeight),
                    HudPositionManager.getInstance().isDraggingTargetHud());
        }
    }

    private static void renderTargetEquipment(DrawContext context, MinecraftClient client, LivingEntity target, int parentX, int cardY, int parentWidth, Theme theme, long time) {
        ItemStack weapon;
        ItemStack offhand;
        ItemStack helmet;
        ItemStack chest;
        ItemStack legs;
        ItemStack boots;

        if (target != null) {
            weapon = target.getMainHandStack();
            offhand = target.getOffHandStack();
            helmet = target.getEquippedStack(EquipmentSlot.HEAD);
            chest = target.getEquippedStack(EquipmentSlot.CHEST);
            legs = target.getEquippedStack(EquipmentSlot.LEGS);
            boots = target.getEquippedStack(EquipmentSlot.FEET);
        } else {
            // Тестовый превью-набор под FunTime
            weapon = new ItemStack(Items.NETHERITE_SWORD);
            offhand = new ItemStack(Items.TOTEM_OF_UNDYING);
            helmet = new ItemStack(Items.NETHERITE_HELMET);
            chest = new ItemStack(Items.NETHERITE_CHESTPLATE);
            legs = new ItemStack(Items.NETHERITE_LEGGINGS);
            boots = new ItemStack(Items.NETHERITE_BOOTS);
        }

        ItemStack[] items = new ItemStack[]{weapon, offhand, helmet, chest, legs, boots};

        int itemSize = 16;
        int spacing = 5;
        int pad = 5;
        int cardW = items.length * itemSize + (items.length - 1) * spacing + pad * 2;
        int cardH = itemSize + pad * 2;
        int cardX = parentX + (parentWidth - cardW) / 2;

        GlassRenderer.drawRoundedRect(context, cardX, cardY, cardW, cardH, 7, theme.getCardBg());
        GlassRenderer.drawRoundedOutline(context, cardX, cardY, cardW, cardH, 7, theme.getCardBorder(time), 0x0AFFFFFF);

        for (int i = 0; i < items.length; i++) {
            ItemStack stack = items[i];
            int ix = cardX + pad + i * (itemSize + spacing);
            int iy = cardY + pad;

            // Фоновая ячейка слота
            int slotBg = theme.isLight() ? 0x18000000 : 0x22FFFFFF;
            GlassRenderer.drawRoundedRect(context, ix, iy, itemSize, itemSize, 3, slotBg);

            if (!stack.isEmpty()) {
                context.drawItem(stack, ix, iy);
                context.drawStackOverlay(client.textRenderer, stack, ix, iy);
            }
        }
    }

    private static String extractDonateRank(MinecraftClient client, LivingEntity target) {
        if (target == null) {
            return "Герцог";
        }

        if (!(target instanceof AbstractClientPlayerEntity playerTarget)) {
            return "Цель";
        }

        StringBuilder fullText = new StringBuilder();

        // 1. Префикс и суффикс команды / скорборда
        if (playerTarget.getScoreboardTeam() != null) {
            fullText.append(" ").append(playerTarget.getScoreboardTeam().getPrefix().getString());
            fullText.append(" ").append(playerTarget.getScoreboardTeam().getSuffix().getString());
        }

        // 2. Отображаемое имя в табе (Tab List)
        if (client.getNetworkHandler() != null) {
            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(playerTarget.getUuid());
            if (entry != null && entry.getDisplayName() != null) {
                fullText.append(" ").append(entry.getDisplayName().getString());
            }
        }

        // 3. Кастомное имя игрока
        if (playerTarget.getCustomName() != null) {
            fullText.append(" ").append(playerTarget.getCustomName().getString());
        }

        String raw = fullText.toString().toLowerCase();

        // Официальные донаты FunTime (от высшего к базовому)
        String[] funtimeRanks = {
                "Герцог",
                "Князь",
                "Принц",
                "Титан",
                "Элита",
                "Глава",
                "Сквид",
                "Аспид",
                "Герой",
                "Страж",
                "Барон",
                // Персонал и медиа FunTime
                "Владелец",
                "Разработчик",
                "Куратор",
                "Admin",
                "Админ",
                "Ст.Модер",
                "Модер",
                "Moder",
                "Хелпер",
                "Helper",
                "YouTube",
                "Media",
                "Медиа"
        };

        // 1. Проверка префикса команды скорборда (наиболее точный источник ранга)
        if (playerTarget.getScoreboardTeam() != null) {
            String prefix = playerTarget.getScoreboardTeam().getPrefix().getString().toLowerCase();
            for (String r : funtimeRanks) {
                if (prefix.contains(r.toLowerCase())) {
                    return r;
                }
            }
        }

        // 2. Проверка отображаемого имени в табе (Tab List)
        if (client.getNetworkHandler() != null) {
            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(playerTarget.getUuid());
            if (entry != null && entry.getDisplayName() != null) {
                String tabName = entry.getDisplayName().getString().toLowerCase();
                for (String r : funtimeRanks) {
                    if (tabName.contains(r.toLowerCase())) {
                        return r;
                    }
                }
            }
        }

        // 3. Проверка квадратных скобок [ ... ]
        int open = fullText.indexOf("[");
        int close = fullText.indexOf("]", open);
        if (open != -1 && close > open + 1) {
            String bracketed = fullText.substring(open + 1, close).trim();
            for (String r : funtimeRanks) {
                if (bracketed.equalsIgnoreCase(r)) {
                    return r;
                }
            }
            if (!bracketed.isEmpty() && bracketed.length() <= 12) {
                return bracketed;
            }
        }

        // 4. Поиск по общему тексту
        for (String r : funtimeRanks) {
            if (raw.contains(r.toLowerCase())) {
                return r;
            }
        }

        return "Игрок";
    }

    private static int[] getDonateColors(String rank, Theme theme) {
        if (theme.isLight()) {
            return new int[]{0x40CBD5E1, 0x5094A3B8, 0xFF0F172A};
        }

        return switch (rank.toLowerCase()) {
            case "герцог" -> new int[]{0xD83D2529, 0x50FFA8A8, 0xFFFFA8A8}; // Бордово-винный (скриншот 1)
            case "князь" -> new int[]{0xD8143D22, 0x502ED573, 0xFF2ED573};  // Насыщенный зеленый
            case "принц" -> new int[]{0xD83D142E, 0x50FF70A6, 0xFFFF70A6};  // Маджента / фуксия
            case "титан" -> new int[]{0xD814353D, 0x5000E5FF, 0xFF00E5FF};  // Холодный циановый
            case "элита" -> new int[]{0xD83D3514, 0x50FFD700, 0xFFFFD700};  // Золотой / янтарный
            case "глава" -> new int[]{0xD83D2714, 0x50FFA502, 0xFFFFA502};  // Оранжевый / пламенный
            case "сквид" -> new int[]{0xD8143D36, 0x5000D2D3, 0xFF00D2D3};  // Морская волна / бирюзовый
            case "аспид" -> new int[]{0xD8143D20, 0x5005C46B, 0xFF05C46B};  // Токсично-изумрудный
            case "герой" -> new int[]{0xD82A1B3D, 0x50B388FF, 0xFFB388FF};  // Фиолетовый
            case "страж" -> new int[]{0xD81B2B3D, 0x5054A0FF, 0xFF54A0FF};  // Серо-синий стальной
            case "барон" -> new int[]{0xD814253D, 0x501E90FF, 0xFF1E90FF};  // Синий
            case "youtube", "yt", "media", "медиа" -> new int[]{0xD83D1414, 0x50FF0000, 0xFFFF4D4D};
            case "admin", "админ", "куратор", "владелец", "разработчик" -> new int[]{0xD83D1414, 0x50FF3B30, 0xFFFF453A};
            case "модер", "moder", "ст.модер" -> new int[]{0xD814303D, 0x5030D158, 0xFF30D158};
            case "хелпер", "helper" -> new int[]{0xD8353D14, 0x50FFD60A, 0xFFFFD60A};
            default -> new int[]{theme.getPillBg(), theme.isLight() ? 0x2094A3B8 : 0x15FFFFFF, theme.getText()};
        };
    }

    private static void renderPotions(DrawContext context, MinecraftClient client, long time, boolean isChatOpen) {
        Potions potionsMod = (Potions) ModuleManager.getInstance().getModule("Potions");
        if (potionsMod == null || !potionsMod.isEnabled()) {
            return;
        }

        Theme theme = Theme.fromName(potionsMod.getTheme().getValue());

        Collection<StatusEffectInstance> realEffects = (client.player != null) ? client.player.getStatusEffects() : List.of();

        if (realEffects.isEmpty() && !isChatOpen) {
            return;
        }

        // Превью эффектов под скриншот 2
        record PotionPreview(String name, int durationTicks, int indicatorColor) {}
        List<PotionPreview> previews = List.of(
                new PotionPreview("Fire Resistance II", 3 * 20, 0xFFFFB74D),
                new PotionPreview("Hunger", 64 * 20, 0xFFFF5252),
                new PotionPreview("Jump Boost", 64 * 20, 0xFF00E5FF),
                new PotionPreview("Speed II", 64 * 20, 0xFF00E676)
        );

        int count = !realEffects.isEmpty() ? realEffects.size() : previews.size();

        int width = 145;
        int headerH = potionsMod.getShowHeader().getValue() ? 24 : 6;
        int rowH = 20;
        int height = headerH + count * rowH + 4;
        int radius = 9;

        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        int x = HudPositionManager.getInstance().getPotionsX(screenWidth, width);
        int y = HudPositionManager.getInstance().getPotionsY(screenHeight, height);

        // Карточка виджета
        ReGlassBridge.renderCard(context, x, y, width, height, radius, false, true);
        GlassRenderer.drawRoundedRect(context, x, y, width, height, radius, theme.getCardBg());
        GlassRenderer.drawRoundedOutline(context, x, y, width, height, radius, theme.getCardBorder(time), 0x0AFFFFFF);

        // Шапка
        if (potionsMod.getShowHeader().getValue()) {
            CustomFont.BOLD.drawString(context, "♨", x + 8, y + 6, theme.getAccent(time));
            CustomFont.BOLD.drawString(context, "Potions", x + 23, y + 6, theme.getText());
            context.fill(x + 8, y + 21, x + width - 8, y + 22, theme.getDivider());
        }

        int startY = y + headerH;

        if (!realEffects.isEmpty()) {
            int idx = 0;
            for (StatusEffectInstance inst : realEffects) {
                int rowY = startY + idx * rowH;

                // Индикатор слева
                int indCol = getStatusEffectIndicatorColor(inst);
                GlassRenderer.drawRoundedRect(context, x + 6, rowY + 3, 2, 14, 1, indCol);

                // Иконка эффекта
                try {
                    Identifier icon = InGameHud.getEffectTexture(inst.getEffectType());
                    context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, icon, x + 12, rowY + 3, 14, 14);
                } catch (Throwable ignored) {
                }

                // Название эффекта
                String effName = inst.getEffectType().value().getName().getString();
                if (inst.getAmplifier() > 0) {
                    effName += " " + (inst.getAmplifier() + 1);
                }
                int maxNameW = 60;
                String displayEff = effName;
                if (CustomFont.BOLD.getStringWidth(displayEff) > maxNameW) {
                    displayEff = displayEff.substring(0, Math.min(displayEff.length(), 8)) + "..";
                }
                CustomFont.BOLD.drawString(context, displayEff, x + 30, rowY + 5, theme.getText());

                // Пилл длительности справа (e.g. "1m4s")
                String durStr = formatDuration(inst.getDuration());
                int pillW = CustomFont.SMALL.getStringWidth(durStr) + 8;
                int pillX = x + width - pillW - 6;
                int pillY = rowY + 3;
                GlassRenderer.drawGlassPill(context, pillX, pillY, pillW, 14, theme.getPillBg(), theme.isLight() ? 0x2594A3B8 : 0x15FFFFFF);
                CustomFont.SMALL.drawCenteredString(context, durStr, pillX + pillW / 2.0f, pillY + 3, theme.getText());

                idx++;
            }
        } else {
            // Превью-режим в чате
            for (int i = 0; i < previews.size(); i++) {
                PotionPreview p = previews.get(i);
                int rowY = startY + i * rowH;

                // Индикатор слева
                GlassRenderer.drawRoundedRect(context, x + 6, rowY + 3, 2, 14, 1, p.indicatorColor);

                // Название
                CustomFont.BOLD.drawString(context, p.name, x + 16, rowY + 5, theme.getText());

                // Длительность в пилле справа
                String durStr = formatDuration(p.durationTicks);
                int pillW = CustomFont.SMALL.getStringWidth(durStr) + 8;
                int pillX = x + width - pillW - 6;
                int pillY = rowY + 3;
                GlassRenderer.drawGlassPill(context, pillX, pillY, pillW, 14, theme.getPillBg(), theme.isLight() ? 0x2594A3B8 : 0x15FFFFFF);
                CustomFont.SMALL.drawCenteredString(context, durStr, pillX + pillW / 2.0f, pillY + 3, theme.getText());
            }
        }

        // Интерактивный контур в чате
        if (isChatOpen) {
            renderDraggableOutline(context, client, x, y, width, height, radius, "❖ Potions", screenWidth, screenHeight,
                    HudPositionManager.getInstance().isMouseOverPotions(getMouseX(client, screenWidth), getMouseY(client, screenHeight), screenWidth, screenHeight),
                    HudPositionManager.getInstance().isDraggingPotions());
        }
    }

    private static void renderKeybinds(DrawContext context, MinecraftClient client, long time, boolean isChatOpen) {
        Keybinds keybindsMod = (Keybinds) ModuleManager.getInstance().getModule("Keybinds");
        if (keybindsMod == null || !keybindsMod.isEnabled()) {
            return;
        }

        Theme theme = Theme.fromName(keybindsMod.getTheme().getValue());

        List<Module> allModules = ModuleManager.getInstance().getModules();
        boolean onlyActive = keybindsMod.getOnlyActive().getValue();
        int currentHash = onlyActive ? 1 : 0;
        for (int i = 0; i < allModules.size(); i++) {
            Module m = allModules.get(i);
            if (m.getKey() > 0) {
                currentHash = 31 * currentHash + m.getName().hashCode() + m.getKey() + (m.isEnabled() ? 1000 : 0);
            }
        }

        if (currentHash != lastKeybindsHash || time - lastKeybindsUpdate > 300 || cachedKeybindEntries.isEmpty()) {
            lastKeybindsHash = currentHash;
            lastKeybindsUpdate = time;

            List<KeybindEntry> entries = new ArrayList<>();
            for (Module m : allModules) {
                if (m.getKey() > 0 && (!onlyActive || m.isEnabled())) {
                    String keyStr = getKeyName(m.getKey());
                    int keyW = CustomFont.BOLD.getStringWidth(keyStr) + 8;
                    entries.add(new KeybindEntry(m.getName(), keyStr, m.isEnabled(), keyW));
                }
            }
            cachedKeybindEntries = entries;
        }

        List<KeybindEntry> entries = cachedKeybindEntries;
        if (entries.isEmpty() && !isChatOpen) {
            return;
        }

        // Превью под скриншот 3 если нет назначенных клавиш
        record KeybindPreview(String name, String key, boolean enabled) {}
        List<KeybindPreview> previews = List.of(
                new KeybindPreview("AutoFish", "Space", false),
                new KeybindPreview("HUD", "V", true),
                new KeybindPreview("Brightness", "K", false)
        );

        int count = !entries.isEmpty() ? entries.size() : previews.size();

        int width = 125;
        int headerH = 24;
        int rowH = 20;
        int height = headerH + count * rowH + 4;
        int radius = 9;

        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        int x = HudPositionManager.getInstance().getKeybindsX(screenWidth, width);
        int y = HudPositionManager.getInstance().getKeybindsY(screenHeight, height);

        // Карточка виджета
        ReGlassBridge.renderCard(context, x, y, width, height, radius, false, true);
        GlassRenderer.drawRoundedRect(context, x, y, width, height, radius, theme.getCardBg());
        GlassRenderer.drawRoundedOutline(context, x, y, width, height, radius, theme.getCardBorder(time), 0x0AFFFFFF);

        // Шапка
        CustomFont.BOLD.drawString(context, "⌨", x + 8, y + 6, theme.getAccent(time));
        CustomFont.BOLD.drawString(context, "Keybinds", x + 23, y + 6, theme.getText());
        context.fill(x + 8, y + 21, x + width - 8, y + 22, theme.getDivider());

        int startY = y + headerH;

        if (!entries.isEmpty()) {
            for (int i = 0; i < entries.size(); i++) {
                KeybindEntry entry = entries.get(i);
                int rowY = startY + i * rowH;

                boolean active = entry.enabled();
                int textColor = active ? theme.getText() : theme.getTextDim();

                // Имя модуля
                CustomFont.BOLD.drawString(context, entry.name(), x + 8, rowY + 5, textColor);

                // Пилл клавиши
                int pillW = entry.keyWidth();
                int pillX = x + width - pillW - 6;
                int pillY = rowY + 3;

                int pillBg = active ? theme.getPillBg() : (theme.getPillBg() & 0x60FFFFFF);
                int pillBorder = active ? theme.getCardBorder(time) : (theme.isLight() ? 0x2094A3B8 : 0x12FFFFFF);

                GlassRenderer.drawGlassPill(context, pillX, pillY, pillW, 14, pillBg, pillBorder);
                CustomFont.BOLD.drawCenteredString(context, entry.keyStr(), pillX + pillW / 2.0f, pillY + 3, textColor);
            }
        } else {
            // Превью-режим
            for (int i = 0; i < previews.size(); i++) {
                KeybindPreview p = previews.get(i);
                int rowY = startY + i * rowH;

                int textColor = p.enabled ? theme.getText() : theme.getTextDim();

                CustomFont.BOLD.drawString(context, p.name, x + 8, rowY + 5, textColor);

                int pillW = CustomFont.BOLD.getStringWidth(p.key) + 8;
                int pillX = x + width - pillW - 6;
                int pillY = rowY + 3;

                int pillBg = p.enabled ? theme.getPillBg() : (theme.getPillBg() & 0x60FFFFFF);
                int pillBorder = p.enabled ? theme.getCardBorder(time) : (theme.isLight() ? 0x2094A3B8 : 0x12FFFFFF);

                GlassRenderer.drawGlassPill(context, pillX, pillY, pillW, 14, pillBg, pillBorder);
                CustomFont.BOLD.drawCenteredString(context, p.key, pillX + pillW / 2.0f, pillY + 3, textColor);
            }
        }

        // Интерактивный контур в чате
        if (isChatOpen) {
            renderDraggableOutline(context, client, x, y, width, height, radius, "❖ Keybinds", screenWidth, screenHeight,
                    HudPositionManager.getInstance().isMouseOverKeybinds(getMouseX(client, screenWidth), getMouseY(client, screenHeight), screenWidth, screenHeight),
                    HudPositionManager.getInstance().isDraggingKeybinds());
        }
    }

    private static String formatDuration(int durationTicks) {
        if (durationTicks <= 0 || durationTicks > 32767 * 20) {
            return "**:**";
        }
        int totalSeconds = durationTicks / 20;
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        if (minutes > 0) {
            return minutes + "m" + seconds + "s";
        }
        return seconds + "s";
    }

    private static int getStatusEffectIndicatorColor(StatusEffectInstance effect) {
        if (effect == null || effect.getEffectType() == null || effect.getEffectType().value() == null) {
            return 0xFF7C4DFF;
        }
        StatusEffect type = effect.getEffectType().value();
        if (!type.isBeneficial()) {
            return 0xFFFF5252;
        }
        int color = type.getColor();
        if (color != 0) {
            return 0xFF000000 | color;
        }
        return 0xFF00E676;
    }

    private static void renderDraggableOutline(DrawContext context, MinecraftClient client, int x, int y, int width, int height, int radius, String label, int screenWidth, int screenHeight, boolean isHovered, boolean isDragging) {
        if (isDragging || isHovered) {
            GlassRenderer.drawRoundedOutline(context, x - 2, y - 2, width + 4, height + 4, radius + 2, 0xFFFF7043, 0x90FF7043);
            int tagW = CustomFont.SMALL.getStringWidth(label + " • ПКМ сброс") + 12;
            int tagY = y - 16 >= 0 ? y - 16 : y + height + 3;
            GlassRenderer.drawGlassPill(context, x + (width - tagW) / 2, tagY, tagW, 14, 0x501E0F0A, 0x80FF7043);
            CustomFont.SMALL.drawCenteredString(context, label + " • ПКМ сброс", x + width / 2.0f, tagY + 3, 0xFFFF8A65);
        } else {
            GlassRenderer.drawRoundedOutline(context, x - 2, y - 2, width + 4, height + 4, radius + 2, 0x38FF7043, 0x18FF7043);
        }
    }

    public static String getKeyName(int key) {
        if (key <= 0) return "None";
        return switch (key) {
            case GLFW.GLFW_KEY_SPACE -> "Space";
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "LShift";
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> "RShift";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "LCtrl";
            case GLFW.GLFW_KEY_RIGHT_CONTROL -> "RCtrl";
            case GLFW.GLFW_KEY_LEFT_ALT -> "LAlt";
            case GLFW.GLFW_KEY_RIGHT_ALT -> "RAlt";
            case GLFW.GLFW_KEY_TAB -> "Tab";
            default -> {
                String name = GLFW.glfwGetKeyName(key, 0);
                yield name != null ? name.toUpperCase() : "K" + key;
            }
        };
    }

    private static double getMouseX(MinecraftClient client, int screenWidth) {
        return client.mouse.getX() * (double) screenWidth / (double) client.getWindow().getWidth();
    }

    private static double getMouseY(MinecraftClient client, int screenHeight) {
        return client.mouse.getY() * (double) screenHeight / (double) client.getWindow().getHeight();
    }

    private static void renderWaypoints(DrawContext context, MinecraftClient client, long time) {
        Waypoints waypointsMod = (Waypoints) ModuleManager.getInstance().getModule("Waypoints");
        if (waypointsMod == null || !waypointsMod.isEnabled() || client.world == null || client.player == null) {
            return;
        }

        List<Waypoint> waypoints = WaypointManager.getInstance().getWaypoints();
        if (waypoints.isEmpty()) return;

        Camera camera = client.gameRenderer.getCamera();
        Vec3d camPos = camera.getCameraPos();
        String currentDim = client.world.getRegistryKey().getValue().toString();

        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        float playerYaw = camera.getYaw();
        float playerPitch = camera.getPitch();

        for (Waypoint wp : waypoints) {
            if (wp.getDimension() != null && !wp.getDimension().isEmpty() && !wp.getDimension().equals(currentDim)) {
                continue;
            }

            double cdx = wp.getX() - camPos.x;
            double cdy = wp.getY() - camPos.y;
            double cdz = wp.getZ() - camPos.z;
            double dist = Math.sqrt(cdx * cdx + cdy * cdy + cdz * cdz);

            double horizDist = Math.sqrt(cdx * cdx + cdz * cdz);
            double targetYaw = Math.toDegrees(Math.atan2(cdz, cdx)) - 90.0;
            double targetPitch = -Math.toDegrees(Math.atan2(cdy, horizDist));

            double diffYaw = MathHelper.wrapDegrees(targetYaw - playerYaw);
            double diffPitch = MathHelper.wrapDegrees(targetPitch - playerPitch);

            double fov = 70.0;
            double fovRad = Math.toRadians(fov);
            double hFovRad = 2.0 * Math.atan(Math.tan(fovRad / 2.0) * ((double) screenWidth / (double) screenHeight));

            if (Math.abs(diffYaw) < Math.toDegrees(hFovRad / 1.5)) {
                double screenX = screenWidth / 2.0 + (Math.tan(Math.toRadians(diffYaw)) / Math.tan(hFovRad / 2.0)) * (screenWidth / 2.0);
                double screenY = screenHeight / 2.0 - (Math.tan(Math.toRadians(diffPitch)) / Math.tan(fovRad / 2.0)) * (screenHeight / 2.0);

                boolean onScreen = screenX >= 20 && screenX <= screenWidth - 20 && screenY >= 20 && screenY <= screenHeight - 20;

                String distStr = waypointsMod.getShowDistance().getValue() ? "  •  " + (int) dist + "m" : "";
                String label = "◈ " + wp.getName() + distStr;
                int pillW = CustomFont.BOLD.getStringWidth(label) + 14;
                int pillH = 17;

                if (onScreen) {
                    int drawX = (int) (screenX - pillW / 2.0f);
                    int drawY = (int) (screenY - pillH / 2.0f);

                    GlassRenderer.drawGlassPill(context, drawX, drawY, pillW, pillH, 0x450A1426, wp.getColor());
                    CustomFont.BOLD.drawString(context, label, drawX + 7, drawY + 4, 0xFFFFFFFF);
                } else if (waypointsMod.getShowArrows().getValue()) {
                    int clampedX = Math.clamp((int) screenX, 30, screenWidth - 30);
                    int clampedY = Math.clamp((int) screenY, 30, screenHeight - 30);

                    String arrow = diffYaw > 0 ? "›" : "‹";
                    if (Math.abs(diffPitch) > Math.abs(diffYaw)) {
                        arrow = diffPitch > 0 ? "▼" : "▲";
                    }

                    String arrowLabel = arrow + " " + wp.getName() + " (" + (int) dist + "m)";
                    int arrowW = CustomFont.SMALL.getStringWidth(arrowLabel) + 12;

                    GlassRenderer.drawGlassPill(context, clampedX - arrowW / 2, clampedY - 8, arrowW, 16, 0x500A1426, wp.getColor());
                    CustomFont.SMALL.drawString(context, arrowLabel, clampedX - arrowW / 2 + 6, clampedY - 4, 0xFFFFFFFF);
                }
            } else if (waypointsMod.getShowArrows().getValue()) {
                String arrow = diffYaw > 0 ? "›" : "‹";
                String arrowLabel = arrow + " " + wp.getName() + " (" + (int) dist + "m)";
                int arrowW = CustomFont.SMALL.getStringWidth(arrowLabel) + 12;
                int arrowX = Math.clamp(screenWidth / 2 - arrowW / 2 + (diffYaw > 0 ? 80 : -80), 10, screenWidth - arrowW - 10);
                int arrowY = screenHeight - 24;

                GlassRenderer.drawGlassPill(context, arrowX, arrowY, arrowW, 15, 0x500A1426, wp.getColor());
                CustomFont.SMALL.drawString(context, arrowLabel, arrowX + 6, arrowY + 3, 0xFFFFFFFF);
            }
        }
    }

    private static void renderGifOverlay(DrawContext context, MinecraftClient client, long time, boolean isChatOpen) {
        GifOverlay gifMod = (GifOverlay) ModuleManager.getInstance().getModule("GifOverlay");
        if (gifMod == null || !gifMod.isEnabled()) return;

        GifAnimation gif = GifManager.getInstance().getSelectedGif();
        if (gif == null) return;

        float scale = gifMod.getScale().getValue().floatValue();
        float opacity = (float) (gifMod.getOpacity().getValue() / 100.0);
        float speed = gifMod.getSpeed().getValue().floatValue();

        int baseW = gif.getWidth();
        int baseH = gif.getHeight();
        int drawW = Math.max(16, (int) Math.round(baseW * scale));
        int drawH = Math.max(16, (int) Math.round(baseH * scale));

        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        HudPositionManager posMgr = HudPositionManager.getInstance();
        int x = posMgr.getGifX(screenWidth, drawW);
        int y = posMgr.getGifY(screenHeight, drawH);

        // Неоновый ореол
        if (gifMod.getGlow().getValue()) {
            Render2D.drawGlow(context, x + 2, y + 2, drawW - 4, drawH - 4, 10, 0xFF00E5FF, 0.45f);
        }

        // Стеклянная подложка
        if (gifMod.getBackground().getValue()) {
            GlassRenderer.drawGlassPanel(context, x - 4, y - 4, drawW + 8, drawH + 8, 10, time);
        }

        // Отрисовка текущего кадра GIF
        int alpha = Math.clamp((int) (opacity * 255), 10, 255);
        int color = (alpha << 24) | 0x00FFFFFF;
        gif.draw(context, x, y, drawW, drawH, time, speed, color);

        // Интерактивная рамка перетаскивания при открытом чате
        if (isChatOpen) {
            boolean isHovered = posMgr.isMouseOverGif(getMouseX(client, screenWidth), getMouseY(client, screenHeight), screenWidth, screenHeight);
            int borderColor = posMgr.isDraggingGif() ? 0xFF00E676 : (isHovered ? 0xFF00E5FF : 0x7000E5FF);
            GlassRenderer.drawRoundedOutline(context, x - 2, y - 2, drawW + 4, drawH + 4, 8, borderColor, Render2D.modifyAlpha(borderColor, 0.4f));

            String dragLabel = "🎬 " + gif.getName();
            int labelW = CustomFont.SMALL.getStringWidth(dragLabel) + 10;
            GlassRenderer.drawGlassPill(context, x, y - 14, labelW, 13, 0x50060C18, borderColor);
            CustomFont.SMALL.drawString(context, dragLabel, x + 5, y - 12, 0xFFFFFFFF);
        }
    }
}
