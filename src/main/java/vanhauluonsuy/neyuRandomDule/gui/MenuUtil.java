package vanhauluonsuy.neyuRandomDule.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vanhauluonsuy.neyuRandomDule.config.MenuContainerConfig;
import vanhauluonsuy.neyuRandomDule.util.TextUtil;

/** Shared filler-pane painting for both the main menu and the world-select menu. */
final class MenuUtil {

    private MenuUtil() {
    }

    static void fill(Inventory inventory, MenuContainerConfig container) {
        if (!container.isFillerEnabled()) return;

        ItemStack filler = new ItemStack(container.getFillerMaterial());
        ItemMeta meta = filler.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(TextUtil.color(container.getFillerName()));
            filler.setItemMeta(meta);
        }

        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, filler);
        }
    }
}
