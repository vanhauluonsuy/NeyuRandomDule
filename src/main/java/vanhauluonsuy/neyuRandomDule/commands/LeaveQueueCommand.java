package vanhauluonsuy.neyuRandomDule.commands;

import org.bukkit.entity.Player;
import vanhauluonsuy.neyuRandomDule.config.ConfigManager;
import vanhauluonsuy.neyuRandomDule.rtp.RtpManager;

public final class LeaveQueueCommand extends AbstractRtpCommand {

    private final RtpManager rtpManager;

    public LeaveQueueCommand(String name, ConfigManager config, RtpManager rtpManager) {
        super(name, config, "rtp.use");
        this.rtpManager = rtpManager;
    }

    @Override
    protected void run(Player player, String[] args) {
        rtpManager.leaveQueueOrCancel(player);
    }
}
