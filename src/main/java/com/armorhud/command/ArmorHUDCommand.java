package com.armorhud.command;

import com.armorhud.ArmorHUDPlugin;
import com.armorhud.config.ArmorHUDConfig;
import com.armorhud.hud.ArmorHUDManager;
import com.armorhud.storage.PlayerSettingsStorage;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class ArmorHUDCommand implements CommandExecutor, TabCompleter {

    private final JavaPlugin plugin;
    private final ArmorHUDConfig config;
    private final ArmorHUDManager manager;
    private final PlayerSettingsStorage storage;

    public ArmorHUDCommand(ArmorHUDPlugin plugin, ArmorHUDConfig config, ArmorHUDManager manager, PlayerSettingsStorage storage) {
        this.plugin = plugin;
        this.config = config;
        this.manager = manager;
        this.storage = storage;
    }

    public void register() {
        org.bukkit.command.PluginCommand cmd = plugin.getCommand("armorhud");
        if (cmd != null) {
            cmd.setExecutor(this);
            cmd.setTabCompleter(this);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(config.message("player-only"));
            return true;
        }
        if (args.length == 0) {
            toggle(player);
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "on" -> toggle(player, true);
            case "off" -> toggle(player, false);
            case "status" -> {
                if (!sender.hasPermission("armorhud.use")) {
                    sender.sendMessage(config.message("no-permission"));
                    return true;
                }
                sender.sendMessage(config.message(manager.isEnabled(player) ? "status-enabled" : "status-disabled"));
            }
            case "reload" -> reload(sender);
            default -> sender.sendMessage(config.message("unknown"));
        }
        return true;
    }

    private void toggle(Player player) {
        toggle(player, !manager.isEnabled(player));
    }

    private void toggle(Player player, boolean enabled) {
        if (!player.hasPermission("armorhud.use")) {
            player.sendMessage(config.message("no-permission"));
            return;
        }
        manager.set(player, enabled);
        storage.setEnabled(player.getUniqueId(), enabled);
        player.sendMessage(config.message(enabled ? "enabled" : "disabled"));
    }

    private void reload(CommandSender sender) {
        if (!sender.hasPermission("armorhud.admin")) {
            sender.sendMessage(config.message("no-permission"));
            return;
        }
        config.reload();
        sender.sendMessage(config.message("reloaded"));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("on", "off", "status", "reload").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .toList();
        }
        return List.of();
    }
}