package vanhauluonsuy.neyuRandomDule.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import vanhauluonsuy.neyuRandomDule.config.ConfigManager;
import vanhauluonsuy.neyuRandomDule.config.DestinationConfig;
import vanhauluonsuy.neyuRandomDule.gui.WorldMenuFactory;
import vanhauluonsuy.neyuRandomDule.rtp.RtpManager;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public final class JoinQueueCommand extends AbstractRtpCommand {

    private final ConfigManager config;
    private final RtpManager rtpManager;
    private final WorldMenuFactory worldMenuFactory;

    public JoinQueueCommand(String name, ConfigManager config, RtpManager rtpManager, WorldMenuFactory worldMenuFactory) {
        super(name, config, "rtp.use");
        this.config = config;
        this.rtpManager = rtpManager;
        this.worldMenuFactory = worldMenuFactory;
    }

    @Override
    protected void run(Player player, String[] args) {
        if (args.length == 0) {
            player.openInventory(worldMenuFactory.build(player));
            return;
        }
        rtpManager.joinQueue(player, args[0]);
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if (args.length != 1) return List.of();
        String prefix = args[0].toLowerCase(Locale.ROOT);
        return config.getEnabledDestinations().stream()
                .map(DestinationConfig::getId)
                .filter(id -> id.toLowerCase(Locale.ROOT).startsWith(prefix))
                .collect(Collectors.toList());
    }
}
