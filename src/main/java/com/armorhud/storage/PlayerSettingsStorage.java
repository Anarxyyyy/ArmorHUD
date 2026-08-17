package com.armorhud.storage;

import com.armorhud.util.Tasks;
import java.io.File;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public final class PlayerSettingsStorage {

    private final JavaPlugin plugin;
    private final Path file;
    private final ConcurrentMap<UUID, Boolean> enabled = new ConcurrentHashMap<>();
    private volatile boolean defaultEnabled;
    private Object pendingSave;

    public PlayerSettingsStorage(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = plugin.getDataFolder().toPath().resolve("settings.yml");
    }

    public void setDefaultEnabled(boolean value) {
        defaultEnabled = value;
    }

    public void load() {
        File f = file.toFile();
        if (!f.exists()) {
            return;
        }
        try {
            YamlConfiguration c = YamlConfiguration.loadConfiguration(f);
            for (String key : c.getKeys(false)) {
                if (!c.isBoolean(key)) {
                    continue;
                }
                try {
                    enabled.put(UUID.fromString(key), c.getBoolean(key));
                } catch (IllegalArgumentException ignored) {
                }
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to load settings.yml: " + e.getMessage());
        }
    }

    public boolean isEnabled(UUID uuid) {
        return enabled.getOrDefault(uuid, defaultEnabled);
    }

    public void setEnabled(UUID uuid, boolean value) {
        enabled.put(uuid, value);
        scheduleSave();
    }

    public void flush(UUID uuid) {
        if (pendingSave != null) {
            Tasks.cancel(pendingSave);
            pendingSave = null;
            write();
        }
    }

    public void saveNow() {
        if (pendingSave != null) {
            Tasks.cancel(pendingSave);
            pendingSave = null;
        }
        write();
    }

    private void scheduleSave() {
        if (pendingSave != null) {
            Tasks.cancel(pendingSave);
        }
        pendingSave = Tasks.async(plugin, this::write);
    }

    private synchronized void write() {
        YamlConfiguration c = new YamlConfiguration();
        for (var entry : enabled.entrySet()) {
            c.set("players." + entry.getKey(), entry.getValue());
        }
        try {
            File f = file.toFile();
            File parent = f.getParentFile();
            if (parent != null) {
                parent.mkdirs();
            }
            c.save(f);
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to save settings.yml: " + e.getMessage());
        }
    }
}