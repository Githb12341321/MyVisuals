package com.myvisuals;

import com.myvisuals.alt.AltManager;
import com.myvisuals.gui.CustomFont;
import com.myvisuals.gui.HudOverlay;
import com.myvisuals.gui.MenuScreen;
import com.myvisuals.gui.WaypointScreen;
import com.myvisuals.module.ModuleManager;
import com.myvisuals.modules.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MyVisualsClient implements ClientModInitializer {

    public static final String MOD_ID = "my-visuals";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyBinding menuKey;
    private static KeyBinding waypointKey;

    @Override
    public void onInitializeClient() {
        LOGGER.info("[MyVisuals] Инициализация мода...");

        // Инициализация кастомных шрифтов и базы аккаунтов
        CustomFont.init();
        AltManager.getInstance().load();
        com.myvisuals.waypoint.WaypointManager.getInstance().load();
        com.myvisuals.render.Render3D.init();
        com.myvisuals.gif.GifManager.getInstance().init();

        // Регистрация клавиши открытия меню (RSHIFT)
        KeyBinding.Category mainCategory = KeyBinding.Category.create(Identifier.of("myvisuals", "main"));

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.myvisuals.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                mainCategory
        ));

        // Регистрация клавиши открытия путевых точек (M)
        waypointKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.myvisuals.waypoints",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_M,
                mainCategory
        ));

        // Регистрация рабочих модулей
        ModuleManager manager = ModuleManager.getInstance();

        // PVE
        manager.register(new TapeMouse());
        manager.register(new FastPlace());
        manager.register(new ItemSwap());

        // MOVEMENT
        manager.register(new AutoSprint());

        // RENDER (включая интерфейс / HUD)
        manager.register(new FullBright());
        manager.register(new ActiveModules());
        manager.register(new Watermark());
        manager.register(new TargetHUD());
        manager.register(new Potions());
        manager.register(new Keybinds());
        manager.register(new Waypoints());
        manager.register(new GifOverlay());

        // PLAYER
        manager.register(new AutoRespawn());

        // MISC (включая мир / World)
        manager.register(new NoWeather());
        manager.register(new TimeChanger());
        manager.register(new ChatAnimation());

        // Инициализация внутриигрового HUD оверлея
        HudOverlay.init();

        // Проверка тиков для открытия меню и обработки модулей
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.currentScreen instanceof MenuScreen) {
                    client.setScreen(null);
                } else if (client.currentScreen == null) {
                    client.setScreen(new MenuScreen());
                }
            }

            while (waypointKey.wasPressed()) {
                if (client.currentScreen instanceof WaypointScreen) {
                    client.setScreen(null);
                } else if (client.currentScreen == null) {
                    client.setScreen(new WaypointScreen(null));
                }
            }

            manager.onTick();
        });

        LOGGER.info("[MyVisuals] Успешно загружено " + manager.getModules().size() + " модулей!");
    }
}
