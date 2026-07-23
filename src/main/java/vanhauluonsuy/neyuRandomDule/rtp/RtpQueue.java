package vanhauluonsuy.neyuRandomDule.rtp;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.UUID;

/** FIFO waiting queue of players looking for a random-teleport partner, for one destination. */
public final class RtpQueue {

    private final LinkedHashSet<UUID> waiting = new LinkedHashSet<>();

    public boolean add(UUID player) {
        return waiting.add(player);
    }

    /** Puts the player back at the very front of the queue (used when their match is cancelled). */
    public void addFirst(UUID player) {
        waiting.remove(player);
        LinkedHashSet<UUID> reordered = new LinkedHashSet<>();
        reordered.add(player);
        reordered.addAll(waiting);
        waiting.clear();
        waiting.addAll(reordered);
    }

    public boolean remove(UUID player) {
        return waiting.remove(player);
    }

    public boolean contains(UUID player) {
        return waiting.contains(player);
    }

    public int size() {
        return waiting.size();
    }

    public boolean hasPair() {
        return waiting.size() >= 2;
    }

    /** Removes and returns the two longest-waiting players, or null if fewer than 2 are queued. */
    public UUID[] popPair() {
        if (waiting.size() < 2) return null;
        Iterator<UUID> iterator = waiting.iterator();
        UUID a = iterator.next();
        iterator.remove();
        UUID b = iterator.next();
        iterator.remove();
        return new UUID[]{a, b};
    }
}
