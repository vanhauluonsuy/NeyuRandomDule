package vanhauluonsuy.neyuRandomDule.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import vanhauluonsuy.neyuRandomDule.config.ConfigManager;

/** Shared player-only + permission boilerplate for the player-facing RTP commands. */
abstract class AbstractRtpCommand extends Command {

    protected final ConfigManager config;

    protected AbstractRtpCommand(String name, ConfigManager config, String permission) {
        super(name);
        this.config = config;
        setPermission(permission);
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(config.getMessage("player-only"));
            return true;
        }
        if (getPermission() != null && !player.hasPermission(getPermission())) {
            player.sendMessage(config.getMessage("no-permission"));
            return true;
        }
        run(player, args);
        return true;
    }

    protected abstract void run(Player player, String[] args);
}
