package com.myvisuals.gui;

import com.myvisuals.module.Module;
import com.myvisuals.module.ModuleCategory;
import com.myvisuals.module.ModuleManager;
import com.myvisuals.setting.BooleanSetting;
import com.myvisuals.setting.ModeSetting;
import com.myvisuals.setting.Setting;
import com.myvisuals.setting.SliderSetting;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.stream.Collectors;

public class MenuScreen extends Screen {

    private ModuleCategory selectedCategory;
    private int menuX, menuY;
    private final int menuWidth = 520;
    private final int menuHeight = 320;
    private final int categoryWidth = 135;
    private int scrollOffset = 0;

    private SliderSetting draggingSlider = null;
    private int sliderTrackX = 0;
    private int sliderTrackWidth = 0;

    private Module bindingModule = null;
    private TextFieldWidget searchField;

    public MenuScreen() {
        super(Text.literal("My Visuals ClickGUI"));
        this.selectedCategory = ModuleCategory.PVE;
    }

    @Override
    protected void init() {
        super.init();
        CustomFont.init();
        this.menuX = (this.width - menuWidth) / 2;
        this.menuY = (this.height - menuHeight) / 2;
        this.scrollOffset = 0;
        this.bindingModule = null;

        int searchW = 120;
        int searchH = 16;
        int searchX = menuX + menuWidth - searchW - 38;
        int searchY = menuY + 9;

        searchField = new TextFieldWidget(this.textRenderer, searchX + 4, searchY + 2, searchW - 8, searchH - 4, Text.literal(""));
        searchField.setPlaceholder(Text.literal("Поиск..."));
        searchField.setDrawsBackground(false);
        searchField.setEditableColor(0xFFFFFFFF);
        searchField.setUneditableColor(0xFF888888);
        searchField.setChangedListener(text -> this.scrollOffset = 0);
        this.addDrawableChild(searchField);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Управляем слоем стекла самостоятельно
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        long time = System.currentTimeMillis();

        // 1. Плотная атмосферная подложка для максимального контраста текста
        context.fill(0, 0, this.width, this.height, 0x55020408);

        // 2. Основное окно (шейдер ReGlass + фаска + отражение)
        GlassRenderer.drawGlassPanel(context, menuX, menuY, menuWidth, menuHeight, 18, time);

        // 3. Шапка окна
        renderHeader(context, mouseX, mouseY, time);

        // 4. Боковая панель категорий
        renderSidebar(context, mouseX, mouseY, time);

        // 5. Область модулей
        renderModulesArea(context, mouseX, mouseY, time);

        // 6. Подвал
        renderFooter(context, mouseX, mouseY);

        // Отрисовка строки поиска поверх шапки
        super.render(context, mouseX, mouseY, delta);
    }

