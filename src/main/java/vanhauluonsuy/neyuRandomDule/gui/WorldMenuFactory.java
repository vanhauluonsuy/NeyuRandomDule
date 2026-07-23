package vanhauluonsuy.neyuRandomDule.gui;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import vanhauluonsuy.neyuRandomDule.config.ConfigManager;
import vanhauluonsuy.neyuRandomDule.config.DestinationConfig;
import vanhauluonsuy.neyuRandomDule.config.MenuIcon;
import vanhauluonsuy.neyuRandomDule.config.WorldMenuConfig;
import vanhauluonsuy.neyuRandomDule.rtp.RtpManager;
import vanhauluonsuy.neyuRandomDule.util.TextUtil;

import java.util.Map;

/** Builds/refreshes the destination-select menu: one icon per enabled world/pool, generated automatically. */
public final class WorldMenuFactory {

    private final ConfigManager config;
    private final RtpManager rtpManager;

    public WorldMenuFactory(ConfigManager config, RtpManager rtpManager) {
        this.config = config;
        this.rtpManager = rtpManager;
    }

    public Inventory build(Player viewer) {
        WorldMenuConfig menu = config.getWorldMenu();
        MenuHolder holder = new MenuHolder(MenuHolder.MenuType.WORLD_SELECT);
        Inventory inventory = Bukkit.createInventory(holder, menu.getContainer().getSize(), TextUtil.color(menu.getContainer().getTitle()));
        holder.setInventory(inventory);
        populate(inventory, holder, viewer);
        return inventory;
    }

    /** Re-renders the dynamic items of an already-open world-select inventory without closing it. */
    public void populate(Inventory inventory, MenuHolder holder, Player viewer) {
        WorldMenuConfig menu = config.getWorldMenu();
        MenuUtil.fill(inventory, menu.getContainer());
        holder.getSlotDestinations().clear();

        for (DestinationConfig destination : config.getEnabledDestinations()) {
            if (destination.getPermission() != null && viewer != null && !viewer.hasPermission(destination.getPermission())) {
                continue;
            }

            MenuIcon icon = destination.getMenuIcon();
            if (!icon.isEnabled() || icon.getSlot() < 0 || icon.getSlot() >= inventory.getSize()) continue;

            Map<String, String> placeholders = Map.of(
                    "%world%", destination.getId(),
                    "%world_name%", destination.getDisplayName(),
                    "%world_queue_size%", String.valueOf(rtpManager.getQueueSize(destination.getId())));

            inventory.setItem(icon.getSlot(), ItemBuilder.build(icon, viewer, placeholders));
            holder.getSlotDestinations().put(icon.getSlot(), destination.getId());
        }
    }
}
