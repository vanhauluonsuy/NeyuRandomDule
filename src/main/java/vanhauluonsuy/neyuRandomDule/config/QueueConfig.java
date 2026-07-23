package vanhauluonsuy.neyuRandomDule.config;

import org.bukkit.configuration.ConfigurationSection;

/** The {@code queue:} section: general queue behaviour flags. */
public final class QueueConfig {

    private final boolean openMenuOnBaseCommand;

    private QueueConfig(boolean openMenuOnBaseCommand) {
        this.openMenuOnBaseCommand = openMenuOnBaseCommand;
    }

    public static QueueConfig load(ConfigurationSection section) {
        if (section == null) {
            return new QueueConfig(true);
        }
        return new QueueConfig(section.getBoolean("open-menu-on-base-command", true));
    }

    /** When true, invoking the "open" command with no arguments shows the main menu. */
    public boolean isOpenMenuOnBaseCommand() {
        return openMenuOnBaseCommand;
    }
}