    private void renderHeader(DrawContext context, int mouseX, int mouseY, long time) {
        int headerHeight = 36;
        int headerY = menuY;

        // Неоновая эмблема и логотип My Visuals
        int liquidAccent = GlassRenderer.getLiquidColor(time, 0.0f);
        CustomFont.BOLD.drawString(context, "✦", menuX + 14, headerY + 11, liquidAccent);
        CustomFont.BOLD.drawString(context, "My Visuals", menuX + 28, headerY + 11, 0xFFFFFFFF);

        // Стеклянный чип VisionOS
        int titleWidth = CustomFont.BOLD.getStringWidth("My Visuals");
        int chipX = menuX + 28 + titleWidth + 10;
        int chipY = headerY + 10;
        int chipW = CustomFont.SMALL.getStringWidth("VISION OS") + 12;
        GlassRenderer.drawGlassPill(context, chipX, chipY, chipW, 15, 0x30121E32, 0x4500E5FF);
        CustomFont.SMALL.drawString(context, "§bVISION §fOS", chipX + 6, chipY + 3, 0xFFFFFFFF);

        // Кнопка быстрого открытия Путевых точек [ ◈ Метки ]
        int wpBtnX = chipX + chipW + 12;
        int wpBtnY = headerY + 8;
        int wpBtnW = 68;
        int wpBtnH = 18;
        boolean wpHover = mouseX >= wpBtnX && mouseX <= wpBtnX + wpBtnW && mouseY >= wpBtnY && mouseY <= wpBtnY + wpBtnH;
        GlassRenderer.drawGlassPill(context, wpBtnX, wpBtnY, wpBtnW, wpBtnH, wpHover ? 0x551E3862 : 0x30122036, wpHover ? 0xA000E5FF : 0x3500E5FF);
        CustomFont.BOLD.drawCenteredString(context, "◈ Метки", wpBtnX + wpBtnW / 2.0f, wpBtnY + 4, wpHover ? 0xFF00E5FF : 0xFFCBD5E1);

        // Кнопка быстрого открытия GIF-библиотеки [ ✦ Гифки ]
        int gifBtnX = wpBtnX + wpBtnW + 8;
        int gifBtnW = 68;
        int gifBtnH = 18;
        boolean gifHover = mouseX >= gifBtnX && mouseX <= gifBtnX + gifBtnW && mouseY >= wpBtnY && mouseY <= wpBtnY + gifBtnH;
        GlassRenderer.drawGlassPill(context, gifBtnX, wpBtnY, gifBtnW, gifBtnH, gifHover ? 0x552D1E50 : 0x301D1434, gifHover ? 0xA0B388FF : 0x35B388FF);
        CustomFont.BOLD.drawCenteredString(context, "✦ Гифки", gifBtnX + gifBtnW / 2.0f, wpBtnY + 4, gifHover ? 0xFFB388FF : 0xFFCBD5E1);

        // Фон для поисковой строки
        int searchW = 120;
        int searchH = 18;
        int searchX = menuX + menuWidth - searchW - 38;
        int searchY = headerY + 8;
        int searchBorder = (searchField != null && searchField.isFocused()) ? 0x8000E5FF : 0x25FFFFFF;
        GlassRenderer.drawGlassPill(context, searchX, searchY, searchW, searchH, 0x300D1626, searchBorder);
        CustomFont.SMALL.drawString(context, "🔍", searchX + 5, searchY + 4, 0xFF64748B);

        // Кнопка закрытия [✕]
        int closeSize = 16;
        int closeX = menuX + menuWidth - closeSize - 12;
        int closeY = headerY + 9;
        boolean closeHover = mouseX >= closeX && mouseX <= closeX + closeSize && mouseY >= closeY && mouseY <= closeY + closeSize;

        if (closeHover) {
            GlassRenderer.drawGlassPill(context, closeX, closeY, closeSize, closeSize, 0x70FF5252, 0xFFFF5252);
            CustomFont.BOLD.drawCenteredString(context, "✕", closeX + closeSize / 2.0f, closeY + 2, 0xFFFFFFFF);
        } else {
            GlassRenderer.drawGlassPill(context, closeX, closeY, closeSize, closeSize, 0x25142238, 0x25FFFFFF);
            CustomFont.BOLD.drawCenteredString(context, "✕", closeX + closeSize / 2.0f, closeY + 2, 0xFF94A3B8);
        }

        // Тонкий горизонтальный разделитель под шапкой
        context.fill(menuX + 1, headerY + headerHeight, menuX + menuWidth - 1, headerY + headerHeight + 1, 0x16FFFFFF);
    }

