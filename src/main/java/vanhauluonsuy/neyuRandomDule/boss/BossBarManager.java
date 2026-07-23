package vanhauluonsuy.neyuRandomDule.boss;

import org.bukkit.Bukkit;
import org.bukkit.boss.BarFlag;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import vanhauluonsuy.neyuRandomDule.config.BossBarConfig;
import vanhauluonsuy.neyuRandomDule.rtp.RtpSession;
import vanhauluonsuy.neyuRandomDule.util.TextUtil;

import java.util.HashMap;
import java.util.Map;

/** Shows/updates/removes the countdown boss bar for a matched pair. */
public final class BossBarManager {

    private final Map<RtpSession, BossBar> bars = new HashMap<>();

    public void start(RtpSession session, BossBarConfig config, Player first, Player second) {
        if (!config.isEnabled()) return;
        BossBar bar = Bukkit.createBossBar(TextUtil.color(config.getTitle()), config.getColor(), config.getStyle(), new BarFlag[0]);
        bar.setProgress(1.0);
        if (first != null) bar.addPlayer(first);
        if (second != null) bar.addPlayer(second);
        bars.put(session, bar);
    }

    public void update(RtpSession session, String renderedTitle, double progress) {
        BossBar bar = bars.get(session);
        if (bar == null) return;
        bar.setTitle(renderedTitle);
        bar.setProgress(Math.max(0.0, Math.min(1.0, progress)));
    }

    public void stop(RtpSession session) {
        BossBar bar = bars.remove(session);
        if (bar != null) {
            bar.removeAll();
        }
    }

    /** Removes every active boss bar; used on plugin disable. */
    public void clearAll() {
        for (BossBar bar : bars.values()) {
            bar.removeAll();
        }
        bars.clear();
    }
}
