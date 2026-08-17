package com.armorhud.util;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

public final class DurabilityUtil {

    public static final int EMPTY = -1;

    private DurabilityUtil() {
    }

    public static int percent(ItemStack item) {
        if (item == null || item.getType().isAir()) {
            return EMPTY;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null || meta.isUnbreakable()) {
            return 100;
        }
        int max = item.getType().getMaxDurability();
        int damage = 0;
        if (meta instanceof Damageable damageable) {
            if (damageable.hasMaxDamage()) {
                max = damageable.getMaxDamage();
            }
            damage = damageable.getDamage();
        }
        if (max <= 0) {
            return 100;
        }
        int current = max - damage;
        if (current <= 0) {
            return 0;
        }
        if (current >= max) {
            return 100;
        }
        return (int) Math.round(current * 100.0 / max);
    }

    public static String signature(ItemStack item) {
        if (item == null || item.getType().isAir()) {
            return "empty";
        }
        ItemMeta meta = item.getItemMeta();
        int max = item.getType().getMaxDurability();
        int damage = 0;
        boolean unbreakable = meta != null && meta.isUnbreakable();
        if (meta instanceof Damageable damageable) {
            if (damageable.hasMaxDamage()) {
                max = damageable.getMaxDamage();
            }
            damage = damageable.getDamage();
        }
        return item.getType().name() + ":" + max + ":" + damage + ":" + unbreakable;
    }
}