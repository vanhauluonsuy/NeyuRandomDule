package vanhauluonsuy.neyuRandomDule.commands;

import org.bukkit.entity.Player;
import vanhauluonsuy.neyuRandomDule.config.ConfigManager;
import vanhauluonsuy.neyuRandomDule.rtp.RtpManager;
import vanhauluonsuy.neyuRandomDule.util.TextUtil;

import java.util.Map;

public final class StatusCommand extends AbstractRtpCommand {

    private final ConfigManager config;
    private final RtpManager rtpManager;

    public StatusCommand(String name, ConfigManager config, RtpManager rtpManager) {
        super(name, config, "rtp.use");
        this.config = config;
        this.rtpManager = rtpManager;
    }

    @Override
    protected void run(Player player, String[] args) {
        Map<String, String> placeholders = Map.of("%queue_size%", String.valueOf(rtpManager.getTotalQueueSize()));
        player.sendMessage(TextUtil.renderFor(player, config.getPrefix() + config.rawMessage("queue-status"), placeholders));
    }
}