    private void renderSidebar(DrawContext context, int mouseX, int mouseY, long time) {
        int headerHeight = 36;
        int sidebarX = menuX;
        int sidebarY = menuY + headerHeight + 1;
        int sidebarH = menuHeight - headerHeight - 26;

        // Вертикальный разделитель между сайдбаром и списком модулей
        context.fill(sidebarX + categoryWidth, sidebarY, sidebarX + categoryWidth + 1, sidebarY + sidebarH, 0x16FFFFFF);

        int catItemY = sidebarY + 12;
        int itemW = categoryWidth - 14;
        int itemH = 28;

        for (ModuleCategory category : ModuleCategory.values()) {
            int itemX = menuX + 7;
            boolean isSelected = (category == selectedCategory);
            boolean hovered = mouseX >= itemX && mouseX <= itemX + itemW && mouseY >= catItemY && mouseY <= catItemY + itemH;

            int activeCount = (int) ModuleManager.getInstance().getModulesByCategory(category).stream().filter(Module::isEnabled).count();

            if (isSelected) {
                int bgLeft = hovered ? 0x551E3862 : 0x45162A48;
                int bgRight = hovered ? 0x65162846 : 0x55101F38;
                GlassRenderer.drawRoundedGradientRect(context, itemX, catItemY, itemW, itemH, 8, bgLeft, bgRight);
                GlassRenderer.drawRoundedOutline(context, itemX, catItemY, itemW, itemH, 8, 0x9000E5FF, 0x357C4DFF);

                // Неоновый индикатор полоски слева
                context.fill(itemX + 2, catItemY + 5, itemX + 4, catItemY + itemH - 5, 0xFF00E5FF);
            } else if (hovered) {
                GlassRenderer.drawRoundedRect(context, itemX, catItemY, itemW, itemH, 8, 0x3015243C);
                GlassRenderer.drawRoundedOutline(context, itemX, catItemY, itemW, itemH, 8, 0x35FFFFFF, 0x12FFFFFF);
            }

            // Иконка категории
            int iconColor = isSelected ? 0xFF00E5FF : (hovered ? 0xFFFFFFFF : 0xFF94A3B8);
            CustomFont.BOLD.drawString(context, category.getIcon(), itemX + 8, catItemY + 8, iconColor);

            // Название категории
            int textColor = isSelected ? 0xFFFFFFFF : (hovered ? 0xFFCBD5E1 : 0xFF94A3B8);
            CustomFont.BOLD.drawString(context, category.getDisplayName(), itemX + 24, catItemY + 8, textColor);

            // Бейдж активных модулей в категории
            if (activeCount > 0) {
                String countStr = String.valueOf(activeCount);
                int countW = CustomFont.SMALL.getStringWidth(countStr) + 8;
                int countX = itemX + itemW - countW - 4;
                int countY = catItemY + 7;
                GlassRenderer.drawGlassPill(context, countX, countY, countW, 14, 0x3500E5FF, 0x5500E5FF);
                CustomFont.SMALL.drawCenteredString(context, countStr, countX + countW / 2.0f, countY + 3, 0xFF00E5FF);
            }

            catItemY += 34;
        }
    }

