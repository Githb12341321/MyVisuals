package com.myvisuals.modules;

import com.myvisuals.gui.WaypointScreen;
import com.myvisuals.module.Module;
import com.myvisuals.module.ModuleCategory;
import com.myvisuals.render.Render2D;
import com.myvisuals.render.Render3D;
import com.myvisuals.setting.BooleanSetting;
import com.myvisuals.waypoint.Waypoint;
import com.myvisuals.waypoint.WaypointManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class Waypoints extends Module {

    private final BooleanSetting showDistance = new BooleanSetting("Дистанция", "Показывать расстояние до точки", true);
    private final BooleanSetting showArrows = new BooleanSetting("Стрелки", "Показывать стрелки за пределами экрана", true);
    private final BooleanSetting render3D = new BooleanSetting("3D Маяки", "Отображать 3D световые лучи и боксы в мире", true);

    public Waypoints() {
        super("Waypoints", "Отображение путевых меток на экране и в мире с дистанцией", ModuleCategory.RENDER);
        addSetting(showDistance);
        addSetting(showArrows);
        addSetting(render3D);
        setEnabled(true);

        // Регистрация 3D рендеринга меток в мире через Render3D
        Render3D.register((matrices, consumers, camera, tickDelta) -> {
            if (!isEnabled() || !render3D.getValue()) return;
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world == null) return;
            String currentDim = client.world.getRegistryKey().getValue().toString();

            for (Waypoint wp : WaypointManager.getInstance().getWaypoints()) {
                if (wp.getDimension() != null && !wp.getDimension().isEmpty() && !wp.getDimension().equals(currentDim)) {
                    continue;
                }
                BlockPos pos = new BlockPos((int) Math.floor(wp.getX()), (int) Math.floor(wp.getY()), (int) Math.floor(wp.getZ()));
                // 3D бокс путевой точки
                Render3D.drawBlockBox(matrices, consumers, pos, Render2D.modifyAlpha(wp.getColor(), 0.25f), wp.getColor(), 2.0f);
                // 3D луч маяка в небо
                Vec3d beamPos = new Vec3d(wp.getX() + 0.5, wp.getY() + 1.0, wp.getZ() + 0.5);
                Render3D.drawBeaconBeam(matrices, consumers, beamPos, 128.0, 0.4, wp.getColor());
            }
        });
    }

    public static void openScreen() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null) {
            mc.setScreen(new WaypointScreen(mc.currentScreen));
        }
    }

    public BooleanSetting getShowDistance() {
        return showDistance;
    }

    public BooleanSetting getShowArrows() {
        return showArrows;
    }

    public BooleanSetting getRender3D() {
        return render3D;
    }
}
