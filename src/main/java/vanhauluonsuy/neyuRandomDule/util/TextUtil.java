package vanhauluonsuy.neyuRandomDule.util;

import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import vanhauluonsuy.neyuRandomDule.placeholder.PlaceholderService;

import java.util.Map;

public final class TextUtil {

    private TextUtil() {
    }

    public static String color(String text) {
        return text == null ? "" : ChatColor.translateAlternateColorCodes('&', text);
    }

    public static String placeholders(String text, Map<String, String> values) {
        if (text == null) return "";
        String result = text;
        for (Map.Entry<String, String> entry : values.entrySet()) {
            result = result.replace(entry.getKey(), entry.getValue());
        }
        return result;
    }

    public static String render(String text, Map<String, String> values) {
        return color(placeholders(text, values));
    }

    /** Substitutes our own placeholders, then PlaceholderAPI's (if installed), then colorizes. */
    public static String renderFor(OfflinePlayer viewer, String text, Map<String, String> values) {
        String substituted = placeholders(text, values);
        String withExternal = PlaceholderService.apply(viewer, substituted);
        return color(withExternal);
    }
}
