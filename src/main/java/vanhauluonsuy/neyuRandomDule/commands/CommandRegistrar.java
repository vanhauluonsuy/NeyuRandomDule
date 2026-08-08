package vanhauluonsuy.neyuRandomDule.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;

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
            // Command#unregister(CommandMap) already removes every knownCommands entry
            // (name, fallback-prefixed name, aliases) pointing at this instance - no need
            // to also do a manual removeIf scan over the whole server's command table first.
            command.unregister(map);
        }
        registered.clear();
    }

    public Plugin getPlugin() {
        return plugin;
    }

    /**
     * Registering into {@link CommandMap} only makes a command reachable through the legacy
     * {@code CommandMap#dispatch} path. Since 1.13, a player pressing enter on a typed command is
     * routed through the server's Brigadier command dispatcher instead, which CraftServer builds
     * from the CommandMap exactly once (right after all plugins finish {@code onEnable}) via its
     * {@code syncCommands()} method. Any command (re)registered afterwards - e.g. from
     * {@code /rtpadmin reload} after a label change in config.yml - sits in the CommandMap but is
     * never added to that Brigadier tree, so it stays unusable until a full server restart. Force a
     * resync via reflection (no stable public API for this exists) so reload actually takes effect.
     */
    public void syncCommands() {
        try {
            Object server = Bukkit.getServer();
            Method syncCommands = server.getClass().getMethod("syncCommands");
            syncCommands.setAccessible(true);
            syncCommands.invoke(server);
        } catch (NoSuchMethodException noMethod) {
            // Server implementation without syncCommands(); commands still work after a restart.
        } catch (ReflectiveOperationException ex) {
            plugin.getLogger().log(Level.WARNING,
                    "Khong the dong bo lai bang lenh Brigadier - lenh vua doi ten co the khong dung duoc cho toi khi restart server.", ex);
        }
    }
}
