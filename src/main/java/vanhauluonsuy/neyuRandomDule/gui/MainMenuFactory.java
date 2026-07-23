package vanhauluonsuy.neyuRandomDule.gui;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import vanhauluonsuy.neyuRandomDule.config.ConfigManager;
import vanhauluonsuy.neyuRandomDule.config.MainMenuConfig;
import vanhauluonsuy.neyuRandomDule.config.MenuIcon;
import vanhauluonsuy.neyuRandomDule.rtp.RtpManager;
import vanhauluonsuy.neyuRandomDule.util.TextUtil;

import java.util.Map;

/** Builds/refreshes the main "Random Pair TP" menu (join/leave/info/close). */
public final class MainMenuFactory {

    private final ConfigManager config;
    private final RtpManager rtpManager;

    public MainMenuFactory(ConfigManager config, RtpManager rtpManager) {
        this.config = config;
        this.rtpManager = rtpManager;
    }

    public Inventory build(Player viewer) {
        MainMenuConfig menu = config.getMainMenu();
        MenuHolder holder = new MenuHolder(MenuHolder.MenuType.MAIN);
        Inventory inventory = Bukkit.createInventory(holder, menu.getContainer().getSize(), TextUtil.color(menu.getContainer().getTitle()));
        holder.setInventory(inventory);
        populate(inventory, viewer);
        return inventory;
    }

    /** Re-renders the dynamic items of an already-open main menu inventory without closing it. */
    public void populate(Inventory inventory, Player viewer) {
        MainMenuConfig menu = config.getMainMenu();
        MenuUtil.fill(inventory, menu.getContainer());

        Map<String, String> placeholders = Map.of(
                "%queue_size%", String.valueOf(rtpManager.getTotalQueueSize()),
                "%distance%", String.valueOf((long) config.getTeleport().getPlayerDistance()),
                "%world_count%", String.valueOf(config.getEnabledDestinations().size()));

        placeIcon(inventory, menu.getJoin(), viewer, placeholders);
        placeIcon(inventory, menu.getLeave(), viewer, placeholders);
        placeIcon(inventory, menu.getInfo(), viewer, placeholders);
        placeIcon(inventory, menu.getClose(), viewer, placeholders);
    }

    private void placeIcon(Inventory inventory, MenuIcon icon, Player viewer, Map<String, String> placeholders) {
        if (!icon.isEnabled() || icon.getSlot() < 0 || icon.getSlot() >= inventory.getSize()) return;
        inventory.setItem(icon.getSlot(), ItemBuilder.build(icon, viewer, placeholders));
    }
}
