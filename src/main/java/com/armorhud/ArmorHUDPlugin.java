package com.armorhud;

import com.armorhud.command.ArmorHUDCommand;
import com.armorhud.config.ArmorHUDConfig;
import com.armorhud.hud.ArmorHUDManager;
import com.armorhud.hud.ArmorHUDRenderer;
import com.armorhud.storage.PlayerSettingsStorage;
import org.bukkit.plugin.java.JavaPlugin;

public final class ArmorHUDPlugin extends JavaPlugin {

    private ArmorHUDManager manager;
    private PlayerSettingsStorage storage;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        ArmorHUDConfig config = new ArmorHUDConfig(this);
        config.reload();
        storage = new PlayerSettingsStorage(this);
        storage.load();
        storage.setDefaultEnabled(config.enabledByDefault());
        manager = new ArmorHUDManager(this, new ArmorHUDRenderer(config), storage);
        getServer().getPluginManager().registerEvents(manager, this);
        manager.start();
        new ArmorHUDCommand(this, config, manager, storage).register();
    }

    @Override
    public void onDisable() {
        if (manager != null) {
            manager.stop();
        }
        if (storage != null) {
            storage.saveNow();
        }
    }
}