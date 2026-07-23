package vanhauluonsuy.neyuRandomDule.config;

import org.bukkit.configuration.ConfigurationSection;

/** Chrome of the destination-select menu; the icons themselves are generated from enabled worlds/pools. */
public final class WorldMenuConfig {

    private final MenuContainerConfig container;

    private WorldMenuConfig(MenuContainerConfig container) {
        this.container = container;
    }

    public static WorldMenuConfig load(ConfigurationSection section) {
        return new WorldMenuConfig(MenuContainerConfig.load(section, "&8Chon World Random TP"));
    }

    public MenuContainerConfig getContainer() {
        return container;
    }
}
