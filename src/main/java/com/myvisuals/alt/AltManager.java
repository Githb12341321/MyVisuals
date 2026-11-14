package com.myvisuals.alt;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.myvisuals.mixin.MinecraftClientAccessor;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.Session;
import net.minecraft.util.Uuids;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class AltManager {

    private static final Logger LOGGER = LoggerFactory.getLogger("MyVisuals-AltManager");
    private static final AltManager INSTANCE = new AltManager();

    private final List<AltAccount> accounts = new ArrayList<>();
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Path configFile = FabricLoader.getInstance().getConfigDir().resolve("myvisuals_alts.json");

    private static final String[] NICK_PREFIXES = {
            "Shadow", "Vortex", "Frost", "Ghost", "Cyber", "Liquid", "Phantom", "Aura",
            "Nova", "Pulse", "Zenith", "Blaze", "Echo", "Onyx", "Rogue", "Apex",
            "Hyper", "Storm", "Krypton", "Solar", "Cosmo", "Titan", "Drift", "Specter"
    };

    private static final String[] NICK_SUFFIXES = {
            "X", "Dev", "Pro", "Z", "Flow", "Wave", "Neon", "Void", "Core", "Byte",
            "Prime", "Elite", "Strike", "Gamer", "Fox", "Wolf", "King", "Lord"
    };

    private final Random random = new Random();

    private AltManager() {
    }

    public static AltManager getInstance() {
        return INSTANCE;
    }

    public List<AltAccount> getAccounts() {
        return accounts;
    }

    public synchronized void load() {
        accounts.clear();
        try {
            if (Files.exists(configFile)) {
                try (Reader reader = Files.newBufferedReader(configFile)) {
                    Type type = new TypeToken<List<AltAccount>>() {}.getType();
                    List<AltAccount> loaded = gson.fromJson(reader, type);
                    if (loaded != null) {
                        accounts.addAll(loaded);
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.error("Не удалось загрузить базу аккаунтов из {}", configFile, e);
        }

        // Если список пуст, добавляем текущий аккаунт
        String current = getCurrentUsername();
        if (current != null && !current.isEmpty() && accounts.isEmpty()) {
            accounts.add(new AltAccount(current));
            save();
        }
    }

    public synchronized void save() {
        try {
            if (configFile.getParent() != null && !Files.exists(configFile.getParent())) {
                Files.createDirectories(configFile.getParent());
            }
            try (Writer writer = Files.newBufferedWriter(configFile)) {
                gson.toJson(accounts, writer);
            }
        } catch (Exception e) {
            LOGGER.error("Не удалось сохранить базу аккаунтов в {}", configFile, e);
        }
    }

    public synchronized boolean login(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }

        username = username.trim();
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) return false;

        UUID uuid = Uuids.getOfflinePlayerUuid(username);
        Session newSession = new Session(username, uuid, "", Optional.empty(), Optional.empty());

        boolean sessionUpdated = false;
        try {
            ((MinecraftClientAccessor) client).setSession(newSession);
            sessionUpdated = true;
        } catch (Throwable t) {
            try {
                Field sessionField = MinecraftClient.class.getDeclaredField("session");
                sessionField.setAccessible(true);
                sessionField.set(client, newSession);
                sessionUpdated = true;
            } catch (Exception ex) {
                LOGGER.error("Ошибка при смене сессии MinecraftClient", ex);
            }
        }

        if (sessionUpdated) {
            AltAccount account = findAccount(username);
            if (account == null) {
                account = new AltAccount(username);
                accounts.add(0, account);
            } else {
                account.setLastUsed(System.currentTimeMillis());
            }
            save();
            LOGGER.info("Успешно выполнен вход под аккаунтом: {}", username);
            return true;
        }

        return false;
    }

    public synchronized AltAccount addAccount(String username) {
        if (username == null || username.trim().isEmpty()) return null;
        username = username.trim();

        AltAccount existing = findAccount(username);
        if (existing != null) {
            existing.setLastUsed(System.currentTimeMillis());
            save();
            return existing;
        }

        AltAccount account = new AltAccount(username);
        accounts.add(0, account);
        save();
        return account;
    }

    public synchronized void removeAccount(AltAccount account) {
        if (account == null) return;
        accounts.remove(account);
        save();
    }

    public AltAccount findAccount(String username) {
        if (username == null) return null;
        for (AltAccount acc : accounts) {
            if (acc.getUsername() != null && acc.getUsername().equalsIgnoreCase(username.trim())) {
                return acc;
            }
        }
        return null;
    }

    public String getCurrentUsername() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.getSession() != null) {
            return client.getSession().getUsername();
        }
        return "Player";
    }

    public String generateRandomNick() {
        String prefix = NICK_PREFIXES[random.nextInt(NICK_PREFIXES.length)];
        int style = random.nextInt(3);
        return switch (style) {
            case 0 -> prefix + "_" + (random.nextInt(900) + 100);
            case 1 -> prefix + NICK_SUFFIXES[random.nextInt(NICK_SUFFIXES.length)];
            default -> prefix + (random.nextInt(90) + 10);
        };
    }
}
