package vanhauluonsuy.neyuRandomDule.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import vanhauluonsuy.neyuRandomDule.NeyuRandomDule;
import vanhauluonsuy.neyuRandomDule.util.TextUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads and exposes the entire {@code config.yml} for the Random Pair TP plugin.
 *
 * <p>{@code load()} normally only runs on the global region thread (see
 * {@link vanhauluonsuy.neyuRandomDule.NeyuRandomDule#reload}), but the getters below are called
 * directly from whatever per-player/region thread is rendering a menu or a command on Folia. Every
 * field is {@code volatile} and the collections are rebuilt into a fresh map and swapped in with a
 * single reference assignment rather than cleared/repopulated in place, so a concurrent reader
 * always sees either the fully-old or fully-new snapshot - never a torn, half-populated one.
 */
public final class ConfigManager {

    private final NeyuRandomDule plugin;

    private volatile boolean debug;

    private volatile CommandsConfig commands;
    private volatile ActionBarConfig queueActionBar;
    private volatile TeleportConfig teleport;
    private volatile QueueConfig queue;
    private volatile NotificationConfig queueNotifications;
    private volatile BossBarConfig bossBar;
    private volatile MainMenuConfig mainMenu;
    private volatile WorldMenuConfig worldMenu;

    private volatile Map<String, DestinationConfig> destinations = Map.of();

    private volatile String prefix = "";
    private volatile Map<String, String> messages = Map.of();
    private volatile Map<String, SoundConfig> sounds = Map.of();

    public ConfigManager(NeyuRandomDule plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        debug = config.getBoolean("debug", false);

        commands = CommandsConfig.load(config.getConfigurationSection("commands"));
        queueActionBar = ActionBarConfig.load(config.getConfigurationSection("queue-actionbar"));
        teleport = TeleportConfig.load(config.getConfigurationSection("teleport"), plugin.getLogger());
        queue = QueueConfig.load(config.getConfigurationSection("queue"));
        queueNotifications = NotificationConfig.load(config.getConfigurationSection("queue-notifications"));
        bossBar = BossBarConfig.load(config.getConfigurationSection("bossbar"), plugin.getLogger());
        mainMenu = MainMenuConfig.load(config.getConfigurationSection("menu"), plugin.getLogger());
        worldMenu = WorldMenuConfig.load(config.getConfigurationSection("world-menu"));

        Map<String, DestinationConfig> newDestinations = new LinkedHashMap<>();
        ConfigurationSection worldsSection = config.getConfigurationSection("worlds");
        if (worldsSection != null) {
            for (String key : worldsSection.getKeys(false)) {
                ConfigurationSection worldSection = worldsSection.getConfigurationSection(key);
                if (worldSection == null) continue;
                newDestinations.put(key, DestinationConfig.loadWorld(key, worldSection, plugin.getLogger()));
            }
        }
        ConfigurationSection poolsSection = config.getConfigurationSection("pools");
        if (poolsSection != null) {
            for (String key : poolsSection.getKeys(false)) {
                ConfigurationSection poolSection = poolsSection.getConfigurationSection(key);
                if (poolSection == null) continue;
                if (newDestinations.containsKey(key)) {
                    plugin.getLogger().warning("[NeyuRandomDule] pools." + key + " trung ten voi mot world, bo qua pool nay.");
                    continue;
                }
                newDestinations.put(key, DestinationConfig.loadPool(key, poolSection, plugin.getLogger()));
            }
        }
        destinations = newDestinations;

        prefix = config.getString("messages.prefix", "");
        Map<String, String> newMessages = new LinkedHashMap<>();
        ConfigurationSection messagesSection = config.getConfigurationSection("messages");
        if (messagesSection != null) {
            for (String key : messagesSection.getKeys(false)) {
                newMessages.put(key, messagesSection.getString(key, ""));
            }
        }
        messages = newMessages;

        Map<String, SoundConfig> newSounds = new LinkedHashMap<>();
        ConfigurationSection soundsSection = config.getConfigurationSection("sounds");
        if (soundsSection != null) {
            for (String key : soundsSection.getKeys(false)) {
                newSounds.put(key, SoundConfig.load(soundsSection.getConfigurationSection(key), plugin.getLogger(), key));
            }
        }
        sounds = newSounds;

        if (debug) {
            plugin.getLogger().info("[debug] Config loaded: destinations=" + destinations.keySet()
                    + " countdown=" + teleport.getCountdownSeconds() + "s");
        }
    }

    public boolean isDebug() {
        return debug;
    }

    public CommandsConfig getCommands() {
        return commands;
    }

    public ActionBarConfig getQueueActionBar() {
        return queueActionBar;
    }

    public TeleportConfig getTeleport() {
        return teleport;
    }

    public QueueConfig getQueue() {
        return queue;
    }

    public NotificationConfig getQueueNotifications() {
        return queueNotifications;
    }

    public BossBarConfig getBossBar() {
        return bossBar;
    }

    public MainMenuConfig getMainMenu() {
        return mainMenu;
    }

    public WorldMenuConfig getWorldMenu() {
        return worldMenu;
    }

    /** All configured destinations (worlds and pools), in config declaration order. */
    public Map<String, DestinationConfig> getDestinations() {
        return destinations;
    }

    public DestinationConfig getDestination(String id) {
        return destinations.get(id);
    }

    public List<DestinationConfig> getEnabledDestinations() {
        return destinations.values().stream().filter(DestinationConfig::isEnabled).toList();
    }

    public String getPrefix() {
        return TextUtil.color(prefix);
    }

    public String rawPrefix() {
        return prefix;
    }

    /** Returns the colored, prefixed message for the given key, or an empty string if missing. */
    public String getMessage(String key) {
        String text = messages.getOrDefault(key, "");
        return TextUtil.color(prefix + text);
    }

    /** Returns the raw (uncolored, unprefixed) message template for the given key, for placeholder rendering. */
    public String rawMessage(String key) {
        return messages.getOrDefault(key, "");
    }

    /** Returns the colored message for the given key WITHOUT the plugin prefix (for use as a placeholder value). */
    public String getPlainMessage(String key) {
        return TextUtil.color(messages.getOrDefault(key, ""));
    }

    public SoundConfig getSound(String key) {
        return sounds.getOrDefault(key, SoundConfig.load(null, plugin.getLogger(), key));
    }
}
