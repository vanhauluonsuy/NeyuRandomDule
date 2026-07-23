package vanhauluonsuy.neyuRandomDule.config;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

/** Shared "chrome" of a menu inventory: title, size and filler pane. Used by both the main menu and the world-select menu. */
public final class MenuContainerConfig {

    private final String title;
    private final int size;
    private final boolean fillerEnabled;
    private final Material fillerMaterial;
    private final String fillerName;

    private MenuContainerConfig(String title, int size, boolean fillerEnabled, Material fillerMaterial, String fillerName) {
        this.title = title;
        this.size = size;
        this.fillerEnabled = fillerEnabled;
        this.fillerMaterial = fillerMaterial;
        this.fillerName = fillerName;
    }

    public static MenuContainerConfig load(ConfigurationSection section, String defaultTitle) {
        if (section == null) {
            return new MenuContainerConfig(defaultTitle, 27, false, Material.AIR, " ");
        }

        String title = section.getString("title", defaultTitle);

        int size = section.getInt("size", 27);
        size = Math.max(9, Math.min(54, (size / 9) * 9 == size ? size : ((size / 9) + 1) * 9));

        ConfigurationSection fillerSection = section.getConfigurationSection("filler");
        boolean fillerEnabled = fillerSection != null && fillerSection.getBoolean("enabled", false);
        String fillerMatName = fillerSection != null ? fillerSection.getString("material", "GRAY_STAINED_GLASS_PANE") : "GRAY_STAINED_GLASS_PANE";
        Material fillerMaterial = Material.matchMaterial(fillerMatName == null ? "GRAY_STAINED_GLASS_PANE" : fillerMatName);
        if (fillerMaterial == null) fillerMaterial = Material.GRAY_STAINED_GLASS_PANE;
        String fillerName = fillerSection != null ? fillerSection.getString("name", " ") : " ";

        return new MenuContainerConfig(title, size, fillerEnabled, fillerMaterial, fillerName);
    }

    public String getTitle() {
        return title;
    }

    public int getSize() {
        return size;
    }

    public boolean isFillerEnabled() {
        return fillerEnabled;
    }

    public Material getFillerMaterial() {
        return fillerMaterial;
    }

    public String getFillerName() {
        return fillerName;
    }
}
