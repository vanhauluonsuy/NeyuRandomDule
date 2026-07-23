package vanhauluonsuy.neyuRandomDule.rtp;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;

import java.util.UUID;

/** A matched pair of players counting down towards a random teleport into one destination. */
public final class RtpSession {

    private final String destinationId;
    private final UUID first;
    private final UUID second;

    private ScheduledTask countdownTask;
    private boolean cancelled;

    public RtpSession(String destinationId, UUID first, UUID second) {
        this.destinationId = destinationId;
        this.first = first;
        this.second = second;
    }

    public String getDestinationId() {
        return destinationId;
    }

    public UUID getFirst() {
        return first;
    }

    public UUID getSecond() {
        return second;
    }

    public UUID getOpponent(UUID player) {
        if (player.equals(first)) return second;
        if (player.equals(second)) return first;
        return null;
    }

    public boolean contains(UUID player) {
        return player.equals(first) || player.equals(second);
    }

    public ScheduledTask getCountdownTask() {
        return countdownTask;
    }

    public void setCountdownTask(ScheduledTask countdownTask) {
        this.countdownTask = countdownTask;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
}