    private void renderModulesArea(DrawContext context, int mouseX, int mouseY, long time) {
        int headerHeight = 36;
        int modulesX = menuX + categoryWidth + 10;
        int modulesY = menuY + headerHeight + 6;
        int modulesWidth = menuWidth - categoryWidth - 18;
        int modulesHeight = menuHeight - headerHeight - 34;

        List<Module> allCategoryModules = ModuleManager.getInstance().getModulesByCategory(selectedCategory);
        String filter = searchField != null ? searchField.getText().trim().toLowerCase() : "";

        List<Module> modules = filter.isEmpty()
                ? allCategoryModules
                : ModuleManager.getInstance().getModules().stream()
                .filter(m -> m.getName().toLowerCase().contains(filter) || m.getDescription().toLowerCase().contains(filter))
                .collect(Collectors.toList());

        // Заголовок раздела
        String sectionTitle = filter.isEmpty()
                ? selectedCategory.getIcon() + " " + selectedCategory.getDisplayName()
                : "🔍 Поиск: \"" + filter + "\"";
        CustomFont.BOLD.drawString(context, sectionTitle, modulesX + 4, modulesY, 0xFFFFFFFF);

        long activeCount = modules.stream().filter(Module::isEnabled).count();
        String activeBadge = activeCount + "/" + modules.size() + " активно";
        CustomFont.SMALL.drawString(context, activeBadge, modulesX + modulesWidth - CustomFont.SMALL.getStringWidth(activeBadge) - 6, modulesY + 2, 0xFF94A3B8);

        int contentStartY = modulesY + 16;
        int contentH = modulesHeight - 16;

        context.enableScissor(modulesX, contentStartY, modulesX + modulesWidth, contentStartY + contentH);

        int currentY = contentStartY - scrollOffset;

        if (modules.isEmpty()) {
            CustomFont.REGULAR.drawCenteredString(context, "Модули не найдены", modulesX + modulesWidth / 2.0f, contentStartY + 40, 0xFF64748B);
        }

        for (Module module : modules) {
            int cardHeight = 36;
            int totalCardHeight = cardHeight + (module.isExpanded() ? calculateSettingsHeight(module) : 0);

            if (currentY + totalCardHeight >= contentStartY && currentY <= contentStartY + contentH) {
                boolean hovered = mouseX >= modulesX && mouseX <= modulesX + modulesWidth
                        && mouseY >= currentY && mouseY < currentY + cardHeight;

                // Основная карточка модуля
                GlassRenderer.drawGlassCard(context, modulesX, currentY, modulesWidth, cardHeight, 10, hovered, module.isEnabled(), module.isExpanded());

                // Индикатор активности (неоновая точка)
                int statusColor = module.isEnabled() ? 0xFF00E676 : 0xFF64748B;
                CustomFont.BOLD.drawString(context, "●", modulesX + 8, currentY + 11, statusColor);

                // Название модуля
                int titleColor = module.isEnabled() ? 0xFFFFFFFF : 0xFFCBD5E1;
                CustomFont.BOLD.drawString(context, module.getName(), modulesX + 22, currentY + 11, titleColor);

                // Описание модуля
                CustomFont.SMALL.drawString(context, module.getDescription(), modulesX + 22, currentY + 22, 0xFF64748B);

                // Переключатель в стиле Apple VisionOS
                int switchW = 24;
                int switchH = 12;
                int switchX = modulesX + modulesWidth - switchW - 8;
                int switchY = currentY + (cardHeight - switchH) / 2;
                GlassRenderer.drawLiquidSwitch(context, switchX, switchY, switchW, switchH, module.isEnabled(), hovered);

                // Шестеренка / стрелочка настроек
                if (!module.getSettings().isEmpty()) {
                    int gearW = 16;
                    int gearH = 16;
                    int gearX = switchX - gearW - 8;
                    int gearY = currentY + (cardHeight - gearH) / 2;
                    boolean gearHover = mouseX >= gearX && mouseX <= gearX + gearW && mouseY >= gearY && mouseY <= gearY + gearH;

                    int gearBg = module.isExpanded() ? 0x5000E5FF : (gearHover ? 0x30FFFFFF : 0x18FFFFFF);
                    GlassRenderer.drawGlassPill(context, gearX, gearY, gearW, gearH, gearBg, 0x20FFFFFF);
                    CustomFont.SMALL.drawCenteredString(context, "⚙", gearX + gearW / 2.0f, gearY + 3, module.isExpanded() ? 0xFF00E5FF : 0xFFCBD5E1);
                }

                // Кнопка бинда клавиши
                String keyText = (bindingModule == module) ? "..." : getKeyName(module.getKey());
                int keyW = CustomFont.SMALL.getStringWidth(keyText) + 10;
                int keyH = 15;
                int keyX = switchX - (module.getSettings().isEmpty() ? 0 : 24) - keyW - 8;
                int keyY = currentY + (cardHeight - keyH) / 2;
                boolean keyHover = mouseX >= keyX && mouseX <= keyX + keyW && mouseY >= keyY && mouseY <= keyY + keyH;

                int keyBg = (bindingModule == module) ? 0x6000E5FF : (keyHover ? 0x35FFFFFF : 0x18FFFFFF);
                int keyBorder = (bindingModule == module) ? 0xFF00E5FF : (keyHover ? 0x50FFFFFF : 0x20FFFFFF);
                GlassRenderer.drawGlassPill(context, keyX, keyY, keyW, keyH, keyBg, keyBorder);
                CustomFont.SMALL.drawCenteredString(context, keyText, keyX + keyW / 2.0f, keyY + 3, (bindingModule == module) ? 0xFF00E5FF : 0xFF94A3B8);

                // Отрисовка раскрывающихся настроек
                if (module.isExpanded()) {
                    renderSettings(context, module, modulesX, currentY + cardHeight + 2, modulesWidth, mouseX, mouseY);
                }
            }

            currentY += totalCardHeight + 5;
        }

        context.disableScissor();
    }

