package vanhauluonsuy.neyuRandomDule.location;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.block.Block;
import vanhauluonsuy.neyuRandomDule.config.TeleportConfig;
import vanhauluonsuy.neyuRandomDule.scheduler.FoliaScheduler;

import java.util.Optional;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

/**
 * Finds pairs of safe, stand-able locations {@code player-distance} blocks apart, facing each other,
 * scattered randomly between {@code min-radius} and {@code max-radius} of the target world's spawn.
 * Every block read happens on the Paper region thread that owns those coordinates, so this is safe
 * to use on both regular Paper and Folia.
 */
public final class SafeLocationFinder {

    private final TeleportConfig config;
    private final FoliaScheduler scheduler;

    public SafeLocationFinder(TeleportConfig config, FoliaScheduler scheduler) {
        this.config = config;
        this.scheduler = scheduler;
    }

    public CompletableFuture<Optional<PairLocation>> findPair(World world, Random random) {
        CompletableFuture<Optional<PairLocation>> future = new CompletableFuture<>();
        attempt(world, random, 0, future);
        return future;
    }

    private void attempt(World world, Random random, int attemptIndex, CompletableFuture<Optional<PairLocation>> future) {
        if (attemptIndex >= config.getMaxAttempts()) {
            future.complete(Optional.empty());
            return;
        }

        Location center = world.getSpawnLocation();
        double angle = random.nextDouble() * 2 * Math.PI;
        double radius = config.getMinRadius() + random.nextDouble() * Math.max(0, config.getMaxRadius() - config.getMinRadius());
        double x = center.getX() + Math.cos(angle) * radius;
        double z = center.getZ() + Math.sin(angle) * radius;

        int chunkX = ((int) Math.floor(x)) >> 4;
        int chunkZ = ((int) Math.floor(z)) >> 4;

        scheduler.runAtRegion(world, chunkX, chunkZ, () -> {
            Location first = safeColumnAt(world, x, z);
            if (first == null || !withinBorder(world, first)) {
                attempt(world, random, attemptIndex + 1, future);
                return;
            }

            double pairAngle = random.nextDouble() * 2 * Math.PI;
            double dx = Math.cos(pairAngle) * config.getPlayerDistance();
            double dz = Math.sin(pairAngle) * config.getPlayerDistance();
            double x2 = first.getX() + dx;
            double z2 = first.getZ() + dz;

            int chunkX2 = ((int) Math.floor(x2)) >> 4;
            int chunkZ2 = ((int) Math.floor(z2)) >> 4;

            scheduler.runAtRegion(world, chunkX2, chunkZ2, () -> {
                Location second = safeColumnAt(world, x2, z2);
                if (second == null || !withinBorder(world, second)) {
                    attempt(world, random, attemptIndex + 1, future);
                    return;
                }

                faceEachOther(first, second);
                future.complete(Optional.of(new PairLocation(first, second)));
            });
        });
    }

    private Location safeColumnAt(World world, double x, double z) {
        int blockX = (int) Math.floor(x);
        int blockZ = (int) Math.floor(z);

        int top = Math.min(world.getMaxHeight() - 1, world.getHighestBlockYAt(blockX, blockZ) + 8);
        int bottom = world.getMinHeight();

        for (int groundY = top; groundY >= bottom; groundY--) {
            if (isSafeGround(world, blockX, groundY, blockZ)) {
                double feetY = groundY + config.getYOffset();
                return new Location(world, blockX + 0.5, feetY, blockZ + 0.5);
            }
        }
        return null;
    }

    private boolean isSafeGround(World world, int x, int groundY, int z) {
        Block ground = world.getBlockAt(x, groundY, z);
        Material groundType = ground.getType();
        if (!groundType.isSolid()) return false;
        if (isHazard(groundType)) return false;
        if (!config.isAllowLeaves() && groundType.name().contains("LEAVES")) return false;

        for (int offset = 1; offset <= 2; offset++) {
            Material above = world.getBlockAt(x, groundY + offset, z).getType();
            if (above.isSolid() || isHazard(above)) return false;
        }
        return true;
    }

    private boolean isHazard(Material material) {
        return config.getUnsafeGroundMaterials().contains(material);
    }

    private boolean withinBorder(World world, Location location) {
        WorldBorder border = world.getWorldBorder();
        Location center = border.getCenter();
        double half = border.getSize() / 2.0 - config.getWorldBorderPadding();
        if (half <= 0) return true;
        return Math.abs(location.getX() - center.getX()) <= half
                && Math.abs(location.getZ() - center.getZ()) <= half;
    }

    private void faceEachOther(Location first, Location second) {
        first.setYaw(yawTowards(first, second));
        first.setPitch(0f);
        second.setYaw(yawTowards(second, first));
        second.setPitch(0f);
    }

    private float yawTowards(Location from, Location to) {
        double dx = to.getX() - from.getX();
        double dz = to.getZ() - from.getZ();
        return (float) Math.toDegrees(Math.atan2(-dx, dz));
    }
}
