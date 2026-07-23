package vanhauluonsuy.neyuRandomDule.config;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Fully data-driven inventory icon: slot, material (or a player-head texture/owner override),
 * optional CustomModelData, display name and lore. Used for every clickable/decorative item
 * in every menu (main menu buttons, per-world/per-pool destination icons).
 */
public final class MenuIcon {

    private final boolean enabled;
    private final int slot;
    private final Material material;
    private final Integer customModelData;
    private final String headTexture;
    private final String headOwner;
    private final String name;
    private final List<String> lore;

    private MenuIcon(boolean enabled, int slot, Material material, Integer customModelData,
                      String headTexture, String headOwner, String name, List<String> lore) {
        this.enabled = enabled;
        this.slot = slot;
        this.material = material;
        this.customModelData = customModelData;
        this.headTexture = headTexture;
        this.headOwner = headOwner;
        this.name = name;
        this.lore = lore;
    }

    public static MenuIcon disabled() {
        return new MenuIcon(false, 0, Material.AIR, null, null, null, "", new ArrayList<>());
    }

    public static MenuIcon load(ConfigurationSection section, Logger logger, String key, int defaultSlot, Material defaultMaterial) {
        if (section == null) {
            return disabled();
        }

        boolean enabled = section.getBoolean("enabled", true);
        int slot = section.getInt("slot", defaultSlot);

        String matName = section.getString("material", defaultMaterial.name());
        Material material = Material.matchMaterial(matName == null ? defaultMaterial.name() : matName);
        if (material == null) {
            logger.warning("[NeyuRandomDule] Unknown material '" + matName + "' for icon '" + key + "', using " + defaultMaterial + ".");
            material = defaultMaterial;
        }

        Integer customModelData = section.contains("custom-model-data") ? section.getInt("custom-model-data") : null;

        String headTexture = trimToNull(section.getString("head-texture", null));
        String headOwner = trimToNull(section.getString("head-owner", null));

        String name = section.getString("name", "");
        List<String> lore = new ArrayList<>(section.getStringList("lore"));

        return new MenuIcon(enabled, slot, material, customModelData, headTexture, headOwner, name, lore);
    }

    private static String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public int getSlot() {
        return slot;
    }

    public Material getMaterial() {
        return material;
    }

    public Integer getCustomModelData() {
        return customModelData;
    }

    public String getHeadTexture() {
        return headTexture;
    }

    public String getHeadOwner() {
        return headOwner;
    }

    public boolean hasHead() {
        return headTexture != null || headOwner != null;
    }

    public String getName() {
        return name;
    }

    public List<String> getLore() {
        return lore;
    }
}
