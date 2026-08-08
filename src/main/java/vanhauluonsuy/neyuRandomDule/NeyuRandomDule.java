package vanhauluonsuy.neyuRandomDule;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import vanhauluonsuy.neyuRandomDule.api.RandomPairTpApi;
import vanhauluonsuy.neyuRandomDule.boss.BossBarManager;
import vanhauluonsuy.neyuRandomDule.commands.AdminCommand;
import vanhauluonsuy.neyuRandomDule.commands.CommandRegistrar;
import vanhauluonsuy.neyuRandomDule.commands.JoinQueueCommand;
import vanhauluonsuy.neyuRandomDule.commands.LeaveQueueCommand;
import vanhauluonsuy.neyuRandomDule.commands.OpenMenuCommand;
import vanhauluonsuy.neyuRandomDule.commands.StatusCommand;
import vanhauluonsuy.neyuRandomDule.config.CommandsConfig;
import vanhauluonsuy.neyuRandomDule.config.ConfigManager;
import vanhauluonsuy.neyuRandomDule.gui.MainMenuFactory;
import vanhauluonsuy.neyuRandomDule.gui.MenuListener;
import vanhauluonsuy.neyuRandomDule.gui.MenuRefresher;
import vanhauluonsuy.neyuRandomDule.gui.WorldMenuFactory;
import vanhauluonsuy.neyuRandomDule.listeners.PlayerConnectionListener;
import vanhauluonsuy.neyuRandomDule.placeholder.PlaceholderService;
import vanhauluonsuy.neyuRandomDule.placeholder.RtpPlaceholderExpansion;
import vanhauluonsuy.neyuRandomDule.rtp.RtpManager;
import vanhauluonsuy.neyuRandomDule.scheduler.FoliaScheduler;
import vanhauluonsuy.neyuRandomDule.util.TextUtil;

public final class NeyuRandomDule extends JavaPlugin {

    private ConfigManager configManager;
    private FoliaScheduler foliaScheduler;
    private BossBarManager bossBarManager;
    private RtpManager rtpManager;
    private RandomPairTpApi api;

    private MainMenuFactory mainMenuFactory;
    private WorldMenuFactory worldMenuFactory;
    private MenuRefresher menuRefresher;
    private CommandRegistrar commandRegistrar;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        configManager = new ConfigManager(this);
        configManager.load();

        foliaScheduler = new FoliaScheduler(this);
        bossBarManager = new BossBarManager();
        rtpManager = new RtpManager(this, configManager, foliaScheduler, bossBarManager);
        api = new RandomPairTpApi(rtpManager);

        mainMenuFactory = new MainMenuFactory(configManager, rtpManager);
        worldMenuFactory = new WorldMenuFactory(configManager, rtpManager);
        menuRefresher = new MenuRefresher(configManager, rtpManager, foliaScheduler, mainMenuFactory, worldMenuFactory);
        menuRefresher.start();

        Bukkit.getPluginManager().registerEvents(new MenuListener(configManager, rtpManager, worldMenuFactory), this);
        Bukkit.getPluginManager().registerEvents(new PlayerConnectionListener(rtpManager), this);

        commandRegistrar = new CommandRegistrar(this);
        registerCommands();

        if (PlaceholderService.isAvailable()) {
            new RtpPlaceholderExpansion(rtpManager).register();
            getLogger().info("Da tich hop PlaceholderAPI.");
        }

        getLogger().info("NeyuRandomDule (Random Pair TP) enabled.");
    }

    @Override
    public void onDisable() {
        if (menuRefresher != null) menuRefresher.stop();
        if (commandRegistrar != null) commandRegistrar.unregisterAll();
        if (bossBarManager != null) bossBarManager.clearAll();
        getLogger().info("NeyuRandomDule disabled.");
    }

    /**
     * Triggered from {@code /rtpadmin reload}, which - unlike onEnable - can run on any
     * per-player/region thread on Folia. Every other entry point that touches config/command
     * state is funnelled through the global region thread (see {@link RtpManager}'s own
     * convention), so do the same here instead of mutating ConfigManager and the shared
     * CommandMap directly from whatever thread dispatched the command.
     */
    private void reload(CommandSender sender) {
        foliaScheduler.runGlobal(() -> {
            try {
                configManager.load();
                menuRefresher.start();
                registerCommands();
                sender.sendMessage(configManager.getMessage("reload-success"));
            } catch (Exception ex) {
                sender.sendMessage(TextUtil.color(configManager.rawPrefix() + "&cTai lai cau hinh that bai: " + ex.getMessage()));
            }
        });
    }

    private void registerCommands() {
        commandRegistrar.unregisterAll();
        CommandsConfig commands = configManager.getCommands();

        if (commands.getOpen().isEnabled()) {
            commandRegistrar.register(new OpenMenuCommand(commands.getOpen().getCommand(), configManager, mainMenuFactory));
        }
        if (commands.getJoin().isEnabled()) {
            commandRegistrar.register(new JoinQueueCommand(commands.getJoin().getCommand(), configManager, rtpManager, worldMenuFactory));
        }
        if (commands.getLeave().isEnabled()) {
            commandRegistrar.register(new LeaveQueueCommand(commands.getLeave().getCommand(), configManager, rtpManager));
        }
        if (commands.getStatus().isEnabled()) {
            commandRegistrar.register(new StatusCommand(commands.getStatus().getCommand(), configManager, rtpManager));
        }
        if (commands.getAdmin().isEnabled()) {
            commandRegistrar.register(new AdminCommand(commands.getAdmin().getCommand(), configManager, this::reload));
        }

        commandRegistrar.syncCommands();
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public RtpManager getRtpManager() {
        return rtpManager;
    }

    public RandomPairTpApi getApi() {
        return api;
    }
}
