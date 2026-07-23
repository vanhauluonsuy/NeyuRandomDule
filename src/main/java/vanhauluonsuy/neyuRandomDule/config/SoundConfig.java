package vanhauluonsuy.neyuRandomDule.config;

import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.Locale;
import java.util.logging.Logger;

/** A single configurable sound cue (enabled flag, sound key, volume, pitch). */
public final class SoundConfig {

    private boolean enabled;
    private Sound sound;
    private float volume = 1.0f;
    private float pitch = 1.0f;

    public static SoundConfig load(ConfigurationSection section, Logger logger, String key) {
        SoundConfig cfg = new SoundConfig();
        if (section == null) {
            cfg.enabled = false;
            return cfg;
        }

        cfg.enabled = section.getBoolean("enabled", false);
        cfg.volume = (float) section.getDouble("volume", 1.0);
        cfg.pitch = (float) section.getDouble("pitch", 1.0);

        if (cfg.enabled) {
            String raw = section.getString("sound", "");
            String soundName = raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT);
            Sound sound = Registry.SOUNDS.get(NamespacedKey.minecraft(soundName));
            if (sound == null) {
                sound = Registry.SOUNDS.get(NamespacedKey.minecraft(soundName.replace('.', '_')));
            }
            if (sound == null) {
                logger.warning("[NeyuRandomDule] Unknown sound '" + raw + "' for '" + key + "'.");
                cfg.enabled = false;
            } else {
                cfg.sound = sound;
            }
        }

        return cfg;
    }

    public void play(Player player) {
        play(player, player.getLocation());
    }

    public void play(Player player, Location location) {
        if (enabled && sound != null) {
            player.playSound(location, sound, volume, pitch);
        }
    }
}
