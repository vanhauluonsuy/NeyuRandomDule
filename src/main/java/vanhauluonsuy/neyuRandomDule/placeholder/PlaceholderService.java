package vanhauluonsuy.neyuRandomDule.placeholder;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

/**
 * Optional bridge to PlaceholderAPI so admins can embed other plugins' placeholders
 * (e.g. %player_ping%, %vault_eco_balance%) directly inside this plugin's config strings.
 * A no-op passthrough when PlaceholderAPI isn't installed.
 */
public final class PlaceholderService {

    private static final boolean AVAILABLE = Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI");

    private PlaceholderService() {
    }

    public static boolean isAvailable() {
        return AVAILABLE;
    }

    public static String apply(OfflinePlayer player, String text) {
        if (!AVAILABLE || player == null || text == null || text.isEmpty()) return text;
        return Bridge.setPlaceholders(player, text);
    }

    /** Isolated so the PlaceholderAPI class is only linked when the plugin is actually present. */
    private static final class Bridge {
        static String setPlaceholders(OfflinePlayer player, String text) {
            return me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(player, text);
        }
    }
}
