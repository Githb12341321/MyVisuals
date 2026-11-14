package com.myvisuals.gui;

import com.myvisuals.alt.AltAccount;
import com.myvisuals.alt.AltManager;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class AltManagerScreen extends Screen {

    private final Screen parent;
    private final AltManager altManager = AltManager.getInstance();

    private int panelX, panelY;
    private final int panelWidth = 480;
    private final int panelHeight = 320;

    private TextFieldWidget usernameField;
    private int scrollOffset = 0;
    private AltAccount selectedAccount = null;

    private String statusMessage = "";
    private int statusMessageColor = 0xFF888888;
    private long statusMessageTime = 0;

    public AltManagerScreen(Screen parent) {
        super(Text.literal("My Visuals Alt Manager"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        CustomFont.init();
        altManager.load();

        this.panelX = (this.width - panelWidth) / 2;
        this.panelY = (this.height - panelHeight) / 2;

        int inputX = panelX + 16;
        int inputY = panelY + 45;
        int inputW = 210;

        usernameField = new TextFieldWidget(this.textRenderer, inputX + 8, inputY + 4, inputW - 16, 16, Text.literal(""));
        usernameField.setMaxLength(32);
        usernameField.setPlaceholder(Text.literal("Введите никнейм..."));
        usernameField.setDrawsBackground(false);
        usernameField.setEditableColor(0xFFFFFFFF);
        usernameField.setUneditableColor(0xFF888888);
        this.addDrawableChild(usernameField);
        this.setInitialFocus(usernameField);
    }

    private void showStatus(String message, int color) {
        this.statusMessage = message;
        this.statusMessageColor = color;
        this.statusMessageTime = System.currentTimeMillis();
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Управляем слоем стекла самостоятельно
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        long time = System.currentTimeMillis();

        // 1. Темный атмосферный фон
        context.fill(0, 0, this.width, this.height, 0x55030712);

        // 2. Основная панель
        GlassRenderer.drawGlassPanel(context, panelX, panelY, panelWidth, panelHeight, 16, time);

        // 3. Шапка окна
        renderHeader(context, mouseX, mouseY, time);

        // 4. Панель добавления нового аккаунта
        renderInputBar(context, mouseX, mouseY);

        // 5. Разделитель
        context.fill(panelX + 16, panelY + 77, panelX + panelWidth - 16, panelY + 78, 0x1AFFFFFF);

        // 6. Список сохраненных аккаунтов
        renderAccountsList(context, mouseX, mouseY);

        // 7. Подвал
        renderFooter(context, mouseX, mouseY);

        // Отрисовка текстового поля (курсор и текст)
        super.render(context, mouseX, mouseY, delta);
    }

    private void renderHeader(DrawContext context, int mouseX, int mouseY, long time) {
        int liquidAccent = GlassRenderer.getLiquidColor(time, 0.0f);
        CustomFont.BOLD.drawString(context, "✦", panelX + 16, panelY + 13, liquidAccent);
        CustomFont.BOLD.drawString(context, "Alt Manager", panelX + 30, panelY + 13, 0xFFFFFFFF);

        // Бейдж текущего активного аккаунта
        String current = altManager.getCurrentUsername();
        String badgeText = "● " + current;
        int badgeW = CustomFont.SMALL.getStringWidth(badgeText) + 16;
        int badgeX = panelX + panelWidth - badgeW - 38;
        int badgeY = panelY + 10;

        GlassRenderer.drawGlassPill(context, badgeX, badgeY, badgeW, 18, 0x3012243A, 0x5500E5FF);
        CustomFont.SMALL.drawString(context, "§a● §f" + current, badgeX + 8, badgeY + 4, 0xFFFFFFFF);

        // Кнопка закрытия [✕]
        int closeSize = 16;
        int closeX = panelX + panelWidth - closeSize - 12;
        int closeY = panelY + 11;
        boolean closeHover = mouseX >= closeX && mouseX <= closeX + closeSize && mouseY >= closeY && mouseY <= closeY + closeSize;

        if (closeHover) {
            GlassRenderer.drawGlassPill(context, closeX, closeY, closeSize, closeSize, 0x70FF5252, 0xFFFF5252);
            CustomFont.BOLD.drawCenteredString(context, "✕", closeX + closeSize / 2.0f, closeY + 2, 0xFFFFFFFF);
        } else {
            GlassRenderer.drawGlassPill(context, closeX, closeY, closeSize, closeSize, 0x25142238, 0x25FFFFFF);
            CustomFont.BOLD.drawCenteredString(context, "✕", closeX + closeSize / 2.0f, closeY + 2, 0xFF94A3B8);
        }
    }

    private void renderInputBar(DrawContext context, int mouseX, int mouseY) {
        int inputX = panelX + 16;
        int inputY = panelY + 43;
        int inputW = 210;
        int inputH = 24;

        // Фон поля ввода никнейма
        int borderCol = usernameField != null && usernameField.isFocused() ? 0x8000E5FF : 0x30FFFFFF;
        GlassRenderer.drawGlassPill(context, inputX, inputY, inputW, inputH, 0x350F1B2E, borderCol);

        // Кнопка "+ Войти / Добавить"
        int addBtnX = inputX + inputW + 10;
        int addBtnW = 110;
        int addBtnH = 24;
        boolean addHover = mouseX >= addBtnX && mouseX <= addBtnX + addBtnW && mouseY >= inputY && mouseY <= inputY + addBtnH;

        int addBg = addHover ? 0x501D3862 : 0x3514243C;
        int addBorder = addHover ? 0xB000E5FF : 0x5000E5FF;
        GlassRenderer.drawGlassPill(context, addBtnX, inputY, addBtnW, addBtnH, addBg, addBorder);
        CustomFont.BOLD.drawCenteredString(context, "✦ Войти", addBtnX + addBtnW / 2.0f, inputY + 6, addHover ? 0xFF00E5FF : 0xFFFFFFFF);

        // Кнопка "🎲 Рандом"
        int randBtnX = addBtnX + addBtnW + 8;
        int randBtnW = 105;
        int randBtnH = 24;
        boolean randHover = mouseX >= randBtnX && mouseX <= randBtnX + randBtnW && mouseY >= inputY && mouseY <= inputY + randBtnH;

        int randBg = randHover ? 0x502D2052 : 0x351A1838;
        int randBorder = randHover ? 0xB0B388FF : 0x457C4DFF;
        GlassRenderer.drawGlassPill(context, randBtnX, inputY, randBtnW, randBtnH, randBg, randBorder);
        CustomFont.BOLD.drawCenteredString(context, "🎲 Рандом", randBtnX + randBtnW / 2.0f, inputY + 6, randHover ? 0xFFB388FF : 0xFFE2E8F0);
    }

    private void renderAccountsList(DrawContext context, int mouseX, int mouseY) {
        int listX = panelX + 16;
        int listY = panelY + 84;
        int listW = panelWidth - 32;
        int listH = panelHeight - 124;

        List<AltAccount> accounts = altManager.getAccounts();
        String currentNick = altManager.getCurrentUsername();

        context.enableScissor(listX, listY, listX + listW, listY + listH);

        int itemH = 32;
        int spacing = 5;
        int currentY = listY - scrollOffset;

        if (accounts.isEmpty()) {
            CustomFont.REGULAR.drawCenteredString(context, "Список аккаунтов пуст. Введите никнейм выше!", listX + listW / 2.0f, listY + 50, 0xFF64748B);
        }

        for (int i = 0; i < accounts.size(); i++) {
            AltAccount account = accounts.get(i);
            int rowY = currentY + i * (itemH + spacing);

            if (rowY + itemH >= listY && rowY <= listY + listH) {
                boolean hovered = mouseX >= listX && mouseX <= listX + listW && mouseY >= rowY && mouseY <= rowY + itemH;
                boolean isCurrent = account.getUsername() != null && account.getUsername().equalsIgnoreCase(currentNick);
                boolean isSelected = account.equals(selectedAccount);

                int cardBgTop = isCurrent ? 0x551B3858 : (isSelected ? 0x45253855 : (hovered ? 0x40182A45 : 0x2A101C2E));
                int cardBgBottom = isCurrent ? 0x65152A42 : (isSelected ? 0x551E2D44 : (hovered ? 0x45121F33 : 0x200C1625));
                int cardBorderTop = isCurrent ? 0xA000E676 : (hovered ? 0x7500E5FF : 0x25FFFFFF);
                int cardBorderBottom = isCurrent ? 0x4500E676 : (hovered ? 0x3500E5FF : 0x10FFFFFF);

                GlassRenderer.drawRoundedGradientRect(context, listX, rowY, listW, itemH, 8, cardBgTop, cardBgBottom);
                GlassRenderer.drawRoundedOutline(context, listX, rowY, listW, itemH, 8, cardBorderTop, cardBorderBottom);

                // Аватарка (круг со стилизованной первой буквой)
                int avSize = 22;
                int avX = listX + 6;
                int avY = rowY + 5;
                int avRadius = avSize / 2;
                int avBg = isCurrent ? 0x5000E676 : 0x301D3557;
                GlassRenderer.drawRoundedRect(context, avX, avY, avSize, avSize, avRadius, avBg);
                GlassRenderer.drawRoundedOutline(context, avX, avY, avSize, avSize, avRadius, isCurrent ? 0x9000E676 : 0x35FFFFFF, 0x15FFFFFF);

                String initial = account.getUsername() != null && !account.getUsername().isEmpty() ? account.getUsername().substring(0, 1).toUpperCase() : "?";
                CustomFont.BOLD.drawCenteredString(context, initial, avX + avSize / 2.0f, avY + 4, isCurrent ? 0xFF00E676 : 0xFF00E5FF);

                // Никнейм
                CustomFont.BOLD.drawString(context, account.getUsername(), listX + 36, rowY + 6, isCurrent ? 0xFF00E676 : 0xFFFFFFFF);

                // Статус
                String status = isCurrent ? "§a● Активен" : "§7Офлайн";
                CustomFont.SMALL.drawString(context, status, listX + 36, rowY + 18, 0xFF94A3B8);

                // Кнопка "Войти" на карточке (если не активен)
                if (!isCurrent) {
                    int logBtnW = 55;
                    int logBtnH = 20;
                    int logBtnX = listX + listW - logBtnW - 32;
                    int logBtnY = rowY + 6;
                    boolean logHover = mouseX >= logBtnX && mouseX <= logBtnX + logBtnW && mouseY >= logBtnY && mouseY <= logBtnY + logBtnH;

                    GlassRenderer.drawGlassPill(context, logBtnX, logBtnY, logBtnW, logBtnH, logHover ? 0x501D3862 : 0x3014243C, logHover ? 0x9000E5FF : 0x3500E5FF);
                    CustomFont.SMALL.drawCenteredString(context, "Войти", logBtnX + logBtnW / 2.0f, logBtnY + 5, logHover ? 0xFF00E5FF : 0xFFE2E8F0);
                }

                // Кнопка удаления [✕]
                int delSize = 20;
                int delX = listX + listW - delSize - 6;
                int delY = rowY + 6;
                boolean delHover = mouseX >= delX && mouseX <= delX + delSize && mouseY >= delY && mouseY <= delY + delSize;

                if (delHover) {
                    GlassRenderer.drawGlassPill(context, delX, delY, delSize, delSize, 0x70FF5252, 0xFFFF5252);
                    CustomFont.BOLD.drawCenteredString(context, "✕", delX + delSize / 2.0f, delY + 4, 0xFFFFFFFF);
                } else {
                    GlassRenderer.drawGlassPill(context, delX, delY, delSize, delSize, 0x20142238, 0x1AFFFFFF);
                    CustomFont.BOLD.drawCenteredString(context, "✕", delX + delSize / 2.0f, delY + 4, 0xFF64748B);
                }
            }
        }

        context.disableScissor();
    }

    private void renderFooter(DrawContext context, int mouseX, int mouseY) {
        int footerY = panelY + panelHeight - 30;
        context.fill(panelX + 1, footerY, panelX + panelWidth - 1, footerY + 1, 0x16FFFFFF);

        // Кнопка [‹ Назад]
        int backBtnX = panelX + 16;
        int backBtnY = footerY + 5;
        int backBtnW = 75;
        int backBtnH = 20;
        boolean backHover = mouseX >= backBtnX && mouseX <= backBtnX + backBtnW && mouseY >= backBtnY && mouseY <= backBtnY + backBtnH;

        GlassRenderer.drawGlassPill(context, backBtnX, backBtnY, backBtnW, backBtnH, backHover ? 0x501E3250 : 0x30142238, backHover ? 0x70FFFFFF : 0x30FFFFFF);
        CustomFont.BOLD.drawCenteredString(context, "‹ Назад", backBtnX + backBtnW / 2.0f, backBtnY + 4, backHover ? 0xFFFFFFFF : 0xFFCBD5E1);

        // Статусное сообщение или подсказка
        long now = System.currentTimeMillis();
        if (now - statusMessageTime < 3500 && !statusMessage.isEmpty()) {
            CustomFont.SMALL.drawString(context, statusMessage, backBtnX + backBtnW + 14, footerY + 8, statusMessageColor);
        } else {
            CustomFont.SMALL.drawString(context, "§8Двойной клик по аккаунту для быстрого входа", backBtnX + backBtnW + 14, footerY + 8, 0xFF64748B);
        }

        // Счетчик
        int count = altManager.getAccounts().size();
        CustomFont.SMALL.drawString(context, "§7Всего: §f" + count, panelX + panelWidth - 75, footerY + 8, 0xFF94A3B8);
    }

    private void handleLoginOrAdd() {
        if (usernameField == null) return;
        String nick = usernameField.getText().trim();
        if (nick.isEmpty()) {
            showStatus("Введите корректный никнейм!", 0xFFFF5252);
            return;
        }

        boolean success = altManager.login(nick);
        if (success) {
            showStatus("Успешный вход: " + nick, 0xFF00E676);
            usernameField.setText("");
        } else {
            showStatus("Ошибка при смене аккаунта!", 0xFFFF5252);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();

        // Закрытие по [✕] в шапке
        int closeSize = 16;
        int closeX = panelX + panelWidth - closeSize - 12;
        int closeY = panelY + 11;
        if (mouseX >= closeX && mouseX <= closeX + closeSize && mouseY >= closeY && mouseY <= closeY + closeSize) {
            this.close();
            return true;
        }

        // Кнопка [‹ Назад]
        int footerY = panelY + panelHeight - 30;
        int backBtnX = panelX + 16;
        int backBtnY = footerY + 5;
        int backBtnW = 75;
        int backBtnH = 20;
        if (mouseX >= backBtnX && mouseX <= backBtnX + backBtnW && mouseY >= backBtnY && mouseY <= backBtnY + backBtnH) {
            this.close();
            return true;
        }

        // Кнопка "+ Войти / Добавить"
        int inputX = panelX + 16;
        int inputY = panelY + 43;
        int inputW = 210;
        int addBtnX = inputX + inputW + 10;
        int addBtnW = 110;
        int addBtnH = 24;
        if (mouseX >= addBtnX && mouseX <= addBtnX + addBtnW && mouseY >= inputY && mouseY <= inputY + addBtnH) {
            handleLoginOrAdd();
            return true;
        }

        // Кнопка "🎲 Рандом"
        int randBtnX = addBtnX + addBtnW + 8;
        int randBtnW = 105;
        int randBtnH = 24;
        if (mouseX >= randBtnX && mouseX <= randBtnX + randBtnW && mouseY >= inputY && mouseY <= inputY + randBtnH) {
            String randomNick = altManager.generateRandomNick();
            if (usernameField != null) {
                usernameField.setText(randomNick);
            }
            return true;
        }

        // Клики по элементам списка аккаунтов
        int listX = panelX + 16;
        int listY = panelY + 84;
        int listW = panelWidth - 32;
        int listH = panelHeight - 124;

        if (mouseX >= listX && mouseX <= listX + listW && mouseY >= listY && mouseY <= listY + listH) {
            List<AltAccount> accounts = altManager.getAccounts();
            int itemH = 32;
            int spacing = 5;
            int currentY = listY - scrollOffset;
            String currentNick = altManager.getCurrentUsername();

            for (int i = 0; i < accounts.size(); i++) {
                AltAccount account = accounts.get(i);
                int rowY = currentY + i * (itemH + spacing);

                if (mouseY >= rowY && mouseY <= rowY + itemH) {
                    boolean isCurrent = account.getUsername() != null && account.getUsername().equalsIgnoreCase(currentNick);

                    // Проверка клика по кнопке удаления [✕]
                    int delSize = 20;
                    int delX = listX + listW - delSize - 6;
                    int delY = rowY + 6;
                    if (mouseX >= delX && mouseX <= delX + delSize && mouseY >= delY && mouseY <= delY + delSize) {
                        altManager.removeAccount(account);
                        showStatus("Аккаунт удален: " + account.getUsername(), 0xFFFF5252);
                        return true;
                    }

                    // Проверка клика по кнопке "Войти" на карточке
                    if (!isCurrent) {
                        int logBtnW = 55;
                        int logBtnH = 20;
                        int logBtnX = listX + listW - logBtnW - 32;
                        int logBtnY = rowY + 6;
                        if (mouseX >= logBtnX && mouseX <= logBtnX + logBtnW && mouseY >= logBtnY && mouseY <= logBtnY + logBtnH) {
                            altManager.login(account.getUsername());
                            showStatus("Вход выполнен: " + account.getUsername(), 0xFF00E676);
                            return true;
                        }
                    }

                    // Выбор или двойной клик для быстрого входа
                    this.selectedAccount = account;
                    if (doubled) {
                        altManager.login(account.getUsername());
                        showStatus("Вход выполнен: " + account.getUsername(), 0xFF00E676);
                    }
                    return true;
                }
            }
        }

        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        this.scrollOffset -= (int) (verticalAmount * 20);
        if (this.scrollOffset < 0) this.scrollOffset = 0;

        int totalH = altManager.getAccounts().size() * 37;
        int listH = panelHeight - 124;
        int maxScroll = Math.max(0, totalH - listH);
        if (this.scrollOffset > maxScroll) this.scrollOffset = maxScroll;

        return true;
    }

    @Override
    public boolean keyPressed(KeyInput keyInput) {
        if (keyInput.key() == GLFW.GLFW_KEY_ESCAPE) {
            this.close();
            return true;
        }
        if (keyInput.key() == GLFW.GLFW_KEY_ENTER) {
            handleLoginOrAdd();
            return true;
        }
        return super.keyPressed(keyInput);
    }

    @Override
    public boolean charTyped(CharInput charInput) {
        return super.charTyped(charInput);
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