    private void renderSettings(DrawContext context, Module module, int x, int y, int width, int mouseX, int mouseY) {
        int subPanelX = x + 4;
        int subPanelW = width - 8;
        int totalH = calculateSettingsHeight(module);

        GlassRenderer.drawRoundedRect(context, subPanelX, y, subPanelW, totalH, 8, GlassRenderer.GLASS_SUB_PANEL);
        GlassRenderer.drawRoundedOutline(context, subPanelX, y, subPanelW, totalH, 8, 0x25FFFFFF, 0x0EFFFFFF);

        int currentSettingY = y + 4;

        for (Setting<?> setting : module.getSettings()) {
            if (setting instanceof BooleanSetting boolSetting) {
                boolean hovered = mouseX >= subPanelX && mouseX <= subPanelX + subPanelW && mouseY >= currentSettingY && mouseY < currentSettingY + 20;

                CustomFont.REGULAR.drawString(context, boolSetting.getName(), subPanelX + 10, currentSettingY + 4, hovered ? 0xFFFFFFFF : 0xFFCBD5E1);

                int swW = 20;
                int swH = 10;
                int swX = subPanelX + subPanelW - swW - 10;
                int swY = currentSettingY + 5;
                GlassRenderer.drawLiquidSwitch(context, swX, swY, swW, swH, boolSetting.getValue(), hovered);

                currentSettingY += 20;
            } else if (setting instanceof SliderSetting slider) {
                int trackX = subPanelX + 10;
                int trackY = currentSettingY + 15;
                int trackW = subPanelW - 20;
                int trackH = 4;

                boolean hovered = mouseX >= trackX - 3 && mouseX <= trackX + trackW + 3 && mouseY >= trackY - 5 && mouseY <= trackY + 10;

                CustomFont.REGULAR.drawString(context, slider.getName(), trackX, currentSettingY + 2, 0xFFCBD5E1);

                String valStr = slider.getDisplayValue();
                CustomFont.SMALL.drawString(context, valStr, trackX + trackW - CustomFont.SMALL.getStringWidth(valStr), currentSettingY + 2, 0xFF00E5FF);

                GlassRenderer.drawLiquidSlider(context, trackX, trackY, trackW, trackH, slider.getNormalized(), hovered, draggingSlider == slider);

                currentSettingY += 26;
            } else if (setting instanceof ModeSetting modeSetting) {
                boolean hovered = mouseX >= subPanelX && mouseX <= subPanelX + subPanelW && mouseY >= currentSettingY && mouseY < currentSettingY + 22;

                CustomFont.REGULAR.drawString(context, modeSetting.getName(), subPanelX + 10, currentSettingY + 5, 0xFFCBD5E1);

                String modeVal = "‹ " + modeSetting.getValue() + " ›";
                int chipW = CustomFont.SMALL.getStringWidth(modeVal) + 12;
                int chipX = subPanelX + subPanelW - chipW - 8;
                int chipY = currentSettingY + 3;

                GlassRenderer.drawGlassPill(context, chipX, chipY, chipW, 16, hovered ? 0x401D3862 : 0x25122238, hovered ? 0x7500E5FF : 0x30FFFFFF);
                CustomFont.SMALL.drawCenteredString(context, modeVal, chipX + chipW / 2.0f, chipY + 4, hovered ? 0xFF00E5FF : 0xFFE2E8F0);

                currentSettingY += 22;
            }
        }

        if (module instanceof com.myvisuals.modules.Waypoints) {
            int btnW = subPanelW - 20;
            int btnH = 20;
            int btnX = subPanelX + 10;
            boolean hovered = mouseX >= btnX && mouseX <= btnX + btnW && mouseY >= currentSettingY && mouseY <= currentSettingY + btnH;
            GlassRenderer.drawGlassPill(context, btnX, currentSettingY, btnW, btnH, hovered ? 0x501D3862 : 0x30142238, hovered ? 0xB000E5FF : 0x5000E5FF);
            CustomFont.BOLD.drawCenteredString(context, "◈ Открыть список меток", btnX + btnW / 2.0f, currentSettingY + 5, hovered ? 0xFF00E5FF : 0xFFFFFFFF);
        }

        if (module instanceof com.myvisuals.modules.GifOverlay) {
            int btnW = subPanelW - 20;
            int btnH = 20;
            int btnX = subPanelX + 10;
            boolean hovered = mouseX >= btnX && mouseX <= btnX + btnW && mouseY >= currentSettingY && mouseY <= currentSettingY + btnH;
            GlassRenderer.drawGlassPill(context, btnX, currentSettingY, btnW, btnH, hovered ? 0x502D1E50 : 0x301D1434, hovered ? 0xB0B388FF : 0x50B388FF);
            CustomFont.BOLD.drawCenteredString(context, "🎬 Выбрать и искать GIF...", btnX + btnW / 2.0f, currentSettingY + 5, hovered ? 0xFFB388FF : 0xFFFFFFFF);
        }
    }

