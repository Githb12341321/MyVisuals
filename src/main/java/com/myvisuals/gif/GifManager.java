package com.myvisuals.gif;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Util;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Главный менеджер GIF-библиотеки: сканирование папки config/myvisuals/gifs,
 * сохранение активной гифки, поиск и встроенные пресеты.
 */
public class GifManager {

    private static final Logger LOGGER = LoggerFactory.getLogger("MyVisuals-GIF");
    private static final GifManager INSTANCE = new GifManager();

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Path gifsDir = FabricLoader.getInstance().getConfigDir().resolve("myvisuals").resolve("gifs");
    private final Path configFile = FabricLoader.getInstance().getConfigDir().resolve("myvisuals_gif.json");

    private final List<GifAnimation> loadedGifs = new ArrayList<>();
    private GifAnimation selectedGif = null;
    private String selectedGifId = "cyber_orb";

    private static class GifConfig {
        String selectedId = "cyber_orb";
    }

    public static GifManager getInstance() {
        return INSTANCE;
    }

    public void init() {
        loadConfig();
        reloadGifs();
    }

    public void reloadGifs() {
        loadedGifs.clear();

        // 1. Загрузка встроенных качественных пресетов
        List<GifAnimation> presets = GifGenerator.createBuiltinPresets();
        loadedGifs.addAll(presets);

        // 2. Создание и сканирование пользовательской папки
        try {
            if (!Files.exists(gifsDir)) {
                Files.createDirectories(gifsDir);
            }

            File dir = gifsDir.toFile();
            File[] files = dir.listFiles((d, name) -> name.toLowerCase().endsWith(".gif"));
            if (files != null) {
                for (File f : files) {
                    try {
                        GifAnimation custom = GifDecoder.decode(f);
                        if (custom != null && custom.getFrameCount() > 0) {
                            // Если совпадает ID с пресетом, заменяем
                            loadedGifs.removeIf(g -> g.getId().equalsIgnoreCase(custom.getId()));
                            loadedGifs.add(0, custom); // Пользовательские выше в списке
                        }
                    } catch (Throwable t) {
                        LOGGER.error("Ошибка загрузки GIF файла {}: {}", f.getName(), t.getMessage());
                    }
                }
            }
        } catch (Throwable t) {
            LOGGER.error("Ошибка сканирования папки гифок: {}", t.getMessage());
        }

        // Восстановление выбранной гифки
        updateSelectedGifReference();
        LOGGER.info("[MyVisuals] Загружено {} GIF-анимаций (выбрана: {})", loadedGifs.size(), selectedGif != null ? selectedGif.getName() : "нет");
    }

    public List<GifAnimation> getGifs() {
        return new ArrayList<>(loadedGifs);
    }

    public List<GifAnimation> searchGifs(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getGifs();
        }
        String q = query.trim().toLowerCase();
        return loadedGifs.stream()
                .filter(g -> g.getName().toLowerCase().contains(q) || g.getId().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    public GifAnimation getSelectedGif() {
        if (selectedGif == null && !loadedGifs.isEmpty()) {
            selectedGif = loadedGifs.get(0);
        }
        return selectedGif;
    }

    public void setSelectedGif(GifAnimation gif) {
        if (gif != null) {
            this.selectedGif = gif;
            this.selectedGifId = gif.getId();
            saveConfig();
        }
    }

    public void openGifsFolder() {
        try {
            if (!Files.exists(gifsDir)) {
                Files.createDirectories(gifsDir);
            }
            Util.getOperatingSystem().open(gifsDir.toFile());
        } catch (Throwable t) {
            LOGGER.error("Не удалось открыть папку гифок: {}", t.getMessage());
        }
    }

    public Path getGifsDir() {
        return gifsDir;
    }

    private void updateSelectedGifReference() {
        if (selectedGifId != null && !selectedGifId.isEmpty()) {
            for (GifAnimation g : loadedGifs) {
                if (g.getId().equalsIgnoreCase(selectedGifId)) {
                    this.selectedGif = g;
                    return;
                }
            }
        }
        if (!loadedGifs.isEmpty()) {
            this.selectedGif = loadedGifs.get(0);
            this.selectedGifId = this.selectedGif.getId();
        } else {
            this.selectedGif = null;
        }
    }

    private void loadConfig() {
        try {
            if (Files.exists(configFile)) {
                try (Reader reader = Files.newBufferedReader(configFile)) {
                    GifConfig cfg = gson.fromJson(reader, GifConfig.class);
                    if (cfg != null && cfg.selectedId != null) {
                        this.selectedGifId = cfg.selectedId;
                    }
                }
            }
        } catch (Throwable t) {
            LOGGER.error("Ошибка чтения конфига гифок: {}", t.getMessage());
        }
    }

    private void saveConfig() {
        try {
            GifConfig cfg = new GifConfig();
            cfg.selectedId = this.selectedGifId;
            try (Writer writer = Files.newBufferedWriter(configFile)) {
                gson.toJson(cfg, writer);
            }
        } catch (Throwable t) {
            LOGGER.error("Ошибка сохранения конфига гифок: {}", t.getMessage());
        }
    }
}
