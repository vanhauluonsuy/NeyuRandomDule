package vanhauluonsuy.neyuRandomDule.location;

import org.bukkit.Location;

/** A pair of duel spawn locations, already facing each other. */
public final class PairLocation {

    private final Location first;
    private final Location second;

    public PairLocation(Location first, Location second) {
        this.first = first;
        this.second = second;
    }

    public Location getFirst() {
        return first;
    }

    public Location getSecond() {
        return second;
    }
}
