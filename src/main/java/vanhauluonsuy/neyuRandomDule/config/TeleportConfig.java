package vanhauluonsuy.neyuRandomDule.config;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import java.util.logging.Logger;

/** The {@code teleport:} section: matchmaking distance, search bounds and ground-safety rules. */
public final class TeleportConfig {

    private final double playerDistance;
    private final double minRadius;
    private final double maxRadius;
    private final int maxAttempts;
    private final double worldBorderPadding;
    private final double yOffset;
    private final boolean allowLeaves;
    private final Set<Material> unsafeGroundMaterials;
    private final int countdownSeconds;

    private TeleportConfig(double playerDistance, double minRadius, double maxRadius, int maxAttempts,
                            double worldBorderPadding, double yOffset, boolean allowLeaves,
                            Set<Material> unsafeGroundMaterials, int countdownSeconds) {
        this.playerDistance = playerDistance;
        this.minRadius = minRadius;
        this.maxRadius = maxRadius;
        this.maxAttempts = maxAttempts;
        this.worldBorderPadding = worldBorderPadding;
        this.yOffset = yOffset;
        this.allowLeaves = allowLeaves;
        this.unsafeGroundMaterials = unsafeGroundMaterials;
        this.countdownSeconds = countdownSeconds;
    }

    public static TeleportConfig load(ConfigurationSection section, Logger logger) {
        if (section == null) {
            return new TeleportConfig(10, 500, 5000, 80, 16, 1.0, false, EnumSet.noneOf(Material.class), 3);
        }

        double playerDistance = section.getDouble("player-distance", 10);
        double minRadius = section.getDouble("min-radius", 500);
        double maxRadius = section.getDouble("max-radius", 5000);
        int maxAttempts = Math.max(1, section.getInt("max-attempts", 80));
        double worldBorderPadding = section.getDouble("world-border-padding", 16);
        double yOffset = section.getDouble("y-offset", 1.0);
        boolean allowLeaves = section.getBoolean("allow-leaves", false);

        Set<Material> unsafe = EnumSet.noneOf(Material.class);
        for (String name : section.getStringList("unsafe-ground-materials")) {
            Material material = Material.matchMaterial(name.trim().toUpperCase(Locale.ROOT));
            if (material == null) {
                logger.warning("[NeyuRandomDule] Unknown material '" + name + "' in teleport.unsafe-ground-materials.");
                continue;
            }
            unsafe.add(material);
        }

        int countdownSeconds = Math.max(0, section.getInt("countdown-seconds", 3));

        return new TeleportConfig(playerDistance, minRadius, maxRadius, maxAttempts, worldBorderPadding,
                yOffset, allowLeaves, unsafe, countdownSeconds);
    }

    public double getPlayerDistance() {
        return playerDistance;
    }

    public double getMinRadius() {
        return minRadius;
    }

    public double getMaxRadius() {
        return maxRadius;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public double getWorldBorderPadding() {
        return worldBorderPadding;
    }

    public double getYOffset() {
        return yOffset;
    }

    public boolean isAllowLeaves() {
        return allowLeaves;
    }

    public Set<Material> getUnsafeGroundMaterials() {
        return unsafeGroundMaterials;
    }

    public int getCountdownSeconds() {
        return countdownSeconds;
    }
}
