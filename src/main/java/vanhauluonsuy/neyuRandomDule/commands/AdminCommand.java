package vanhauluonsuy.neyuRandomDule.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import vanhauluonsuy.neyuRandomDule.config.ConfigManager;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public final class AdminCommand extends Command {

    private final ConfigManager config;
    private final Consumer<CommandSender> reloadAction;

    public AdminCommand(String name, ConfigManager config, Consumer<CommandSender> reloadAction) {
        super(name);
        this.config = config;
        this.reloadAction = reloadAction;
        setPermission("rtp.admin");
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if (getPermission() != null && !sender.hasPermission(getPermission())) {
            sender.sendMessage(config.getMessage("no-permission"));
            return true;
        }

        if (args.length == 0 || args[0].equalsIgnoreCase("reload")) {
            // Reload runs on the global region thread and reports success/failure back to
            // sender itself (see NeyuRandomDule#reload) since it can no longer be awaited here.
            reloadAction.accept(sender);
        } else {
            sender.sendMessage(config.getMessage("unknown-command"));
        }
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if (args.length == 1 && "reload".startsWith(args[0].toLowerCase(Locale.ROOT))) {
            return List.of("reload");
        }
        return List.of();
    }
}
