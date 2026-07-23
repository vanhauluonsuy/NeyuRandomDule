package vanhauluonsuy.neyuRandomDule.api;

import org.bukkit.entity.Player;
import vanhauluonsuy.neyuRandomDule.rtp.RtpManager;

/**
 * Small public API for other plugins to hook into Random Pair TP. Obtain it via
 * {@code NeyuRandomDule#getApi()}.
 */
public final class RandomPairTpApi {

    private final RtpManager rtpManager;

    public RandomPairTpApi(RtpManager rtpManager) {
        this.rtpManager = rtpManager;
    }

    /** Queues the player for the given destination id (a world or pool key from config.yml). */
    public void joinQueue(Player player, String destinationId) {
        rtpManager.joinQueue(player, destinationId);
    }

    /** Leaves the queue, or cancels an in-progress match if the player has already been paired. */
    public void leaveQueue(Player player) {
        rtpManager.leaveQueueOrCancel(player);
    }

    public boolean isQueued(Player player) {
        return rtpManager.isQueued(player.getUniqueId());
    }

    public boolean isInCountdown(Player player) {
        return rtpManager.isInCountdown(player.getUniqueId());
    }

    public int getQueueSize(String destinationId) {
        return rtpManager.getQueueSize(destinationId);
    }

    public int getTotalQueueSize() {
        return rtpManager.getTotalQueueSize();
    }
}
