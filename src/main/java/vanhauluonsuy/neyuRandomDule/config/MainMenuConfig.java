package vanhauluonsuy.neyuRandomDule.config;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

import java.util.logging.Logger;

/** The main "Random Pair TP" menu: a container plus its four fixed buttons (join/leave/info/close). */
public final class MainMenuConfig {

    private final boolean enabled;
    private final MenuContainerConfig container;
    private final MenuIcon join;
    private final MenuIcon leave;
    private final MenuIcon info;
    private final MenuIcon close;

    private MainMenuConfig(boolean enabled, MenuContainerConfig container, MenuIcon join, MenuIcon leave, MenuIcon info, MenuIcon close) {
        this.enabled = enabled;
        this.container = container;
        this.join = join;
        this.leave = leave;
        this.info = info;
        this.close = close;
    }

    public static MainMenuConfig load(ConfigurationSection section, Logger logger) {
        if (section == null) {
            return new MainMenuConfig(true, MenuContainerConfig.load(null, "&8Random Pair TP"),
                    MenuIcon.disabled(), MenuIcon.disabled(), MenuIcon.disabled(), MenuIcon.disabled());
        }

        boolean enabled = section.getBoolean("enabled", true);
        MenuContainerConfig container = MenuContainerConfig.load(section, "&8Random Pair TP");

        MenuIcon join = MenuIcon.load(section.getConfigurationSection("join"), logger, "join", 11, Material.LIME_DYE);
        MenuIcon leave = MenuIcon.load(section.getConfigurationSection("leave"), logger, "leave", 15, Material.RED_DYE);
        MenuIcon info = MenuIcon.load(section.getConfigurationSection("info"), logger, "info", 13, Material.COMPASS);
        MenuIcon close = MenuIcon.load(section.getConfigurationSection("close"), logger, "close", 22, Material.BARRIER);

        return new MainMenuConfig(enabled, container, join, leave, info, close);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public MenuContainerConfig getContainer() {
        return container;
    }

    public MenuIcon getJoin() {
        return join;
    }

    public MenuIcon getLeave() {
        return leave;
    }

    public MenuIcon getInfo() {
        return info;
    }

    public MenuIcon getClose() {
        return close;
    }
}
