package vanhauluonsuy.neyuRandomDule.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.HashMap;
import java.util.Map;

/** Marker holder identifying our inventories in click/drag listeners, and carrying enough state to refresh them in place. */
public final class MenuHolder implements InventoryHolder {

    public enum MenuType {
        MAIN,
        WORLD_SELECT
    }

    private final MenuType type;
    private Inventory inventory;

    /** Only populated for {@link MenuType#WORLD_SELECT}: slot -> destination id. */
    private final Map<Integer, String> slotDestinations = new HashMap<>();

    public MenuHolder(MenuType type) {
        this.type = type;
    }

    public MenuType getType() {
        return type;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public Map<Integer, String> getSlotDestinations() {
        return slotDestinations;
    }
}
