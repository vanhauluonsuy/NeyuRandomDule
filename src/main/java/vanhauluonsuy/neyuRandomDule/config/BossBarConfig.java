package vanhauluonsuy.neyuRandomDule.config;

import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.configuration.ConfigurationSection;

import java.util.Locale;
import java.util.logging.Logger;

/** The {@code bossbar:} section: shown to a matched pair during the pre-teleport countdown. */
public final class BossBarConfig {

    private final boolean enabled;
    private final String title;
    private final BarColor color;
    private final BarStyle style;

    private BossBarConfig(boolean enabled, String title, BarColor color, BarStyle style) {
        this.enabled = enabled;
        this.title = title;
        this.color = color;
        this.style = style;
    }

    public static BossBarConfig load(ConfigurationSection section, Logger logger) {
        if (section == null) {
            return new BossBarConfig(false, "", BarColor.GREEN, BarStyle.SOLID);
        }

        boolean enabled = section.getBoolean("enabled", true);
        String title = section.getString("title", "");

        BarColor color;
        try {
            color = BarColor.valueOf(section.getString("color", "GREEN").trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            logger.warning("[NeyuRandomDule] Unknown bossbar color, using GREEN.");
            color = BarColor.GREEN;
        }

        BarStyle style;
        try {
            style = BarStyle.valueOf(section.getString("style", "SOLID").trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            logger.warning("[NeyuRandomDule] Unknown bossbar style, using SOLID.");
            style = BarStyle.SOLID;
        }

        return new BossBarConfig(enabled, title, color, style);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getTitle() {
        return title;
    }

    public BarColor getColor() {
        return color;
    }

    public BarStyle getStyle() {
        return style;
    }
}
