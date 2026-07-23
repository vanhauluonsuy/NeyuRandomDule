package vanhauluonsuy.neyuRandomDule.gui;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import vanhauluonsuy.neyuRandomDule.config.ActionBarConfig;
import vanhauluonsuy.neyuRandomDule.config.ConfigManager;
import vanhauluonsuy.neyuRandomDule.config.DestinationConfig;
import vanhauluonsuy.neyuRandomDule.rtp.RtpManager;
import vanhauluonsuy.neyuRandomDule.scheduler.FoliaScheduler;
import vanhauluonsuy.neyuRandomDule.util.TextUtil;

import java.util.Map;
import java.util.UUID;

/**
 * A single repeating tick that (1) sends the queue actionbar to every waiting player and
 * (2) refreshes any currently-open main/world-select menu in place, so GUIs never need to
 * be closed and reopened to show up-to-date queue counts.
 */
public final class MenuRefresher {

    private final ConfigManager config;
    private final RtpManager rtpManager;
    private final FoliaScheduler scheduler;
    private final MainMenuFactory mainMenuFactory;
    private final WorldMenuFactory worldMenuFactory;

    private ScheduledTask task;

    public MenuRefresher(ConfigManager config, RtpManager rtpManager, FoliaScheduler scheduler,
                          MainMenuFactory mainMenuFactory, WorldMenuFactory worldMenuFactory) {
        this.config = config;
        this.rtpManager = rtpManager;
        this.scheduler = scheduler;
        this.mainMenuFactory = mainMenuFactory;
        this.worldMenuFactory = worldMenuFactory;
    }

    public void start() {
        stop();
        int ticks = Math.max(1, config.getQueueActionBar().getUpdateTicks());
        task = scheduler.runGlobalTimer(this::tick, ticks, ticks);
    }

    public void stop() {
        scheduler.cancel(task);
        task = null;
    }

    private void tick() {
        tickActionBar();
        tickMenus();
    }

    private void tickActionBar() {
        ActionBarConfig actionBar = config.getQueueActionBar();
        if (!actionBar.isEnabled()) return;

        for (Map.Entry<UUID, String> entry : rtpManager.getQueuedPlayersSnapshot().entrySet()) {
            Player player = Bukkit.getPlayer(entry.getKey());
            if (player == null) continue;

            DestinationConfig destination = config.getDestination(entry.getValue());
            String worldName = destination != null ? destination.getDisplayName() : entry.getValue();

            Map<String, String> placeholders = Map.of(
                    "%world_name%", worldName,
                    "%world_queue_size%", String.valueOf(rtpManager.getQueueSize(entry.getValue())),
                    "%leave_command%", config.getCommands().getLeave().getCommand());

            player.sendActionBar(TextUtil.renderFor(player, actionBar.getMessage(), placeholders));
        }
    }

    private void tickMenus() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!(player.getOpenInventory().getTopInventory().getHolder() instanceof MenuHolder holder)) continue;
            if (holder.getInventory() == null) continue;

            if (holder.getType() == MenuHolder.MenuType.MAIN) {
                mainMenuFactory.populate(holder.getInventory(), player);
            } else {
                worldMenuFactory.populate(holder.getInventory(), holder, player);
            }
        }
    }
}
