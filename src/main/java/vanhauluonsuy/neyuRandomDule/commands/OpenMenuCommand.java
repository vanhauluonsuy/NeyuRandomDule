package vanhauluonsuy.neyuRandomDule.commands;

import org.bukkit.entity.Player;
import vanhauluonsuy.neyuRandomDule.config.ConfigManager;
import vanhauluonsuy.neyuRandomDule.gui.MainMenuFactory;

public final class OpenMenuCommand extends AbstractRtpCommand {

    private final ConfigManager config;
    private final MainMenuFactory mainMenuFactory;

    public OpenMenuCommand(String name, ConfigManager config, MainMenuFactory mainMenuFactory) {
        super(name, config, "rtp.use");
        this.config = config;
        this.mainMenuFactory = mainMenuFactory;
    }

    @Override
    protected void run(Player player, String[] args) {
        if (!config.getQueue().isOpenMenuOnBaseCommand()) return;
        player.openInventory(mainMenuFactory.build(player));
    }
}
