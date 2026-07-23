package vanhauluonsuy.neyuRandomDule.scheduler;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

/**
 * Thin wrapper around Paper's region/entity/global schedulers so the rest of the plugin
 * never touches {@link org.bukkit.scheduler.BukkitScheduler} directly. These Paper API
 * calls run correctly on both regular Paper (main-thread backed) and Folia (region-thread backed)
 * without needing to detect which one is running.
 */
public final class FoliaScheduler {

    private final Plugin plugin;

    public FoliaScheduler(Plugin plugin) {
        this.plugin = plugin;
    }

    /** Runs a task once, as soon as possible, on the global region thread. */
    public void runGlobal(Runnable task) {
        plugin.getServer().getGlobalRegionScheduler().execute(plugin, task);
    }

    /** Runs a repeating task on the global region thread. Ticks &lt; 1 are clamped to 1. */
    public ScheduledTask runGlobalTimer(Runnable task, long delayTicks, long periodTicks) {
        long delay = Math.max(1, delayTicks);
        long period = Math.max(1, periodTicks);
        return plugin.getServer().getGlobalRegionScheduler().runAtFixedRate(plugin, t -> task.run(), delay, period);
    }

    /** Runs a delayed one-shot task on the global region thread. */
    public ScheduledTask runGlobalDelayed(Runnable task, long delayTicks) {
        return plugin.getServer().getGlobalRegionScheduler().runDelayed(plugin, t -> task.run(), Math.max(1, delayTicks));
    }

    /** Runs a task on the region thread that owns the given entity right now (or discards it if the entity is gone). */
    public void runAtEntity(Entity entity, Runnable task) {
        entity.getScheduler().run(plugin, t -> task.run(), null);
    }

    /** Runs a task on the region thread owning the entity after a delay; no-op if the entity has been removed by then. */
    public void runAtEntityDelayed(Entity entity, Runnable task, long delayTicks) {
        entity.getScheduler().runDelayed(plugin, t -> task.run(), null, Math.max(1, delayTicks));
    }

    /** Runs a task on the region thread that owns the given world chunk (used for touching block data off the main flow). */
    public void runAtRegion(World world, int chunkX, int chunkZ, Runnable task) {
        plugin.getServer().getRegionScheduler().execute(plugin, world, chunkX, chunkZ, task);
    }

    public void cancel(ScheduledTask task) {
        if (task != null) {
            task.cancel();
        }
    }
}
