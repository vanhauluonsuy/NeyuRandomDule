package vanhauluonsuy.neyuRandomDule.config;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

/**
 * A single random-teleport destination the player can queue for: either one concrete world
 * (from {@code worlds:}) or a pool grouping several worlds (from {@code pools:}). Matchmaking
 * treats both the same way; a pool just picks one of its member worlds at random per attempt.
 */
public final class DestinationConfig {

    private final String id;
    private final boolean pool;
    private final boolean enabled;
    private final String displayName;
    private final String permission;
    private final List<String> worldNames;
    private final MenuIcon menuIcon;

    private DestinationConfig(String id, boolean pool, boolean enabled, String displayName,
                               String permission, List<String> worldNames, MenuIcon menuIcon) {
        this.id = id;
        this.pool = pool;
        this.enabled = enabled;
        this.displayName = displayName;
        this.permission = permission;
        this.worldNames = worldNames;
        this.menuIcon = menuIcon;
    }

    public static DestinationConfig loadWorld(String id, ConfigurationSection section, Logger logger) {
        boolean enabled = section.getBoolean("enabled", true);
        String displayName = section.getString("display-name", id);
        String permission = trimToNull(section.getString("permission", null));
        MenuIcon icon = MenuIcon.load(section.getConfigurationSection("menu"), logger, id, 0, Material.GRASS_BLOCK);
        return new DestinationConfig(id, false, enabled, displayName, permission, List.of(id), icon);
    }

    public static DestinationConfig loadPool(String id, ConfigurationSection section, Logger logger) {
        boolean enabled = section.getBoolean("enabled", true);
        String displayName = section.getString("display-name", id);
        String permission = trimToNull(section.getString("permission", null));
        List<String> worldNames = new ArrayList<>(section.getStringList("worlds"));
        MenuIcon icon = MenuIcon.load(section.getConfigurationSection("menu"), logger, id, 0, Material.ENDER_PEARL);
        return new DestinationConfig(id, true, enabled, displayName, permission, worldNames, icon);
    }

    private static String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public String getId() {
        return id;
    }

    public boolean isPool() {
        return pool;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** Permission node required to queue for this destination, or null if anyone may. */
    public String getPermission() {
        return permission;
    }

    /** For a plain world this is a single-element list; for a pool, its member worlds. */
    public List<String> getWorldNames() {
        return Collections.unmodifiableList(worldNames);
    }

    public MenuIcon getMenuIcon() {
        return menuIcon;
    }
}
