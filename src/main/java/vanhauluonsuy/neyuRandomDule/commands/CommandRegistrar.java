package vanhauluonsuy.neyuRandomDule.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Registers/unregisters our commands directly against {@link Bukkit#getCommandMap()} so their
 * labels stay fully configurable (see {@code commands:} in config.yml) without ever touching plugin.yml.
 */
public final class CommandRegistrar {

    private final Plugin plugin;
    private final List<Command> registered = new ArrayList<>();

    public CommandRegistrar(Plugin plugin) {
        this.plugin = plugin;
    }

    public void register(Command command) {
        CommandMap map = Bukkit.getCommandMap();
        map.register(plugin.getName().toLowerCase(Locale.ROOT), command);
        registered.add(command);
    }

    public void unregisterAll() {
        CommandMap map = Bukkit.getCommandMap();
        for (Command command : registered) {
            map.getKnownCommands().values().removeIf(known -> known == command);
            command.unregister(map);
        }
        registered.clear();
    }

    public Plugin getPlugin() {
        return plugin;
    }
}