    private int calculateSettingsHeight(Module module) {
        int height = 8;
        if (module instanceof com.myvisuals.modules.Waypoints || module instanceof com.myvisuals.modules.GifOverlay) {
            height += 24;
        }
        for (Setting<?> setting : module.getSettings()) {
            if (setting instanceof BooleanSetting) height += 20;
            else if (setting instanceof SliderSetting) height += 26;
            else if (setting instanceof ModeSetting) height += 22;
        }
        return height;
    }

    private int calculateTotalContentHeight() {
        String filter = searchField != null ? searchField.getText().trim().toLowerCase() : "";
        List<Module> modules = filter.isEmpty()
                ? ModuleManager.getInstance().getModulesByCategory(selectedCategory)
                : ModuleManager.getInstance().getModules().stream()
                .filter(m -> m.getName().toLowerCase().contains(filter) || m.getDescription().toLowerCase().contains(filter))
                .collect(Collectors.toList());

        int total = 20;
        for (Module m : modules) {
            total += 36 + 5;
            if (m.isExpanded()) {
                total += calculateSettingsHeight(m);
            }
        }
        return total;
    }

    private void renderFooter(DrawContext context, int mouseX, int mouseY) {
        int footerY = menuY + menuHeight - 26;

        context.fill(menuX + 1, footerY, menuX + menuWidth - 1, footerY + 1, 0x16FFFFFF);

        int chipX = menuX + 10;
        int chipY = footerY + 5;

        long totalActive = ModuleManager.getInstance().getModules().stream().filter(Module::isEnabled).count();
        String activeStr = "§7Всего активно: §b" + totalActive;
        int activeW = CustomFont.SMALL.getStringWidth(activeStr) + 8;
        int activeX = menuX + menuWidth - activeW - 10;

        chipX += drawKeyHint(context, "ЛКМ", "Вкл", chipX, chipY);
        chipX += drawKeyHint(context, "ПКМ", "Опции", chipX, chipY);
        if (chipX + 65 < activeX) {
            chipX += drawKeyHint(context, "Бинд", "Кнопка", chipX, chipY);
        }
        if (chipX + 80 < activeX) {
            chipX += drawKeyHint(context, "RSHIFT", "Закрыть", chipX, chipY);
        }

        CustomFont.SMALL.drawString(
                context,
                activeStr,
                activeX,
                footerY + 8,
                0xFF94A3B8
        );
    }

    private int drawKeyHint(DrawContext context, String key, String action, int x, int y) {
        int keyW = CustomFont.SMALL.getStringWidth(key) + 6;
        GlassRenderer.drawGlassPill(context, x, y, keyW, 14, 0x30142238, 0x30FFFFFF);
        CustomFont.SMALL.drawString(context, "§b" + key, x + 3, y + 3, 0xFFE2E8F0);
        CustomFont.SMALL.drawString(context, "§7" + action, x + keyW + 4, y + 3, 0xFF94A3B8);
        return keyW + 4 + CustomFont.SMALL.getStringWidth(action) + 10;
    }

