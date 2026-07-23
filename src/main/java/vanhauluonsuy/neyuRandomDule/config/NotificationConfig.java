package vanhauluonsuy.neyuRandomDule.config;

import org.bukkit.configuration.ConfigurationSection;

/** The {@code queue-notifications:} section: server-wide broadcast when someone joins/leaves a queue. */
public final class NotificationConfig {

    private final boolean enabled;
    private final boolean includeActor;

    private NotificationConfig(boolean enabled, boolean includeActor) {
        this.enabled = enabled;
        this.includeActor = includeActor;
    }

    public static NotificationConfig load(ConfigurationSection section) {
        if (section == null) {
            return new NotificationConfig(false, false);
        }
        return new NotificationConfig(section.getBoolean("enabled", true), section.getBoolean("include-actor", false));
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isIncludeActor() {
        return includeActor;
    }
}
