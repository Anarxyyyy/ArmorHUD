package com.armorhud.config;

import java.util.HashMap;
import java.util.Map;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public final class ArmorHUDConfig {

    private static final String[] SLOTS = {"helmet", "chestplate", "leggings", "boots"};
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacySection();

    private final JavaPlugin plugin;
    private final MiniMessage mm;
    private final Map<String, String> formats = new HashMap<>();
    private final Map<String, String> colors = new HashMap<>();
    private final Map<String, String> messages = new HashMap<>();

    private boolean enabledByDefault;
    private String separator;
    private String emptySlot;
    private int thresholdMedium;
    private int thresholdLow;

    public ArmorHUDConfig(JavaPlugin plugin) {
        this.plugin = plugin;
        this.mm = MiniMessage.miniMessage();
    }

    public void reload() {
        plugin.reloadConfig();
        FileConfiguration c = plugin.getConfig();
        enabledByDefault = c.getBoolean("enabled-by-default", false);
        separator = legacy(c.getString("separator", " | "), " | ");
        emptySlot = legacy(c.getString("empty-slot", "--"), "--");
        thresholdMedium = c.getInt("thresholds.medium", 60);
        thresholdLow = c.getInt("thresholds.low", 30);
        if (thresholdLow >= thresholdMedium) {
            thresholdMedium = 60;
            thresholdLow = 30;
        }
        for (String slot : SLOTS) {
            formats.put(slot, validFormat(c.getString("format." + slot, defaultFormat(slot)), slot));
        }
        colors.put("high", validColor(c.getString("colors.high", "<green>"), "<green>"));
        colors.put("medium", validColor(c.getString("colors.medium", "<yellow>"), "<yellow>"));
        colors.put("low", validColor(c.getString("colors.low", "<red>"), "<red>"));
        colors.put("empty", validColor(c.getString("colors.empty", "<gray>"), "<gray>"));
        messages.put("enabled", legacy(c.getString("messages.enabled", "<green>Armor HUD enabled."), "<green>Armor HUD enabled."));
        messages.put("disabled", legacy(c.getString("messages.disabled", "<yellow>Armor HUD disabled."), "<yellow>Armor HUD disabled."));
        messages.put("status-enabled", legacy(c.getString("messages.status-enabled", "<green>Armor HUD is currently enabled."), "<green>Armor HUD is currently enabled."));
        messages.put("status-disabled", legacy(c.getString("messages.status-disabled", "<yellow>Armor HUD is currently disabled."), "<yellow>Armor HUD is currently disabled."));
        messages.put("player-only", legacy(c.getString("messages.player-only", "<red>Only players can use this command."), "<red>Only players can use this command."));
        messages.put("no-permission", legacy(c.getString("messages.no-permission", "<red>You don't have permission to use this command."), "<red>You don't have permission to use this command."));
        messages.put("reloaded", legacy(c.getString("messages.reloaded", "<green>ArmorHUD configuration reloaded."), "<green>ArmorHUD configuration reloaded."));
        messages.put("unknown", legacy(c.getString("messages.unknown", "<red>Unknown subcommand. Use: on, off, status, reload"), "<red>Unknown subcommand. Use: on, off, status, reload"));
    }

    private static String defaultFormat(String slot) {
        return "<" + slot + ">%" + slot + "%<reset>";
    }

    private static TagResolver resolver(String name) {
        TagResolver[] resolvers = new TagResolver[SLOTS.length];
        for (int i = 0; i < SLOTS.length; i++) {
            resolvers[i] = TagResolver.resolver(SLOTS[i], (q, ctx) -> Tag.inserting(Component.text(name)));
        }
        return TagResolver.resolver(resolvers);
    }

    private String validFormat(String template, String slot) {
        try {
            mm.deserialize(template, resolver(""));
            return template;
        } catch (RuntimeException e) {
            warn("format." + slot, template);
            return defaultFormat(slot);
        }
    }

    private String validColor(String value, String fallback) {
        try {
            mm.deserialize(value);
            return value;
        } catch (RuntimeException e) {
            warn("color", value);
            return fallback;
        }
    }

    private String legacy(String value, String fallback) {
        try {
            return LEGACY.serialize(mm.deserialize(value));
        } catch (RuntimeException e) {
            warn("value", value);
            return LEGACY.serialize(mm.deserialize(fallback));
        }
    }

    private void warn(String key, String value) {
        plugin.getLogger().warning("Invalid MiniMessage in config (" + key + "): " + value + " - using default.");
    }

    public boolean enabledByDefault() {
        return enabledByDefault;
    }

    public String emptySlot() {
        return emptySlot;
    }

    public String separator() {
        return separator;
    }

    public int thresholdMedium() {
        return thresholdMedium;
    }

    public int thresholdLow() {
        return thresholdLow;
    }

    public String format(String slot) {
        return formats.get(slot);
    }

    public String color(String key) {
        return colors.get(key);
    }

    public String message(String key) {
        return messages.get(key);
    }
}