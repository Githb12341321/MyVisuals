package com.myvisuals.gui;

import com.myvisuals.gif.GifAnimation;
import com.myvisuals.gif.GifManager;
import com.myvisuals.render.Render2D;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Интерактивный экран выбора и живого предпросмотра GIF-анимаций в стиле VisionOS.
 * Содержит поиск по названию в реальном времени, список гифок с превью,
 * карточку инспектора и кнопку быстрого открытия папки с файлами.
 */
public class GifScreen extends Screen {

    private final Screen parent;
    private final GifManager gifManager = GifManager.getInstance();

    private int panelX, panelY;
    private final int panelWidth = 540;
    private final int panelHeight = 340;

    private TextFieldWidget searchField;
    private int scrollOffset = 0;

    private GifAnimation previewGif = null;
    private String statusMessage = "";
    private int statusMessageColor = 0xFF888888;
    private long statusMessageTime = 0;

    public GifScreen(Screen parent) {
        super(Text.literal("My Visuals GIF Manager"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        CustomFont.init();
        gifManager.init();

        this.panelX = (this.width - panelWidth) / 2;
        this.panelY = (this.height - panelHeight) / 2;

        int barY = panelY + 44;
        int searchX = panelX + 16;
        int searchW = 240;

        searchField = new TextFieldWidget(this.textRenderer, searchX + 6, barY + 4, searchW - 12, 14, Text.literal(""));
        searchField.setMaxLength(32);
        searchField.setPlaceholder(Text.literal("Поиск гифок..."));
        searchField.setDrawsBackground(false);
        searchField.setEditableColor(0xFFFFFFFF);
        this.addDrawableChild(searchField);

        this.previewGif = gifManager.getSelectedGif();
        this.setInitialFocus(searchField);
    }

    private void showStatus(String message, int color) {
        this.statusMessage = message;
        this.statusMessageColor = color;
        this.statusMessageTime = System.currentTimeMillis();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        long time = System.currentTimeMillis();
        int accent = GlassRenderer.getLiquidColor(time, 0.0f);

        // Затемнение заднего фона
        this.renderBackground(context, mouseX, mouseY, delta);

        // Основное окно со стеклом
        GlassRenderer.drawGlassPanel(context, panelX, panelY, panelWidth, panelHeight, 16, time);

        // 1. Шапка (Header)
        CustomFont.BOLD.drawString(context, "🎬", panelX + 16, panelY + 13, accent);
        CustomFont.BOLD.drawString(context, "Библиотека GIF-анимаций", panelX + 32, panelY + 13, 0xFFFFFFFF);

        // Бейдж активной гифки в шапке
        GifAnimation active = gifManager.getSelectedGif();
        String activeName = active != null ? active.getName() : "Нет";
        String badgeText = "● " + activeName;
        int badgeW = CustomFont.SMALL.getStringWidth(badgeText) + 14;
        int badgeX = panelX + 225;
        int badgeY = panelY + 10;
        GlassRenderer.drawGlassPill(context, badgeX, badgeY, badgeW, 16, 0x450A1E32, 0xFF00E5FF);
        CustomFont.SMALL.drawString(context, badgeText, badgeX + 7, badgeY + 4, 0xFF00E5FF);

        // Кнопка закрытия [✕]
        int closeSize = 16;
        int closeX = panelX + panelWidth - closeSize - 12;
        int closeY = panelY + 11;
        boolean closeHover = mouseX >= closeX && mouseX <= closeX + closeSize && mouseY >= closeY && mouseY <= closeY + closeSize;
        if (closeHover) {
            GlassRenderer.drawGlassPill(context, closeX - 2, closeY - 2, closeSize + 4, closeSize + 4, 0x66FF5252, 0xFFFF5252);
            CustomFont.BOLD.drawCenteredString(context, "✕", closeX + closeSize / 2.0f, closeY + 2, 0xFFFFFFFF);
        } else {
            CustomFont.BOLD.drawCenteredString(context, "✕", closeX + closeSize / 2.0f, closeY + 2, 0xFF94A3B8);
        }

        // 2. Панель действий: Поиск + Кнопки Папка и Обновить
        int barY = panelY + 44;
        int searchX = panelX + 16;
        int searchW = 240;
        int barH = 22;

        // Поле поиска
        GlassRenderer.drawGlassPill(context, searchX, barY, searchW, barH, 0x400A1424, searchField.isFocused() ? 0xFF00E5FF : 0x25FFFFFF);

        // Кнопка [ 📁 Папка ]
        int folderBtnX = searchX + searchW + 8;
        int folderBtnW = 86;
        boolean folderHover = mouseX >= folderBtnX && mouseX <= folderBtnX + folderBtnW && mouseY >= barY && mouseY <= barY + barH;
        GlassRenderer.drawGlassPill(context, folderBtnX, barY, folderBtnW, barH, folderHover ? 0x551E3862 : 0x30122036, folderHover ? 0xA000E5FF : 0x3500E5FF);
        CustomFont.BOLD.drawCenteredString(context, "📁 Папка", folderBtnX + folderBtnW / 2.0f, barY + 6, folderHover ? 0xFF00E5FF : 0xFFCBD5E1);

        // Кнопка [ 🔄 Обновить ]
        int reloadBtnX = folderBtnX + folderBtnW + 8;
        int reloadBtnW = 94;
        boolean reloadHover = mouseX >= reloadBtnX && mouseX <= reloadBtnX + reloadBtnW && mouseY >= barY && mouseY <= barY + barH;
        GlassRenderer.drawGlassPill(context, reloadBtnX, barY, reloadBtnW, barH, reloadHover ? 0x551E3862 : 0x30122036, reloadHover ? 0xA07C4DFF : 0x357C4DFF);
        CustomFont.BOLD.drawCenteredString(context, "🔄 Обновить", reloadBtnX + reloadBtnW / 2.0f, barY + 6, reloadHover ? 0xFFB388FF : 0xFFCBD5E1);

        // 3. Контентная зона: Слева сетка гифок, Справа большой предпросмотр
        int contentY = barY + barH + 10;
        int leftW = 320;
        int listH = panelHeight - 124;

        renderGifList(context, panelX + 16, contentY, leftW, listH, mouseX, mouseY, time);
        renderPreviewPanel(context, panelX + 16 + leftW + 12, contentY, panelWidth - leftW - 44, listH, mouseX, mouseY, time);

        // 4. Подвал (Footer)
        int footerY = panelY + panelHeight - 30;
        int backBtnX = panelX + 16;
        int backBtnW = 75;
        int backBtnH = 20;
        boolean backHover = mouseX >= backBtnX && mouseX <= backBtnX + backBtnW && mouseY >= footerY && mouseY <= footerY + backBtnH;
        GlassRenderer.drawGlassPill(context, backBtnX, footerY, backBtnW, backBtnH, backHover ? 0x551E293B : 0x33101A28, backHover ? 0x80FFFFFF : 0x20FFFFFF);
        CustomFont.BOLD.drawCenteredString(context, "‹ Назад", backBtnX + backBtnW / 2.0f, footerY + 4, backHover ? 0xFFFFFFFF : 0xFFCBD5E1);

        // Статусное сообщение
        if (!statusMessage.isEmpty() && (time - statusMessageTime < 3500)) {
            CustomFont.SMALL.drawString(context, statusMessage, backBtnX + backBtnW + 14, footerY + 6, statusMessageColor);
        } else {
            CustomFont.SMALL.drawString(context, "§8Кликните по гифке для выбора • Перетаскивайте мышью на HUD (клавиша T)", backBtnX + backBtnW + 14, footerY + 6, 0xFF64748B);
        }

        // Счетчик
        List<GifAnimation> allGifs = gifManager.getGifs();
        CustomFont.SMALL.drawString(context, "§7Всего: §f" + allGifs.size(), panelX + panelWidth - 75, footerY + 6, 0xFF94A3B8);

        super.render(context, mouseX, mouseY, delta);
    }

    private void renderGifList(DrawContext context, int listX, int listY, int listW, int listH, int mouseX, int mouseY, long time) {
        GlassRenderer.drawRoundedRect(context, listX, listY, listW, listH, 10, 0x25060C18);
        GlassRenderer.drawRoundedOutline(context, listX, listY, listW, listH, 10, 0x18FFFFFF, 0x08FFFFFF);

        String query = searchField != null ? searchField.getText() : "";
        List<GifAnimation> gifs = gifManager.searchGifs(query);

        if (gifs.isEmpty()) {
            CustomFont.REGULAR.drawCenteredString(context, "Гифки не найдены.", listX + listW / 2.0f, listY + 50, 0xFF64748B);
            CustomFont.SMALL.drawCenteredString(context, "Поместите .gif файлы в папку или измените запрос", listX + listW / 2.0f, listY + 66, 0xFF475569);
            return;
        }

        int rowH = 44;
        int totalH = gifs.size() * (rowH + 6);
        int maxScroll = Math.max(0, totalH - listH);
        if (scrollOffset > maxScroll) scrollOffset = maxScroll;

        Render2D.pushScissor(context, listX, listY + 2, listW, listH - 4);

        int currentY = listY + 6 - scrollOffset;
        GifAnimation active = gifManager.getSelectedGif();

        for (GifAnimation gif : gifs) {
            if (currentY + rowH >= listY && currentY <= listY + listH) {
                boolean isSelected = active != null && active.getId().equalsIgnoreCase(gif.getId());
                boolean isHovered = mouseX >= listX + 6 && mouseX <= listX + listW - 6 && mouseY >= currentY && mouseY <= currentY + rowH;

                int cardBg = isSelected ? 0x60163354 : (isHovered ? 0x50122238 : 0x300C1626);
                int cardBorder = isSelected ? 0xFF00E5FF : (isHovered ? 0x6000E5FF : 0x1AFFFFFF);

                GlassRenderer.drawRoundedRect(context, listX + 6, currentY, listW - 12, rowH, 8, cardBg);
                GlassRenderer.drawRoundedOutline(context, listX + 6, currentY, listW - 12, rowH, 8, cardBorder, Render2D.modifyAlpha(cardBorder, 0.4f));

                // 1. Анимированная миниатюра слева (34x34)
                int thumbSize = 34;
                int thumbX = listX + 11;
                int thumbY = currentY + 5;
                GlassRenderer.drawRoundedRect(context, thumbX, thumbY, thumbSize, thumbSize, 6, 0x40000000);
                gif.draw(context, thumbX + 1, thumbY + 1, thumbSize - 2, thumbSize - 2, time, 1.0f, 0xFFFFFFFF);

                // 2. Текстовая информация
                int textX = thumbX + thumbSize + 8;
                int titleColor = isSelected ? 0xFF00E5FF : (isHovered ? 0xFFFFFFFF : 0xFFE2E8F0);
                CustomFont.BOLD.drawString(context, gif.getName(), textX, currentY + 8, titleColor);

                String details = gif.getWidth() + "x" + gif.getHeight() + " • " + gif.getFrameCount() + " кадров";
                CustomFont.SMALL.drawString(context, details, textX, currentY + 22, 0xFF94A3B8);

                // 3. Бейдж справа
                if (isSelected) {
                    int checkW = 60;
                    int checkX = listX + listW - checkW - 14;
                    int checkY = currentY + 14;
                    GlassRenderer.drawGlassPill(context, checkX, checkY, checkW, 16, 0x450A3020, 0xFF00E676);
                    CustomFont.SMALL.drawCenteredString(context, "✓ Выбрана", checkX + checkW / 2.0f, checkY + 4, 0xFF00E676);
                } else if (isHovered) {
                    int pickW = 54;
                    int pickX = listX + listW - pickW - 14;
                    int pickY = currentY + 14;
                    GlassRenderer.drawGlassPill(context, pickX, pickY, pickW, 16, 0x45163050, 0xFF00E5FF);
                    CustomFont.SMALL.drawCenteredString(context, "Выбрать", pickX + pickW / 2.0f, pickY + 4, 0xFF00E5FF);
                }
            }
            currentY += rowH + 6;
        }

        Render2D.popScissor(context);
    }

    private void renderPreviewPanel(DrawContext context, int panelX, int panelY, int panelW, int panelH, int mouseX, int mouseY, long time) {
        GlassRenderer.drawRoundedRect(context, panelX, panelY, panelW, panelH, 10, 0x25060C18);
        GlassRenderer.drawRoundedOutline(context, panelX, panelY, panelW, panelH, 10, 0x18FFFFFF, 0x08FFFFFF);

        GifAnimation current = previewGif != null ? previewGif : gifManager.getSelectedGif();
        if (current == null) {
            CustomFont.REGULAR.drawCenteredString(context, "Нет предпросмотра", panelX + panelW / 2.0f, panelY + panelH / 2.0f, 0xFF64748B);
            return;
        }

        // Заголовок карточки
        CustomFont.BOLD.drawCenteredString(context, "ПРЕДПРОСМОТР", panelX + panelW / 2.0f, panelY + 10, 0xFF94A3B8);

        // Окно большой живой анимации
        int boxSize = 104;
        int boxX = panelX + (panelW - boxSize) / 2;
        int boxY = panelY + 28;

        GlassRenderer.drawRoundedRect(context, boxX, boxY, boxSize, boxSize, 12, 0x45000000);
        GlassRenderer.drawRoundedOutline(context, boxX, boxY, boxSize, boxSize, 12, 0x3000E5FF, 0x157C4DFF);

        // Отрисовка гифки в окне
        current.draw(context, boxX + 4, boxY + 4, boxSize - 8, boxSize - 8, time, 1.0f, 0xFFFFFFFF);

        // Название и детали гифки
        int infoY = boxY + boxSize + 10;
        CustomFont.BOLD.drawCenteredString(context, current.getName(), panelX + panelW / 2.0f, infoY, 0xFFFFFFFF);

        String resStr = "§7Разрешение: §f" + current.getWidth() + "x" + current.getHeight();
        CustomFont.SMALL.drawCenteredString(context, resStr, panelX + panelW / 2.0f, infoY + 16, 0xFFCBD5E1);

        String durStr = "§7Длительность: §f" + current.getTotalDurationMs() + "ms (" + current.getFrameCount() + " к.)";
        CustomFont.SMALL.drawCenteredString(context, durStr, panelX + panelW / 2.0f, infoY + 28, 0xFFCBD5E1);

        // Кнопка [ ✓ Сделать активной ]
        int btnW = panelW - 24;
        int btnH = 22;
        int btnX = panelX + 12;
        int btnY = panelY + panelH - btnH - 12;

        boolean isAlreadyActive = gifManager.getSelectedGif() != null && gifManager.getSelectedGif().getId().equalsIgnoreCase(current.getId());
        boolean btnHover = mouseX >= btnX && mouseX <= btnX + btnW && mouseY >= btnY && mouseY <= btnY + btnH;

        int btnBg = isAlreadyActive ? 0x450A3020 : (btnHover ? 0x6000E5FF : 0x3500E5FF);
        int btnBorder = isAlreadyActive ? 0xFF00E676 : (btnHover ? 0xFF00E5FF : 0x8000E5FF);

        GlassRenderer.drawGlassPill(context, btnX, btnY, btnW, btnH, btnBg, btnBorder);
        String btnText = isAlreadyActive ? "✓ Активна на экране" : "Сделать активной";
        CustomFont.BOLD.drawCenteredString(context, btnText, btnX + btnW / 2.0f, btnY + 6, isAlreadyActive ? 0xFF00E676 : 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();

        // 1. Закрытие по [✕]
        int closeSize = 16;
        int closeX = panelX + panelWidth - closeSize - 12;
        int closeY = panelY + 11;
        if (mouseX >= closeX && mouseX <= closeX + closeSize && mouseY >= closeY && mouseY <= closeY + closeSize) {
            this.close();
            return true;
        }

        int barY = panelY + 44;
        int barH = 22;
        int searchX = panelX + 16;
        int searchW = 240;

        // 2. Кнопка [ 📁 Папка ]
        int folderBtnX = searchX + searchW + 8;
        int folderBtnW = 86;
        if (mouseX >= folderBtnX && mouseX <= folderBtnX + folderBtnW && mouseY >= barY && mouseY <= barY + barH) {
            gifManager.openGifsFolder();
            showStatus("Папка с гифками открыта в Проводнике!", 0xFF00E5FF);
            return true;
        }

        // 3. Кнопка [ 🔄 Обновить ]
        int reloadBtnX = folderBtnX + folderBtnW + 8;
        int reloadBtnW = 94;
        if (mouseX >= reloadBtnX && mouseX <= reloadBtnX + reloadBtnW && mouseY >= barY && mouseY <= barY + barH) {
            gifManager.reloadGifs();
            showStatus("Список гифок успешно обновлен!", 0xFFB388FF);
            return true;
        }

        // 4. Клик по кнопке [‹ Назад] в футере
        int footerY = panelY + panelHeight - 30;
        int backBtnX = panelX + 16;
        int backBtnW = 75;
        int backBtnH = 20;
        if (mouseX >= backBtnX && mouseX <= backBtnX + backBtnW && mouseY >= footerY && mouseY <= footerY + backBtnH) {
            this.close();
            return true;
        }

        // 5. Клик по кнопке [ Сделать активной ] в правой панели
        int contentY = barY + barH + 10;
        int leftW = 320;
        int panelW = panelWidth - leftW - 44;
        int rightX = panelX + 16 + leftW + 12;
        int btnW = panelW - 24;
        int btnH = 22;
        int btnX = rightX + 12;
        int btnY = contentY + (panelHeight - 124) - btnH - 12;
        if (mouseX >= btnX && mouseX <= btnX + btnW && mouseY >= btnY && mouseY <= btnY + btnH) {
            if (previewGif != null) {
                gifManager.setSelectedGif(previewGif);
                showStatus("Гифка \"" + previewGif.getName() + "\" выбрана для HUD!", 0xFF00E676);
                return true;
            }
        }

        // 6. Клик по элементу списка гифок
        int listX = panelX + 16;
        int listY = contentY;
        int listH = panelHeight - 124;
        if (mouseX >= listX && mouseX <= listX + leftW && mouseY >= listY && mouseY <= listY + listH) {
            String query = searchField != null ? searchField.getText() : "";
            List<GifAnimation> gifs = gifManager.searchGifs(query);
            int rowH = 44;
            int currentY = listY + 6 - scrollOffset;

            for (GifAnimation gif : gifs) {
                if (mouseY >= currentY && mouseY <= currentY + rowH) {
                    this.previewGif = gif;
                    gifManager.setSelectedGif(gif);
                    showStatus("Гифка \"" + gif.getName() + "\" выбрана!", 0xFF00E676);
                    return true;
                }
                currentY += rowH + 6;
            }
        }

        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        this.scrollOffset -= (int) (verticalAmount * 22);
        if (this.scrollOffset < 0) this.scrollOffset = 0;

        String query = searchField != null ? searchField.getText() : "";
        List<GifAnimation> gifs = gifManager.searchGifs(query);
        int totalH = gifs.size() * 50;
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
