package com.myvisuals.gui;

import com.myvisuals.alt.AltManager;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CustomTitleScreen extends Screen {

    public static boolean useVanillaMenu = false;

    private int panelX, panelY;
    private final int panelWidth = 340;
    private final int panelHeight = 295;

    // Фоновые частицы для живого космического стеклянного эффекта
    private record Particle(float x, float y, float speed, float size, float alpha) {}
    private final List<Particle> particles = new ArrayList<>();
    private final Random random = new Random();

    private record MenuItem(String icon, String title, Runnable action) {}
    private final List<MenuItem> menuItems = new ArrayList<>();

    public CustomTitleScreen() {
        super(Text.literal("My Visuals Main Menu"));
    }

    @Override
    protected void init() {
        super.init();
        CustomFont.init();
        AltManager.getInstance().load();

        this.panelX = (this.width - panelWidth) / 2;
        this.panelY = (this.height - panelHeight) / 2;

        menuItems.clear();
        menuItems.add(new MenuItem("✦", "Одиночная игра", () -> {
            if (this.client != null) this.client.setScreen(new SelectWorldScreen(this));
        }));
        menuItems.add(new MenuItem("❖", "Сетевая игра", () -> {
            if (this.client != null) this.client.setScreen(new MultiplayerScreen(this));
        }));
        menuItems.add(new MenuItem("⚡", "Альт Менеджер", () -> {
            if (this.client != null) this.client.setScreen(new AltManagerScreen(this));
        }));
        menuItems.add(new MenuItem("⚙", "Настройки", () -> {
            if (this.client != null) this.client.setScreen(new OptionsScreen(this, this.client.options));
        }));
        menuItems.add(new MenuItem("✕", "Выход из игры", () -> {
            if (this.client != null) this.client.scheduleStop();
        }));

        // Инициализация фоновых частиц
        if (particles.isEmpty()) {
            for (int i = 0; i < 45; i++) {
                particles.add(new Particle(
                        random.nextFloat() * (this.width > 0 ? this.width : 1920),
                        random.nextFloat() * (this.height > 0 ? this.height : 1080),
                        0.2f + random.nextFloat() * 0.5f,
                        1.0f + random.nextFloat() * 2.0f,
                        0.2f + random.nextFloat() * 0.6f
                ));
            }
        }
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Управляем слоем фона и стекла самостоятельно
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        long time = System.currentTimeMillis();

        // 1. Глубокий атмосферный градиент фона
        context.fillGradient(0, 0, this.width, this.height, 0xFF080D1A, 0xFF020409);

        // 2. Отрисовка плавающих неоновых пылинок / звезд
        renderParticles(context);

        // 3. Верхний бейдж текущего аккаунта
        renderUserBadge(context, mouseX, mouseY);

        // 4. Главная центральная панель
        GlassRenderer.drawGlassPanel(context, panelX, panelY, panelWidth, panelHeight, 18, time);

        // 5. Логотип и заголовок
        renderBrand(context, time);

        // 6. Кнопки основного меню
        renderMenuButtons(context, mouseX, mouseY);

        // 7. Нижняя строка (версия + переключатель ванильного меню)
        renderFooter(context, mouseX, mouseY);
    }

    private void renderParticles(DrawContext context) {
        for (int i = 0; i < particles.size(); i++) {
            Particle p = particles.get(i);
            float newY = p.y - p.speed;
            if (newY < 0) {
                newY = this.height;
            }
            particles.set(i, new Particle(p.x, newY, p.speed, p.size, p.alpha));

            int alpha = (int) (p.alpha * 255);
            int color = (alpha << 24) | 0x80D8FF;
            context.fill((int) p.x, (int) p.y, (int) (p.x + p.size), (int) (p.y + p.size), color);
        }
    }

    private void renderBrand(DrawContext context, long time) {
        int liquidAccent = GlassRenderer.getLiquidColor(time, 0.0f);

        // Иконка и название My Visuals
        String brandTitle = "My Visuals";
        int brandWidth = CustomFont.TITLE.getStringWidth(brandTitle) + 24;
        int brandX = panelX + (panelWidth - brandWidth) / 2;
        int brandY = panelY + 16;

        CustomFont.TITLE.drawString(context, "✦", brandX, brandY, liquidAccent);
        CustomFont.TITLE.drawString(context, brandTitle, brandX + 22, brandY, 0xFFFFFFFF);

        // Подзаголовок-бейдж Client Edition
        String badgeText = "CLIENT EDITION";
        int badgeW = CustomFont.SMALL.getStringWidth(badgeText) + 14;
        int badgeX = panelX + (panelWidth - badgeW) / 2;
        int badgeY = brandY + 22;

        GlassRenderer.drawGlassPill(context, badgeX, badgeY, badgeW, 14, 0x30122238, 0x4500E5FF);
        CustomFont.SMALL.drawString(context, "§bCLIENT §fEDITION", badgeX + 7, badgeY + 3, 0xFFFFFFFF);

        // Тонкая разделительная линия
        context.fill(panelX + 25, panelY + 58, panelX + panelWidth - 25, panelY + 59, 0x18FFFFFF);
    }

    private void renderUserBadge(DrawContext context, int mouseX, int mouseY) {
        String currentNick = AltManager.getInstance().getCurrentUsername();
        String text = "● " + currentNick;
        int textW = CustomFont.BOLD.getStringWidth(text);
        int badgeW = textW + 36;
        int badgeH = 22;
        int badgeX = this.width - badgeW - 16;
        int badgeY = 14;

        // Бейдж путевых точек [ ◈ Метки ] слева от бейджа аккаунта
        int wpW = 74;
        int wpH = 22;
        int wpX = badgeX - wpW - 8;
        int wpY = 14;
        boolean wpHovered = mouseX >= wpX && mouseX <= wpX + wpW && mouseY >= wpY && mouseY <= wpY + wpH;
        GlassRenderer.drawGlassPill(context, wpX, wpY, wpW, wpH, wpHovered ? 0x551E3862 : 0x30122036, wpHovered ? 0xA000E5FF : 0x4500E5FF);
        CustomFont.BOLD.drawCenteredString(context, "◈ Метки", wpX + wpW / 2.0f, wpY + 5, wpHovered ? 0xFF00E5FF : 0xFFCBD5E1);

        boolean hovered = mouseX >= badgeX && mouseX <= badgeX + badgeW && mouseY >= badgeY && mouseY <= badgeY + badgeH;

        int bg = hovered ? 0x55142845 : 0x350C1625;
        int border = hovered ? 0xB000E5FF : 0x5000E5FF;

        GlassRenderer.drawGlassPill(context, badgeX, badgeY, badgeW, badgeH, bg, border);
        CustomFont.BOLD.drawString(context, "§a● §f" + currentNick, badgeX + 8, badgeY + 5, 0xFFFFFFFF);
        CustomFont.SMALL.drawString(context, "⚡", badgeX + badgeW - 16, badgeY + 6, hovered ? 0xFF00E5FF : 0xFF7C4DFF);
    }

    private void renderMenuButtons(DrawContext context, int mouseX, int mouseY) {
        int btnW = panelWidth - 36;
        int btnH = 34;
        int startY = panelY + 68;
        int spacing = 8;

        for (int i = 0; i < menuItems.size(); i++) {
            MenuItem item = menuItems.get(i);
            int btnX = panelX + 18;
            int btnY = startY + i * (btnH + spacing);

            boolean hovered = mouseX >= btnX && mouseX <= btnX + btnW && mouseY >= btnY && mouseY <= btnY + btnH;
            boolean isQuit = i == menuItems.size() - 1;

            int bgTop;
            int bgBottom;
            int borderTop;
            int borderBottom;

            if (hovered) {
                if (isQuit) {
                    bgTop = 0x503A141A;
                    bgBottom = 0x60260C12;
                    borderTop = 0xAAFF5252;
                    borderBottom = 0x55FF5252;
                } else {
                    bgTop = 0x551E355C;
                    bgBottom = 0x65162744;
                    borderTop = 0xB500E5FF;
                    borderBottom = 0x507C4DFF;
                }
            } else {
                bgTop = 0x2A101C30;
                bgBottom = 0x220A1220;
                borderTop = 0x2AFFFFFF;
                borderBottom = 0x0EFFFFFF;
            }

            // Отрисовка скругленной карточки кнопки
            GlassRenderer.drawRoundedGradientRect(context, btnX, btnY, btnW, btnH, 10, bgTop, bgBottom);
            GlassRenderer.drawRoundedOutline(context, btnX, btnY, btnW, btnH, 10, borderTop, borderBottom);

            // Тонкий внутренний блик сверху
            int sheenColor = hovered ? (isQuit ? 0x30FF5252 : 0x3500E5FF) : 0x12FFFFFF;
            context.fill(btnX + 10, btnY + 1, btnX + btnW - 10, btnY + 2, sheenColor);

            // Иконка
            int iconColor = hovered ? (isQuit ? 0xFFFF5252 : 0xFF00E5FF) : 0xFF94A3B8;
            CustomFont.BOLD.drawString(context, item.icon(), btnX + 14, btnY + 10, iconColor);

            // Текст названия кнопки
            int textColor = hovered ? 0xFFFFFFFF : 0xFFE2E8F0;
            CustomFont.BOLD.drawString(context, item.title(), btnX + 34, btnY + 10, textColor);

            // Стрелочка справа
            String arrow = isQuit ? "✕" : "›";
            int arrowColor = hovered ? (isQuit ? 0xFFFF5252 : 0xFF00E5FF) : 0xFF64748B;
            CustomFont.BOLD.drawString(context, arrow, btnX + btnW - 18, btnY + 10, arrowColor);
        }
    }

    private void renderFooter(DrawContext context, int mouseX, int mouseY) {
        // Версия мода слева снизу
        CustomFont.SMALL.drawString(
                context,
                "§7My Visuals §bv1.0.0 §8• Minecraft 1.21.11",
                14,
                this.height - 18,
                0xFF94A3B8
        );

        // Кнопка переключения на ванильное меню справа снизу
        String vanillaText = "◈ Ванильное меню";
        int btnW = CustomFont.SMALL.getStringWidth(vanillaText) + 18;
        int btnH = 18;
        int btnX = this.width - btnW - 14;
        int btnY = this.height - btnH - 10;

        boolean hovered = mouseX >= btnX && mouseX <= btnX + btnW && mouseY >= btnY && mouseY <= btnY + btnH;

        int bg = hovered ? 0x501D2E4A : 0x250E182A;
        int border = hovered ? 0x85FFFFFF : 0x25FFFFFF;

        GlassRenderer.drawGlassPill(context, btnX, btnY, btnW, btnH, bg, border);
        CustomFont.SMALL.drawCenteredString(context, vanillaText, btnX + btnW / 2.0f, btnY + 4, hovered ? 0xFFFFFFFF : 0xFF94A3B8);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();

        // Клик по бейджу аккаунта в правом верхнем углу
        String currentNick = AltManager.getInstance().getCurrentUsername();
        String text = "● " + currentNick;
        int textW = CustomFont.BOLD.getStringWidth(text);
        int badgeW = textW + 36;
        int badgeH = 22;
        int badgeX = this.width - badgeW - 16;
        int badgeY = 14;

        // Клик по бейджу путевых точек [ ◈ Метки ]
        int wpW = 74;
        int wpH = 22;
        int wpX = badgeX - wpW - 8;
        int wpY = 14;
        if (mouseX >= wpX && mouseX <= wpX + wpW && mouseY >= wpY && mouseY <= wpY + wpH) {
            if (this.client != null) {
                this.client.setScreen(new WaypointScreen(this));
            }
            return true;
        }

        if (mouseX >= badgeX && mouseX <= badgeX + badgeW && mouseY >= badgeY && mouseY <= badgeY + badgeH) {
            if (this.client != null) {
                this.client.setScreen(new AltManagerScreen(this));
            }
            return true;
        }

        // Клик по кнопке "Ванильное меню" в правом нижнем углу
        String vanillaText = "◈ Ванильное меню";
        int vBtnW = CustomFont.SMALL.getStringWidth(vanillaText) + 18;
        int vBtnH = 18;
        int vBtnX = this.width - vBtnW - 14;
        int vBtnY = this.height - vBtnH - 10;
        if (mouseX >= vBtnX && mouseX <= vBtnX + vBtnW && mouseY >= vBtnY && mouseY <= vBtnY + vBtnH) {
            useVanillaMenu = true;
            if (this.client != null) {
                this.client.setScreen(new TitleScreen());
            }
            return true;
        }

        // Клики по кнопкам основного меню
        int btnW = panelWidth - 36;
        int btnH = 34;
        int startY = panelY + 68;
        int spacing = 8;

        for (int i = 0; i < menuItems.size(); i++) {
            int btnX = panelX + 18;
            int btnY = startY + i * (btnH + spacing);

            if (mouseX >= btnX && mouseX <= btnX + btnW && mouseY >= btnY && mouseY <= btnY + btnH) {
                menuItems.get(i).action().run();
                return true;
            }
        }

        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
