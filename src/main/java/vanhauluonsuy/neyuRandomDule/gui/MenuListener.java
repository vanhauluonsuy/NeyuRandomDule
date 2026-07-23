package vanhauluonsuy.neyuRandomDule.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import vanhauluonsuy.neyuRandomDule.config.ConfigManager;
import vanhauluonsuy.neyuRandomDule.config.MainMenuConfig;
import vanhauluonsuy.neyuRandomDule.rtp.RtpManager;

public final class MenuListener implements Listener {

    private final ConfigManager config;
    private final RtpManager rtpManager;
    private final WorldMenuFactory worldMenuFactory;

    public MenuListener(ConfigManager config, RtpManager rtpManager, WorldMenuFactory worldMenuFactory) {
        this.config = config;
        this.rtpManager = rtpManager;
        this.worldMenuFactory = worldMenuFactory;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof MenuHolder holder)) return;
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!(event.getClickedInventory() != null && event.getClickedInventory().getHolder() instanceof MenuHolder)) return;

        int slot = event.getSlot();
        config.getSound("gui-click").play(player);

        if (holder.getType() == MenuHolder.MenuType.MAIN) {
            handleMainMenuClick(player, slot);
        } else {
            String destinationId = holder.getSlotDestinations().get(slot);
            if (destinationId != null) {
                player.closeInventory();
                rtpManager.joinQueue(player, destinationId);
            }
        }
    }

    private void handleMainMenuClick(Player player, int slot) {
        MainMenuConfig menu = config.getMainMenu();

        if (menu.getJoin().isEnabled() && slot == menu.getJoin().getSlot()) {
            player.closeInventory();
            player.openInventory(worldMenuFactory.build(player));
        } else if (menu.getLeave().isEnabled() && slot == menu.getLeave().getSlot()) {
            player.closeInventory();
            rtpManager.leaveQueueOrCancel(player);
        } else if (menu.getClose().isEnabled() && slot == menu.getClose().getSlot()) {
            player.closeInventory();
        }
        // info slot is purely decorative.
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof MenuHolder) {
            event.setCancelled(true);
        }
    }
}
