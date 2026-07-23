package vanhauluonsuy.neyuRandomDule.gui;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.profile.PlayerProfile;
import vanhauluonsuy.neyuRandomDule.config.MenuIcon;
import vanhauluonsuy.neyuRandomDule.util.HeadTextureUtil;
import vanhauluonsuy.neyuRandomDule.util.TextUtil;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Turns a {@link MenuIcon} into a real {@link ItemStack}: material or head texture, CustomModelData, name and lore. */
public final class ItemBuilder {

    private ItemBuilder() {
    }

    public static ItemStack build(MenuIcon icon, Player viewer, Map<String, String> placeholders) {
        Material material = icon.hasHead() ? Material.PLAYER_HEAD : icon.getMaterial();
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();

        if (meta != null) {
            if (icon.getCustomModelData() != null) {
                meta.setCustomModelData(icon.getCustomModelData());
            }
            if (icon.hasHead() && meta instanceof SkullMeta skullMeta) {
                applyHead(skullMeta, icon);
            }
            if (!icon.getName().isEmpty()) {
                meta.setDisplayName(TextUtil.renderFor(viewer, icon.getName(), placeholders));
            }
            List<String> lore = icon.getLore().stream()
                    .map(line -> TextUtil.renderFor(viewer, line, placeholders))
                    .collect(Collectors.toList());
            meta.setLore(lore);
            stack.setItemMeta(meta);
        }

        return stack;
    }

    private static void applyHead(SkullMeta meta, MenuIcon icon) {
        if (icon.getHeadTexture() != null) {
            PlayerProfile profile = HeadTextureUtil.fromBase64(icon.getHeadTexture());
            if (profile != null) meta.setOwnerProfile(profile);
        } else if (icon.getHeadOwner() != null) {
            meta.setOwner(icon.getHeadOwner());
        }
    }
}
