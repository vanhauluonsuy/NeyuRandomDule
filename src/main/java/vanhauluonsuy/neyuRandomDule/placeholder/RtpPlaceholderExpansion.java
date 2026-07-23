package vanhauluonsuy.neyuRandomDule.placeholder;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import vanhauluonsuy.neyuRandomDule.rtp.RtpManager;

/**
 * Exposes {@code %rtp_queue_total%}, {@code %rtp_queue_<destination>%} and {@code %rtp_status%}.
 * Only constructed/registered when the PlaceholderAPI plugin is actually installed.
 */
public final class RtpPlaceholderExpansion extends PlaceholderExpansion {

    private final RtpManager rtpManager;

    public RtpPlaceholderExpansion(RtpManager rtpManager) {
        this.rtpManager = rtpManager;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "rtp";
    }

    @Override
    public @NotNull String getAuthor() {
        return "vanhauluonsuy";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        if (params.equalsIgnoreCase("queue_total")) {
            return String.valueOf(rtpManager.getTotalQueueSize());
        }
        if (params.startsWith("queue_")) {
            String destinationId = params.substring("queue_".length());
            return String.valueOf(rtpManager.getQueueSize(destinationId));
        }
        if (params.equalsIgnoreCase("status") && player != null) {
            return rtpManager.isQueued(player.getUniqueId())
                    ? "queued"
                    : (rtpManager.isInCountdown(player.getUniqueId()) ? "countdown" : "idle");
        }
        return null;
    }
}