    private static String getKeyName(int key) {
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

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();

        // Закрытие по [✕]
        int closeSize = 16;
        int closeX = menuX + menuWidth - closeSize - 12;
        int closeY = menuY + 9;
        if (mouseX >= closeX && mouseX <= closeX + closeSize && mouseY >= closeY && mouseY <= closeY + closeSize) {
            this.close();
            return true;
        }

        // Клик по кнопке [ ◈ Метки ] в шапке
        int titleWidth = CustomFont.BOLD.getStringWidth("My Visuals");
        int chipX = menuX + 28 + titleWidth + 10;
        int chipW = CustomFont.SMALL.getStringWidth("VISION OS") + 12;
        int wpBtnX = chipX + chipW + 12;
        int wpBtnY = menuY + 8;
        int wpBtnW = 68;
        int wpBtnH = 18;
        if (mouseX >= wpBtnX && mouseX <= wpBtnX + wpBtnW && mouseY >= wpBtnY && mouseY <= wpBtnY + wpBtnH) {
            if (this.client != null) {
                this.client.setScreen(new WaypointScreen(this));
            }
            return true;
        }

        // Клик по кнопке [ 🎬 Гифки ] в шапке
        int gifBtnX = wpBtnX + wpBtnW + 8;
        int gifBtnW = 68;
        int gifBtnH = 18;
        if (mouseX >= gifBtnX && mouseX <= gifBtnX + gifBtnW && mouseY >= wpBtnY && mouseY <= wpBtnY + gifBtnH) {
            if (this.client != null) {
                this.client.setScreen(new GifScreen(this));
            }
            return true;
        }

        // Клик по категориям в сайдбаре
        int headerHeight = 36;
        int sidebarY = menuY + headerHeight + 1;
        int catItemY = sidebarY + 12;
        int itemW = categoryWidth - 14;
        int itemH = 28;

        for (ModuleCategory category : ModuleCategory.values()) {
            if (mouseX >= menuX + 7 && mouseX <= menuX + 7 + itemW
                    && mouseY >= catItemY && mouseY <= catItemY + itemH) {
                this.selectedCategory = category;
                this.scrollOffset = 0;
                this.bindingModule = null;
                return true;
            }
            catItemY += 34;
        }

        // Клик по области модулей
        int modulesX = menuX + categoryWidth + 10;
        int modulesY = menuY + headerHeight + 6;
        int modulesWidth = menuWidth - categoryWidth - 18;
        int contentStartY = modulesY + 16;

        String filter = searchField != null ? searchField.getText().trim().toLowerCase() : "";
        List<Module> modules = filter.isEmpty()
                ? ModuleManager.getInstance().getModulesByCategory(selectedCategory)
                : ModuleManager.getInstance().getModules().stream()
                .filter(m -> m.getName().toLowerCase().contains(filter) || m.getDescription().toLowerCase().contains(filter))
                .collect(Collectors.toList());

        int currentY = contentStartY - scrollOffset;

        for (Module module : modules) {
            int cardHeight = 36;

            if (mouseX >= modulesX && mouseX <= modulesX + modulesWidth
                    && mouseY >= currentY && mouseY < currentY + cardHeight) {

                int switchW = 24;
                int switchH = 12;
                int switchX = modulesX + modulesWidth - switchW - 8;

                int gearW = 16;
                int gearH = 16;
                int gearX = switchX - gearW - 8;
                int gearY = currentY + (cardHeight - gearH) / 2;

                boolean clickedGear = !module.getSettings().isEmpty()
                        && mouseX >= gearX && mouseX <= gearX + gearW
                        && mouseY >= gearY && mouseY <= gearY + gearH;

                String keyText = (bindingModule == module) ? "..." : getKeyName(module.getKey());
                int keyW = CustomFont.SMALL.getStringWidth(keyText) + 10;
                int keyH = 15;
                int keyX = switchX - (module.getSettings().isEmpty() ? 0 : 24) - keyW - 8;
                int keyY = currentY + (cardHeight - keyH) / 2;

                boolean clickedKey = mouseX >= keyX && mouseX <= keyX + keyW && mouseY >= keyY && mouseY <= keyY + keyH;

                if (clickedKey) {
                    this.bindingModule = (this.bindingModule == module) ? null : module;
                    return true;
                } else if (clickedGear || button == 1) {
                    module.toggleExpanded();
                    return true;
                } else if (button == 0) {
                    module.toggle();
                    return true;
                }
            }

            if (module.isExpanded()) {
                int settingY = currentY + cardHeight + 6;
                int subPanelX = modulesX + 4;
                int subPanelW = modulesWidth - 8;

                for (Setting<?> setting : module.getSettings()) {
                    if (setting instanceof BooleanSetting boolSetting) {
                        if (mouseX >= subPanelX && mouseX <= subPanelX + subPanelW
                                && mouseY >= settingY && mouseY < settingY + 20) {
                            boolSetting.toggle();
                            return true;
                        }
                        settingY += 20;
                    } else if (setting instanceof SliderSetting slider) {
                        int trackX = subPanelX + 10;
                        int trackY = settingY + 15;
                        int trackW = subPanelW - 20;
                        if (mouseX >= trackX - 4 && mouseX <= trackX + trackW + 4
                                && mouseY >= trackY - 6 && mouseY <= trackY + 10) {
                            this.draggingSlider = slider;
                            this.sliderTrackX = trackX;
                            this.sliderTrackWidth = trackW;
                            slider.setNormalized((mouseX - trackX) / (double) trackW);
                            return true;
                        }
                        settingY += 26;
                    } else if (setting instanceof ModeSetting modeSetting) {
                        if (mouseX >= subPanelX && mouseX <= subPanelX + subPanelW
                                && mouseY >= settingY && mouseY < settingY + 22) {
                            modeSetting.cycle();
                            return true;
                        }
                        settingY += 22;
                    }
                }

                if (module instanceof com.myvisuals.modules.Waypoints) {
                    int btnW = subPanelW - 20;
                    int btnH = 20;
                    int btnX = subPanelX + 10;
                    if (mouseX >= btnX && mouseX <= btnX + btnW && mouseY >= settingY && mouseY <= settingY + btnH) {
                        com.myvisuals.modules.Waypoints.openScreen();
                        return true;
                    }
                }

                if (module instanceof com.myvisuals.modules.GifOverlay) {
                    int btnW = subPanelW - 20;
                    int btnH = 20;
                    int btnX = subPanelX + 10;
                    if (mouseX >= btnX && mouseX <= btnX + btnW && mouseY >= settingY && mouseY <= settingY + btnH) {
                        com.myvisuals.modules.GifOverlay.openScreen();
                        return true;
                    }
                }
            }

            int totalH = cardHeight + (module.isExpanded() ? calculateSettingsHeight(module) : 0);
            currentY += totalH + 5;
        }

        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseReleased(Click click) {
        this.draggingSlider = null;
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        if (this.draggingSlider != null && sliderTrackWidth > 0) {
            double percent = (click.x() - sliderTrackX) / (double) sliderTrackWidth;
            draggingSlider.setNormalized(percent);
            return true;
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        this.scrollOffset -= (int) (verticalAmount * 20);
        if (this.scrollOffset < 0) this.scrollOffset = 0;

        int totalContentHeight = calculateTotalContentHeight();
        int maxScroll = Math.max(0, totalContentHeight - (menuHeight - 80));
        if (this.scrollOffset > maxScroll) this.scrollOffset = maxScroll;

        return true;
    }

    @Override
    public boolean keyPressed(KeyInput keyInput) {
        int key = keyInput.key();

        if (bindingModule != null) {
            if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_BACKSPACE || key == GLFW.GLFW_KEY_DELETE) {
                bindingModule.setKey(0);
            } else {
                bindingModule.setKey(key);
            }
            bindingModule = null;
            return true;
        }

        if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            this.close();
            return true;
        }

        return super.keyPressed(keyInput);
    }

    @Override
    public boolean charTyped(CharInput charInput) {
        return super.charTyped(charInput);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
