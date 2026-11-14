package com.myvisuals.gui;

import com.myvisuals.waypoint.Waypoint;
import com.myvisuals.waypoint.WaypointManager;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class WaypointScreen extends Screen {

    private final Screen parent;
    private final WaypointManager waypointManager = WaypointManager.getInstance();

    private int panelX, panelY;
    private final int panelWidth = 500;
    private final int panelHeight = 330;

    private TextFieldWidget nameField;
    private TextFieldWidget xField;
    private TextFieldWidget zField;

    private int scrollOffset = 0;

    private String statusMessage = "";
    private int statusMessageColor = 0xFF888888;
    private long statusMessageTime = 0;

    public WaypointScreen(Screen parent) {
        super(Text.literal("My Visuals Waypoints Menu"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        CustomFont.init();
        waypointManager.load();

        this.panelX = (this.width - panelWidth) / 2;
        this.panelY = (this.height - panelHeight) / 2;

        int inputY = panelY + 44;

        // Поле ввода Названия
        int nameX = panelX + 16;
        int nameW = 125;
        nameField = new TextFieldWidget(this.textRenderer, nameX + 6, inputY + 4, nameW - 12, 14, Text.literal(""));
        nameField.setMaxLength(24);
        nameField.setPlaceholder(Text.literal("Название..."));
        nameField.setDrawsBackground(false);
        nameField.setEditableColor(0xFFFFFFFF);
        this.addDrawableChild(nameField);

        // Поле ввода координаты X
        int xX = nameX + nameW + 6;
        int xW = 65;
        xField = new TextFieldWidget(this.textRenderer, xX + 6, inputY + 4, xW - 12, 14, Text.literal(""));
        xField.setMaxLength(10);
        xField.setPlaceholder(Text.literal("X..."));
        xField.setDrawsBackground(false);
        xField.setEditableColor(0xFF00E5FF);
        this.addDrawableChild(xField);

        // Поле ввода координаты Z
        int zX = xX + xW + 6;
        int zW = 65;
        zField = new TextFieldWidget(this.textRenderer, zX + 6, inputY + 4, zW - 12, 14, Text.literal(""));
        zField.setMaxLength(10);
        zField.setPlaceholder(Text.literal("Z..."));
        zField.setDrawsBackground(false);
        zField.setEditableColor(0xFF00E5FF);
        this.addDrawableChild(zField);

        this.setInitialFocus(nameField);
    }

    private void showStatus(String message, int color) {
        this.statusMessage = message;
        this.statusMessageColor = color;
        this.statusMessageTime = System.currentTimeMillis();
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Управляем фоном самостоятельно
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        long time = System.currentTimeMillis();

        // 1. Темный атмосферный фон
        context.fill(0, 0, this.width, this.height, 0x55020408);

        // 2. Основная панель
        GlassRenderer.drawGlassPanel(context, panelX, panelY, panelWidth, panelHeight, 18, time);

        // 3. Шапка окна
        renderHeader(context, mouseX, mouseY, time);

        // 4. Панель добавления (поля Name, X, Z и кнопки)
        renderInputBar(context, mouseX, mouseY);

        // 5. Разделитель
        context.fill(panelX + 16, panelY + 76, panelX + panelWidth - 16, panelY + 77, 0x1AFFFFFF);

        // 6. Список сохраненных точек
        renderWaypointsList(context, mouseX, mouseY);

        // 7. Подвал
        renderFooter(context, mouseX, mouseY);

        super.render(context, mouseX, mouseY, delta);
    }

    private void renderHeader(DrawContext context, int mouseX, int mouseY, long time) {
        int liquidAccent = GlassRenderer.getLiquidColor(time, 0.0f);
        CustomFont.BOLD.drawString(context, "◈", panelX + 16, panelY + 13, liquidAccent);
        CustomFont.BOLD.drawString(context, "Путевые точки (Waypoints)", panelX + 30, panelY + 13, 0xFFFFFFFF);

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
        int inputY = panelY + 43;
        int inputH = 22;

        // Поле Имя
        int nameX = panelX + 16;
        int nameW = 125;
        int nameBorder = (nameField != null && nameField.isFocused()) ? 0x8000E5FF : 0x25FFFFFF;
        GlassRenderer.drawGlassPill(context, nameX, inputY, nameW, inputH, 0x300D1626, nameBorder);

        // Поле X
        int xX = nameX + nameW + 6;
        int xW = 65;
        int xBorder = (xField != null && xField.isFocused()) ? 0x8000E5FF : 0x25FFFFFF;
        GlassRenderer.drawGlassPill(context, xX, inputY, xW, inputH, 0x300D1626, xBorder);

        // Поле Z
        int zX = xX + xW + 6;
        int zW = 65;
        int zBorder = (zField != null && zField.isFocused()) ? 0x8000E5FF : 0x25FFFFFF;
        GlassRenderer.drawGlassPill(context, zX, inputY, zW, inputH, 0x300D1626, zBorder);

        // Кнопка "📍 Мои"
        int myBtnX = zX + zW + 6;
        int myBtnW = 60;
        boolean myHover = mouseX >= myBtnX && mouseX <= myBtnX + myBtnW && mouseY >= inputY && mouseY <= inputY + inputH;
        GlassRenderer.drawGlassPill(context, myBtnX, inputY, myBtnW, inputH, myHover ? 0x451D3862 : 0x25122036, myHover ? 0x9000E5FF : 0x3500E5FF);
        CustomFont.BOLD.drawCenteredString(context, "📍 Мои", myBtnX + myBtnW / 2.0f, inputY + 5, myHover ? 0xFF00E5FF : 0xFFCBD5E1);

        // Кнопка "✦ Добавить"
        int addBtnX = myBtnX + myBtnW + 6;
        int addBtnW = panelX + panelWidth - 16 - addBtnX;
        boolean addHover = mouseX >= addBtnX && mouseX <= addBtnX + addBtnW && mouseY >= inputY && mouseY <= inputY + inputH;
        GlassRenderer.drawGlassPill(context, addBtnX, inputY, addBtnW, inputH, addHover ? 0x551E3C68 : 0x35142642, addHover ? 0xB000E5FF : 0x5000E5FF);
        CustomFont.BOLD.drawCenteredString(context, "✦ Добавить", addBtnX + addBtnW / 2.0f, inputY + 5, addHover ? 0xFF00E5FF : 0xFFFFFFFF);
    }

    private void renderWaypointsList(DrawContext context, int mouseX, int mouseY) {
        int listX = panelX + 16;
        int listY = panelY + 84;
        int listW = panelWidth - 32;
        int listH = panelHeight - 124;

        List<Waypoint> waypoints = waypointManager.getWaypoints();

        context.enableScissor(listX, listY, listX + listW, listY + listH);

        int itemH = 32;
        int spacing = 5;
        int currentY = listY - scrollOffset;

        if (waypoints.isEmpty()) {
            CustomFont.REGULAR.drawCenteredString(context, "Список путевых точек пуст.", listX + listW / 2.0f, listY + 45, 0xFF64748B);
            CustomFont.SMALL.drawCenteredString(context, "Введите название, X, Z (или нажмите 📍 Мои) и добавьте точку!", listX + listW / 2.0f, listY + 60, 0xFF475569);
        }

        for (int i = 0; i < waypoints.size(); i++) {
            Waypoint wp = waypoints.get(i);
            int rowY = currentY + i * (itemH + spacing);

            if (rowY + itemH >= listY && rowY <= listY + listH) {
                boolean hovered = mouseX >= listX && mouseX <= listX + listW && mouseY >= rowY && mouseY <= rowY + itemH;

                int cardBg = hovered ? 0x45121F33 : 0x2A0B1424;
                int cardBorder = hovered ? 0x6500E5FF : 0x20FFFFFF;

                GlassRenderer.drawRoundedRect(context, listX, rowY, listW, itemH, 8, cardBg);
                GlassRenderer.drawRoundedOutline(context, listX, rowY, listW, itemH, 8, cardBorder, 0x0EFFFFFF);

                // Иконка ◈ цвета метки
                CustomFont.BOLD.drawString(context, "◈", listX + 8, rowY + 9, wp.getColor());

                // Название точки
                CustomFont.BOLD.drawString(context, wp.getName(), listX + 24, rowY + 6, 0xFFFFFFFF);

                // Координаты X и Z (без загромождения Y) + дистанция
                StringBuilder info = new StringBuilder();
                info.append("§7X: §f").append((int) wp.getX()).append("   §7Z: §f").append((int) wp.getZ());
                if (this.client != null && this.client.player != null) {
                    double dx = wp.getX() - this.client.player.getX();
                    double dz = wp.getZ() - this.client.player.getZ();
                    int dist = (int) Math.sqrt(dx * dx + dz * dz);
                    info.append("   §8|   §b").append(dist).append("м");
                }
                CustomFont.SMALL.drawString(context, info.toString(), listX + 24, rowY + 18, 0xFF94A3B8);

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

        // Статус или подсказка
        long now = System.currentTimeMillis();
        if (now - statusMessageTime < 3500 && !statusMessage.isEmpty()) {
            CustomFont.SMALL.drawString(context, statusMessage, backBtnX + backBtnW + 14, footerY + 8, statusMessageColor);
        } else {
            CustomFont.SMALL.drawString(context, "§8Метки сохраняются в config/myvisuals_waypoints.json", backBtnX + backBtnW + 14, footerY + 8, 0xFF64748B);
        }

        // Счетчик
        int count = waypointManager.getWaypoints().size();
        CustomFont.SMALL.drawString(context, "§7Всего: §f" + count, panelX + panelWidth - 75, footerY + 8, 0xFF94A3B8);
    }

    private void fillMyCoordinates() {
        if (this.client != null && this.client.player != null) {
            int px = (int) Math.round(this.client.player.getX());
            int pz = (int) Math.round(this.client.player.getZ());
            if (xField != null) xField.setText(String.valueOf(px));
            if (zField != null) zField.setText(String.valueOf(pz));
            showStatus("Координаты игрока подставлены!", 0xFF00E5FF);
        } else {
            showStatus("Игрок не в мире!", 0xFFFF5252);
        }
    }

    private void handleAddWaypoint() {
        String name = (nameField != null) ? nameField.getText().trim() : "";
        if (name.isEmpty()) {
            name = "Точка #" + (waypointManager.getWaypoints().size() + 1);
        }

        double px;
        double pz;

        try {
            if (xField != null && !xField.getText().trim().isEmpty()) {
                px = Double.parseDouble(xField.getText().trim());
            } else if (this.client != null && this.client.player != null) {
                px = this.client.player.getX();
            } else {
                showStatus("Введите координату X!", 0xFFFF5252);
                return;
            }

            if (zField != null && !zField.getText().trim().isEmpty()) {
                pz = Double.parseDouble(zField.getText().trim());
            } else if (this.client != null && this.client.player != null) {
                pz = this.client.player.getZ();
            } else {
                showStatus("Введите координату Z!", 0xFFFF5252);
                return;
            }
        } catch (NumberFormatException e) {
            showStatus("Координаты X и Z должны быть числами!", 0xFFFF5252);
            return;
        }

        // Координату Y берем из текущей высоты игрока или по умолчанию 70
        double py = (this.client != null && this.client.player != null) ? this.client.player.getY() : 70.0;
        String dim = (this.client != null && this.client.world != null) ? this.client.world.getRegistryKey().getValue().toString() : "minecraft:overworld";

        int[] colors = {0xFF00E5FF, 0xFF7C4DFF, 0xFF00E676, 0xFFFF7043, 0xFFFFD54F};
        int col = colors[waypointManager.getWaypoints().size() % colors.length];

        Waypoint wp = new Waypoint(name, px, py, pz, dim, col);
        waypointManager.addWaypoint(wp);

        showStatus("Точка \"" + name + "\" сохранена! (X: " + (int)px + ", Z: " + (int)pz + ")", 0xFF00E676);

        if (nameField != null) nameField.setText("");
        if (xField != null) xField.setText("");
        if (zField != null) zField.setText("");
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();

        int closeSize = 16;
        int closeX = panelX + panelWidth - closeSize - 12;
        int closeY = panelY + 11;
        if (mouseX >= closeX && mouseX <= closeX + closeSize && mouseY >= closeY && mouseY <= closeY + closeSize) {
            this.close();
            return true;
        }

        int footerY = panelY + panelHeight - 30;
        int backBtnX = panelX + 16;
        int backBtnY = footerY + 5;
        int backBtnW = 75;
        int backBtnH = 20;
        if (mouseX >= backBtnX && mouseX <= backBtnX + backBtnW && mouseY >= backBtnY && mouseY <= backBtnY + backBtnH) {
            this.close();
            return true;
        }

        // Кнопка "📍 Мои"
        int inputY = panelY + 43;
        int inputH = 22;
        int nameX = panelX + 16;
        int nameW = 125;
        int xX = nameX + nameW + 6;
        int xW = 65;
        int zX = xX + xW + 6;
        int zW = 65;
        int myBtnX = zX + zW + 6;
        int myBtnW = 60;

        if (mouseX >= myBtnX && mouseX <= myBtnX + myBtnW && mouseY >= inputY && mouseY <= inputY + inputH) {
            fillMyCoordinates();
            return true;
        }

        // Кнопка "✦ Добавить"
        int addBtnX = myBtnX + myBtnW + 6;
        int addBtnW = panelX + panelWidth - 16 - addBtnX;
        if (mouseX >= addBtnX && mouseX <= addBtnX + addBtnW && mouseY >= inputY && mouseY <= inputY + inputH) {
            handleAddWaypoint();
            return true;
        }

        // Клик по удалению точки [✕]
        int listX = panelX + 16;
        int listY = panelY + 84;
        int listW = panelWidth - 32;
        int listH = panelHeight - 124;

        if (mouseX >= listX && mouseX <= listX + listW && mouseY >= listY && mouseY <= listY + listH) {
            List<Waypoint> waypoints = waypointManager.getWaypoints();
            int itemH = 32;
            int spacing = 5;
            int currentY = listY - scrollOffset;

            for (int i = 0; i < waypoints.size(); i++) {
                Waypoint wp = waypoints.get(i);
                int rowY = currentY + i * (itemH + spacing);

                int delSize = 20;
                int delX = listX + listW - delSize - 6;
                int delY = rowY + 6;
                if (mouseX >= delX && mouseX <= delX + delSize && mouseY >= delY && mouseY <= delY + delSize) {
                    waypointManager.removeWaypoint(wp);
                    showStatus("Точка удалена: " + wp.getName(), 0xFFFF5252);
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

        int totalH = waypointManager.getWaypoints().size() * 37;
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
            handleAddWaypoint();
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
