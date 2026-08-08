package vanhauluonsuy.neyuRandomDule.config;

import org.bukkit.configuration.ConfigurationSection;

/** The {@code commands:} section: every command's enabled flag and label, both fully renamable without touching plugin.yml. */
public final class CommandsConfig {

    /** One command's toggle + label, e.g. {@code commands.join}. */
    public static final class Entry {
        private final boolean enabled;
        private final String command;

        private Entry(boolean enabled, String command) {
            this.enabled = enabled;
            this.command = command;
        }

        static Entry load(ConfigurationSection section, String defaultCommand) {
            if (section == null) {
                return new Entry(true, defaultCommand);
            }
            boolean enabled = section.getBoolean("enabled", true);
            String command = section.getString("command", defaultCommand);
            if (command == null || command.isBlank()) command = defaultCommand;
            command = command.trim();
            if (command.startsWith("/")) command = command.substring(1);
            if (command.isEmpty()) command = defaultCommand;
            return new Entry(enabled, command);
        }

        public boolean isEnabled() {
            return enabled;
        }

        public String getCommand() {
            return command;
        }
    }

    private final Entry open;
    private final Entry join;
    private final Entry leave;
    private final Entry status;
    private final Entry admin;

    private CommandsConfig(Entry open, Entry join, Entry leave, Entry status, Entry admin) {
        this.open = open;
        this.join = join;
        this.leave = leave;
        this.status = status;
        this.admin = admin;
    }

    public static CommandsConfig load(ConfigurationSection section) {
        if (section == null) {
            return new CommandsConfig(
                    Entry.load(null, "rtp"),
                    Entry.load(null, "joinrtp"),
                    Entry.load(null, "leavertp"),
                    Entry.load(null, "rtpstatus"),
                    Entry.load(null, "rtpadmin"));
        }
        return new CommandsConfig(
                Entry.load(section.getConfigurationSection("open"), "rtp"),
                Entry.load(section.getConfigurationSection("join"), "joinrtp"),
                Entry.load(section.getConfigurationSection("leave"), "leavertp"),
                Entry.load(section.getConfigurationSection("status"), "rtpstatus"),
                Entry.load(section.getConfigurationSection("admin"), "rtpadmin"));
    }

    public Entry getOpen() {
        return open;
    }

    public Entry getJoin() {
        return join;
    }

    public Entry getLeave() {
        return leave;
    }

    public Entry getStatus() {
        return status;
    }

    public Entry getAdmin() {
        return admin;
    }
}
