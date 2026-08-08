package vanhauluonsuy.neyuRandomDule.rtp;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import vanhauluonsuy.neyuRandomDule.NeyuRandomDule;
import vanhauluonsuy.neyuRandomDule.boss.BossBarManager;
import vanhauluonsuy.neyuRandomDule.config.ConfigManager;
import vanhauluonsuy.neyuRandomDule.config.DestinationConfig;
import vanhauluonsuy.neyuRandomDule.config.NotificationConfig;
import vanhauluonsuy.neyuRandomDule.location.PairLocation;
import vanhauluonsuy.neyuRandomDule.location.SafeLocationFinder;
import vanhauluonsuy.neyuRandomDule.scheduler.FoliaScheduler;
import vanhauluonsuy.neyuRandomDule.util.TextUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Orchestrates the whole random-pair-teleport lifecycle: per-destination queues, matchmaking,
 * countdown and the final one-way teleport. There is deliberately no "fight" or "return" phase:
 * once the teleport succeeds the session simply ends.
 *
 * <p>Every public <em>mutating</em> entry point (and every continuation touching shared state) is
 * funnelled through {@link FoliaScheduler#runGlobal} so writes only ever happen on one thread, even
 * though callers may invoke us from any per-entity/region thread on Folia. The read-only query
 * methods below are called directly on the calling (region) thread by menus/placeholders/the status
 * command, so the maps themselves are {@link ConcurrentHashMap} - plain {@link LinkedHashMap} is not
 * safe to read on one thread while the global-region thread mutates it on another.
 */
public final class RtpManager {

    private final NeyuRandomDule plugin;
    private final ConfigManager config;
    private final FoliaScheduler scheduler;
    private final BossBarManager bossBarManager;

    private final Map<String, RtpQueue> queues = new ConcurrentHashMap<>();
    private final Map<UUID, String> playerDestination = new ConcurrentHashMap<>();
    private final Map<UUID, RtpSession> sessions = new ConcurrentHashMap<>();
    private final Random random = new Random();

    public RtpManager(NeyuRandomDule plugin, ConfigManager config, FoliaScheduler scheduler, BossBarManager bossBarManager) {
        this.plugin = plugin;
        this.config = config;
        this.scheduler = scheduler;
        this.bossBarManager = bossBarManager;
    }

    // ---------------------------------------------------------------- queries

    public int getQueueSize(String destinationId) {
        RtpQueue q = queues.get(destinationId);
        return q == null ? 0 : q.size();
    }

    public int getTotalQueueSize() {
        return queues.values().stream().mapToInt(RtpQueue::size).sum();
    }

    public boolean isQueued(UUID id) {
        return playerDestination.containsKey(id);
    }

    public boolean isInCountdown(UUID id) {
        return sessions.containsKey(id);
    }

    public String getCurrentDestinationId(UUID id) {
        return playerDestination.get(id);
    }

    /** Snapshot of every currently-queued player and which destination they are waiting for. */
    public Map<UUID, String> getQueuedPlayersSnapshot() {
        return new LinkedHashMap<>(playerDestination);
    }

    private RtpQueue queueFor(String destinationId) {
        return queues.computeIfAbsent(destinationId, k -> new RtpQueue());
    }

    // ---------------------------------------------------------------- public actions

    public void joinQueue(Player player, String destinationId) {
        scheduler.runGlobal(() -> doJoinQueue(player, destinationId));
    }

    public void leaveQueueOrCancel(Player player) {
        scheduler.runGlobal(() -> doLeaveQueueOrCancel(player));
    }

    /** Called by the connection listener when a player disconnects, wherever they were in the flow. */
    public void handleQuit(Player player) {
        scheduler.runGlobal(() -> doHandleQuit(player));
    }

    // ---------------------------------------------------------------- join/leave

    private void doJoinQueue(Player player, String destinationId) {
        UUID id = player.getUniqueId();
        DestinationConfig destination = config.getDestination(destinationId);

        if (destination == null) {
            player.sendMessage(TextUtil.renderFor(player, config.getPrefix() + config.rawMessage("world-unavailable"),
                    Map.of("%world%", destinationId)));
            return;
        }
        if (!destination.isEnabled()) {
            player.sendMessage(TextUtil.renderFor(player, config.getPrefix() + config.rawMessage("world-disabled"),
                    Map.of("%world_name%", destination.getDisplayName())));
            return;
        }
        if (destination.getPermission() != null && !player.hasPermission(destination.getPermission())) {
            player.sendMessage(config.getMessage("no-permission"));
            return;
        }
        if (playerDestination.containsKey(id) || sessions.containsKey(id)) {
            player.sendMessage(config.getMessage("already-queued"));
            return;
        }

        playerDestination.put(id, destinationId);
        queueFor(destinationId).add(id);

        Map<String, String> ph = Map.of(
                "%world_name%", destination.getDisplayName(),
                "%world_queue_size%", String.valueOf(getQueueSize(destinationId)));
        player.sendMessage(TextUtil.renderFor(player, config.getPrefix() + config.rawMessage("joined"), ph));
        config.getSound("joined").play(player);

        broadcastQueueEvent(player, destination, "queue-join-broadcast");
        tryMatchmake(destinationId);
    }

    private void doLeaveQueueOrCancel(Player player) {
        UUID id = player.getUniqueId();

        String destId = playerDestination.remove(id);
        if (destId != null) {
            RtpQueue q = queues.get(destId);
            if (q != null) q.remove(id);

            DestinationConfig destination = config.getDestination(destId);
            String worldName = destination != null ? destination.getDisplayName() : destId;
            player.sendMessage(TextUtil.renderFor(player, config.getPrefix() + config.rawMessage("left"),
                    Map.of("%world_name%", worldName)));

            if (destination != null) broadcastQueueEvent(player, destination, "queue-leave-broadcast");
            return;
        }

        RtpSession session = sessions.get(id);
        if (session == null) {
            player.sendMessage(config.getMessage("not-queued"));
            return;
        }

        player.sendMessage(config.getMessage("left"));
        cancelSession(session, id, false);
    }

    private void doHandleQuit(Player player) {
        UUID id = player.getUniqueId();

        String destId = playerDestination.remove(id);
        if (destId != null) {
            RtpQueue q = queues.get(destId);
            if (q != null) q.remove(id);

            DestinationConfig destination = config.getDestination(destId);
            if (destination != null) broadcastQueueEvent(player, destination, "queue-leave-broadcast");
            return;
        }

        RtpSession session = sessions.get(id);
        if (session != null) {
            cancelSession(session, id, true);
        }
    }

    private void broadcastQueueEvent(Player actor, DestinationConfig destination, String messageKey) {
        NotificationConfig notif = config.getQueueNotifications();
        if (!notif.isEnabled()) return;

        Map<String, String> ph = Map.of(
                "%player%", actor.getName(),
                "%world_name%", destination.getDisplayName(),
                "%world_queue_size%", String.valueOf(getQueueSize(destination.getId())));
        String template = config.getPrefix() + config.rawMessage(messageKey);

        for (Player online : Bukkit.getOnlinePlayers()) {
            if (!notif.isIncludeActor() && online.getUniqueId().equals(actor.getUniqueId())) continue;
            online.sendMessage(TextUtil.renderFor(online, template, ph));
        }
    }

    // ---------------------------------------------------------------- matchmaking

    private void tryMatchmake(String destinationId) {
        RtpQueue q = queues.get(destinationId);
        if (q == null) return;
        while (q.hasPair()) {
            UUID[] pair = q.popPair();
            attemptMatch(destinationId, pair[0], pair[1]);
        }
    }

    private void attemptMatch(String destinationId, UUID idA, UUID idB) {
        playerDestination.remove(idA);
        playerDestination.remove(idB);

        Player playerA = Bukkit.getPlayer(idA);
        Player playerB = Bukkit.getPlayer(idB);

        if (playerA == null || playerB == null) {
            if (playerA != null) {
                playerDestination.put(idA, destinationId);
                queueFor(destinationId).add(idA);
            }
            if (playerB != null) {
                playerDestination.put(idB, destinationId);
                queueFor(destinationId).add(idB);
            }
            return;
        }

        beginCountdown(destinationId, playerA, playerB);
    }

    private void beginCountdown(String destinationId, Player playerA, Player playerB) {
        DestinationConfig destination = config.getDestination(destinationId);
        RtpSession session = new RtpSession(destinationId, playerA.getUniqueId(), playerB.getUniqueId());
        sessions.put(playerA.getUniqueId(), session);
        sessions.put(playerB.getUniqueId(), session);

        String worldName = destination != null ? destination.getDisplayName() : destinationId;
        playerA.sendMessage(TextUtil.renderFor(playerA, config.getPrefix() + config.rawMessage("partner-found"),
                Map.of("%partner%", playerB.getName(), "%world_name%", worldName)));
        playerB.sendMessage(TextUtil.renderFor(playerB, config.getPrefix() + config.rawMessage("partner-found"),
                Map.of("%partner%", playerA.getName(), "%world_name%", worldName)));
        config.getSound("matched").play(playerA);
        config.getSound("matched").play(playerB);

        bossBarManager.start(session, config.getBossBar(), playerA, playerB);

        int totalSeconds = Math.max(1, config.getTeleport().getCountdownSeconds());
        int[] remaining = {totalSeconds};
        ScheduledTask[] holder = new ScheduledTask[1];

        holder[0] = scheduler.runGlobalTimer(() -> {
            if (session.isCancelled()) {
                scheduler.cancel(holder[0]);
                return;
            }

            Player a = Bukkit.getPlayer(session.getFirst());
            Player b = Bukkit.getPlayer(session.getSecond());
            if (a == null || b == null) {
                // Safety net: handleQuit should already have cancelled the session by now.
                scheduler.cancel(holder[0]);
                return;
            }

            if (remaining[0] <= 0) {
                scheduler.cancel(holder[0]);
                onCountdownFinished(session);
                return;
            }

            Map<String, String> tickPh = Map.of("%seconds%", String.valueOf(remaining[0]));
            a.sendActionBar(TextUtil.renderFor(a, config.rawMessage("countdown"), tickPh));
            b.sendActionBar(TextUtil.renderFor(b, config.rawMessage("countdown"), tickPh));
            bossBarManager.update(session, TextUtil.renderFor(a, config.getBossBar().getTitle(), tickPh),
                    (double) remaining[0] / totalSeconds);

            remaining[0]--;
        }, 0, 20);

        session.setCountdownTask(holder[0]);
    }

    private void onCountdownFinished(RtpSession session) {
        if (session.isCancelled()) return;
        bossBarManager.stop(session);

        DestinationConfig destination = config.getDestination(session.getDestinationId());
        if (destination == null) {
            onLocationSearchFailed(session);
            return;
        }

        List<String> worldNames = new ArrayList<>(destination.getWorldNames());
        Collections.shuffle(worldNames, random);
        attemptTeleportSearch(session, worldNames, 0);
    }

    private void attemptTeleportSearch(RtpSession session, List<String> candidateWorldNames, int index) {
        if (session.isCancelled()) return;

        if (index >= candidateWorldNames.size()) {
            scheduler.runGlobal(() -> onLocationSearchFailed(session));
            return;
        }

        String worldName = candidateWorldNames.get(index);
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            if (config.isDebug()) plugin.getLogger().warning("[debug] World '" + worldName + "' is not loaded, skipping.");
            attemptTeleportSearch(session, candidateWorldNames, index + 1);
            return;
        }

        SafeLocationFinder finder = new SafeLocationFinder(config.getTeleport(), scheduler);
        finder.findPair(world, random).thenAccept(optionalPair -> {
            if (optionalPair.isPresent()) {
                PairLocation pair = optionalPair.get();
                scheduler.runGlobal(() -> onLocationFound(session, pair));
            } else {
                attemptTeleportSearch(session, candidateWorldNames, index + 1);
            }
        });
    }

    private void onLocationFound(RtpSession session, PairLocation pair) {
        if (session.isCancelled()) return;
        sessions.remove(session.getFirst());
        sessions.remove(session.getSecond());

        DestinationConfig destination = config.getDestination(session.getDestinationId());
        String worldName = destination != null ? destination.getDisplayName() : session.getDestinationId();
        String distanceText = String.valueOf((long) config.getTeleport().getPlayerDistance());
        Map<String, String> ph = Map.of("%world_name%", worldName, "%distance%", distanceText);

        Player playerA = Bukkit.getPlayer(session.getFirst());
        if (playerA != null) {
            playerA.teleportAsync(pair.getFirst());
            playerA.sendMessage(TextUtil.renderFor(playerA, config.getPrefix() + config.rawMessage("teleport-success"), ph));
            config.getSound("teleported").play(playerA);
        }

        Player playerB = Bukkit.getPlayer(session.getSecond());
        if (playerB != null) {
            playerB.teleportAsync(pair.getSecond());
            playerB.sendMessage(TextUtil.renderFor(playerB, config.getPrefix() + config.rawMessage("teleport-success"), ph));
            config.getSound("teleported").play(playerB);
        }
    }

    private void onLocationSearchFailed(RtpSession session) {
        if (session.isCancelled()) return;
        sessions.remove(session.getFirst());
        sessions.remove(session.getSecond());

        String destinationId = session.getDestinationId();

        Player playerA = Bukkit.getPlayer(session.getFirst());
        if (playerA != null) {
            playerA.sendMessage(config.getMessage("teleport-failed"));
            playerDestination.put(playerA.getUniqueId(), destinationId);
            queueFor(destinationId).add(playerA.getUniqueId());
        }

        Player playerB = Bukkit.getPlayer(session.getSecond());
        if (playerB != null) {
            playerB.sendMessage(config.getMessage("teleport-failed"));
            playerDestination.put(playerB.getUniqueId(), destinationId);
            queueFor(destinationId).add(playerB.getUniqueId());
        }

        tryMatchmake(destinationId);
    }

    private void cancelSession(RtpSession session, UUID leavingId, boolean disconnected) {
        session.setCancelled(true);
        if (session.getCountdownTask() != null) {
            scheduler.cancel(session.getCountdownTask());
        }
        bossBarManager.stop(session);
        sessions.remove(session.getFirst());
        sessions.remove(session.getSecond());

        UUID remainingId = session.getOpponent(leavingId);
        String destinationId = session.getDestinationId();
        DestinationConfig destination = config.getDestination(destinationId);
        String worldName = destination != null ? destination.getDisplayName() : destinationId;

        Player remaining = Bukkit.getPlayer(remainingId);
        if (remaining != null) {
            queueFor(destinationId).addFirst(remainingId);
            playerDestination.put(remainingId, destinationId);

            String key = disconnected ? "partner-left" : "partner-cancelled";
            remaining.sendMessage(TextUtil.renderFor(remaining, config.getPrefix() + config.rawMessage(key),
                    Map.of("%world_name%", worldName)));

            tryMatchmake(destinationId);
        }
    }
}
