package com.armorhud.util;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class Tasks {

    private static final boolean FOLIA;

    static {
        boolean folia = false;
        try {
            Class.forName("io.papermc.paper.threadedregions.ThreadedRegionizer");
            folia = true;
        } catch (ClassNotFoundException ignored) {
        }
        FOLIA = folia;
    }

    private Tasks() {
    }

    public static Object repeat(Plugin plugin, Runnable run, long delay, long period) {
        if (FOLIA) {
            return Bukkit.getGlobalRegionScheduler().runAtFixedRate(plugin, t -> run.run(), delay, period);
        }
        return plugin.getServer().getScheduler().runTaskTimer(plugin, run, delay, period);
    }

    public static Object async(Plugin plugin, Runnable run) {
        if (FOLIA) {
            return Bukkit.getAsyncScheduler().runNow(plugin, t -> run.run());
        }
        return plugin.getServer().getScheduler().runTaskAsynchronously(plugin, run);
    }

    public static void onRegion(Plugin plugin, Player player, Runnable run) {
        if (FOLIA) {
            player.getScheduler().run(plugin, t -> run.run(), () -> {
            });
        } else {
            run.run();
        }
    }

    public static void cancel(Object task) {
        if (FOLIA) {
            ((ScheduledTask) task).cancel();
        } else {
            ((BukkitTask) task).cancel();
        }
    }
}