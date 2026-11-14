package com.myvisuals.waypoint;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class WaypointManager {

    private static final Logger LOGGER = LoggerFactory.getLogger("MyVisuals-Waypoints");
    private static final WaypointManager INSTANCE = new WaypointManager();

    private final List<Waypoint> waypoints = new ArrayList<>();
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Path configFile = FabricLoader.getInstance().getConfigDir().resolve("myvisuals_waypoints.json");

    private WaypointManager() {
    }

    public static WaypointManager getInstance() {
        return INSTANCE;
    }

    public List<Waypoint> getWaypoints() {
        return waypoints;
    }

    public synchronized void load() {
        waypoints.clear();
        try {
            if (Files.exists(configFile)) {
                try (Reader reader = Files.newBufferedReader(configFile)) {
                    Type type = new TypeToken<List<Waypoint>>() {}.getType();
                    List<Waypoint> loaded = gson.fromJson(reader, type);
                    if (loaded != null) {
                        waypoints.addAll(loaded);
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.error("Не удалось загрузить путевые точки из {}", configFile, e);
        }
    }

    public synchronized void save() {
        try {
            if (configFile.getParent() != null && !Files.exists(configFile.getParent())) {
                Files.createDirectories(configFile.getParent());
            }
            try (Writer writer = Files.newBufferedWriter(configFile)) {
                gson.toJson(waypoints, writer);
            }
        } catch (Exception e) {
            LOGGER.error("Не удалось сохранить путевые точки в {}", configFile, e);
        }
    }

    public synchronized void addWaypoint(Waypoint waypoint) {
        if (waypoint == null) return;
        waypoints.add(waypoint);
        save();
    }

    public synchronized void removeWaypoint(Waypoint waypoint) {
        if (waypoint == null) return;
        waypoints.remove(waypoint);
        save();
    }
}
