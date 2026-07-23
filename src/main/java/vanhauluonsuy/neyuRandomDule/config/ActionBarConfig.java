package vanhauluonsuy.neyuRandomDule.config;

import org.bukkit.configuration.ConfigurationSection;

/** The {@code queue-actionbar:} section: continuous status line shown while a player is queued. */
public final class ActionBarConfig {

    private final boolean enabled;
    private final int updateTicks;
    private final String message;

    private ActionBarConfig(boolean enabled, int updateTicks, String message) {
        this.enabled = enabled;
        this.updateTicks = updateTicks;
        this.message = message;
    }

    public static ActionBarConfig load(ConfigurationSection section) {
        if (section == null) {
            return new ActionBarConfig(false, 20, "");
        }
        boolean enabled = section.getBoolean("enabled", true);
        int updateTicks = Math.max(1, section.getInt("update-ticks", 20));
        String message = section.getString("message", "");
        return new ActionBarConfig(enabled, updateTicks, message);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public int getUpdateTicks() {
        return updateTicks;
    }

    public String getMessage() {
        return message;
    }
}
