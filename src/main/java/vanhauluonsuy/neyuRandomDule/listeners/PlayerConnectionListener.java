package vanhauluonsuy.neyuRandomDule.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import vanhauluonsuy.neyuRandomDule.rtp.RtpManager;

/** Cleans up queue/countdown state when a player disconnects, wherever they were in the flow. */
public final class PlayerConnectionListener implements Listener {

    private final RtpManager rtpManager;

    public PlayerConnectionListener(RtpManager rtpManager) {
        this.rtpManager = rtpManager;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        rtpManager.handleQuit(event.getPlayer());
    }
}
