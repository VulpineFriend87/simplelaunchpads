package top.vulpine.simpleLaunchPads.launch;

import org.bukkit.Bukkit;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

/**
 * Finds the path of a free direction, which lands at its distance on any ground.
 */
public final class FreeDirection {

    /** How far below the pad the ground is looked for, in blocks. */
    private static final double DEPTH = 48;

    /** The lowest the top of the path is above the landing. */
    private static final double MIN_DROP = 0.5;

    private FreeDirection() {
    }

    /**
     * Finds the ground at a distance from a pad.
     *
     * @param start where the path starts
     * @param across the landing relative to the start, without the height
     * @param height blocks between the start and the top of the path
     * @return the landing relative to the start, at the height of the start if there is no ground
     */
    public static Vector landing(Location start, Vector across, double height) {

        Location top = start.clone().add(across.getX(), height, across.getZ());

        if (!top.isChunkLoaded() || !Bukkit.isOwnedByCurrentRegion(top) || !top.getBlock().isPassable()) {
            return across.clone().setY(0);
        }

        RayTraceResult ground = start.getWorld().rayTraceBlocks(top, new Vector(0, -1, 0), height + DEPTH,
                FluidCollisionMode.NEVER, true);

        return across.clone().setY(ground == null ? 0 : ground.getHitPosition().getY() - start.getY());
    }

    /**
     * @param landing the landing relative to the start
     * @param height blocks between the start and the top of the path
     * @return the path
     */
    public static Trajectory solve(Vector landing, double height) {
        return Trajectory.solve(landing, Math.max(height - Math.max(landing.getY(), 0), MIN_DROP));
    }

}
