package com.armorhud.hud;

import com.armorhud.storage.PlayerSettingsStorage;
import com.armorhud.util.Tasks;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class ArmorHUDManager implements Listener {

    private static final long INTERVAL = 10;

    private final JavaPlugin plugin;
    private final ArmorHUDRenderer renderer;
    private final PlayerSettingsStorage storage;
    private final Set<UUID> active = ConcurrentHashMap.newKeySet();
    private final Set<UUID> dirty = ConcurrentHashMap.newKeySet();
    private Object task;

    public ArmorHUDManager(JavaPlugin plugin, ArmorHUDRenderer renderer, PlayerSettingsStorage storage) {
        this.plugin = plugin;
        this.renderer = renderer;
        this.storage = storage;
    }

    public void start() {
        task = Tasks.repeat(plugin, this::tick, INTERVAL, INTERVAL);
    }

    public void stop() {
        if (task != null) {
            Tasks.cancel(task);
            task = null;
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (storage.isEnabled(player.getUniqueId())) {
            active.add(player.getUniqueId());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        active.remove(id);
        dirty.remove(id);
    }

    public boolean isEnabled(Player player) {
        return active.contains(player.getUniqueId());
    }

    public void set(Player player, boolean enabled) {
        if (enabled) {
            active.add(player.getUniqueId());
        } else {
            active.remove(player.getUniqueId());
        }
        dirty.add(player.getUniqueId());
    }

    private void tick() {
        if (active.isEmpty()) {
            return;
        }
        for (UUID id : Set.copyOf(active)) {
            Player player = plugin.getServer().getPlayer(id);
            if (player == null) {
                active.remove(id);
                continue;
            }
            Tasks.onRegion(plugin, player, () -> update(player));
        }
    }

    private void update(Player player) {
        UUID id = player.getUniqueId();
        if (dirty.remove(id)) {
            send(player, renderer.render(player));
        }
    }

    private void send(Player player, String hud) {
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(hud));
    }
}