package com.armorhud.hud;

import com.armorhud.config.ArmorHUDConfig;
import com.armorhud.util.DurabilityUtil;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public final class ArmorHUDRenderer {

    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final String[] KEYS = {"helmet", "chestplate", "leggings", "boots"};
    private static final String[] LABELS = {"Helmet", "Chestplate", "Leggings", "Boots"};

    private final ArmorHUDConfig config;
    private final MiniMessage mm;
    private final LegacyComponentSerializer legacy;

    public ArmorHUDRenderer(ArmorHUDConfig config) {
        this.config = config;
        this.mm = MiniMessage.miniMessage();
        this.legacy = LegacyComponentSerializer.legacySection();
    }

    public String render(Player player) {
        List<String> parts = new ArrayList<>(SLOTS.length);
        for (int i = 0; i < SLOTS.length; i++) {
            parts.add(renderSlot(player, SLOTS[i], KEYS[i], LABELS[i]));
        }
        return String.join(config.separator(), parts);
    }

    private String renderSlot(Player player, EquipmentSlot slot, String key, String label) {
        ItemStack item = player.getInventory().getItem(slot);
        int percent = DurabilityUtil.percent(item);
        boolean empty = percent < 0;
        String colorKey;
        if (empty) {
            colorKey = "empty";
        } else if (percent >= config.thresholdMedium()) {
            colorKey = "high";
        } else if (percent >= config.thresholdLow()) {
            colorKey = "medium";
        } else {
            colorKey = "low";
        }
        String color = config.color(colorKey);
        Component name = mm.deserialize(color).append(Component.text(label)).append(Component.text(": "));
        String percentText = empty ? config.emptySlot() : percent + "%";
        String template = config.format(key).replace("%" + key + "%", percentText);
        try {
            return legacy.serialize(mm.deserialize(template, TagResolver.resolver(key, (q, ctx) -> Tag.inserting(name))));
        } catch (RuntimeException e) {
            return legacy.serialize(name) + percentText;
        }
    }
}