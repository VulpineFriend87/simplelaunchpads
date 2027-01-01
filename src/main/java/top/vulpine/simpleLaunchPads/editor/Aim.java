package top.vulpine.simpleLaunchPads.editor;

import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import top.vulpine.simpleLaunchPads.launch.FreeDirection;
import top.vulpine.simpleLaunchPads.launch.Trajectory;
import top.vulpine.simpleLaunchPads.pad.Direction;
import top.vulpine.simpleLaunchPads.pad.Pad;
import top.vulpine.simpleLaunchPads.pad.Position;
import top.vulpine.simpleLaunchPads.pad.Surface;

import java.util.List;

/**
 * A pad being aimed by a player.
 */
public class Aim {

    private static final double VIEW_DISTANCE = 96;

    private static final double PLAYER_HEIGHT = 1.8;

    private static final double MIN_HEIGHT = 1;

    private static final double VERTICAL_HEIGHT = 10;

    private static final double NEW_DISTANCE = 10;

    private static final double NEW_HEIGHT = 4;

    private final Pad pad;

    private final Location start;

    private Direction direction;

    private double distance;

    private double height;

    /** The height before it was raised to reach the landing. */
    private double wantedHeight;

    private Vector landing;

    /** The distance that was last placed, or null. */
    private Double placedDistance;

    /** The target that was last placed, or null. */
    private Vector placedLanding;

    /** Whether the target or the distance follows the crosshair. */
    private boolean held;

    /** Whether the height was chosen by the player, so the target no longer changes it. */
    private boolean heightChosen;

    private Trajectory trajectory;

    private boolean blocked;

    /**
     * @param pad the pad, which keeps its values until the aim is saved
     * @param world the world of the pad
     */
    public Aim(Pad pad, World world) {

        boolean saved = pad.id != 0;

        this.pad = pad;
        this.start = pad.center(world);
        this.direction = pad.direction;
        this.distance = saved ? pad.distance : NEW_DISTANCE;
        this.wantedHeight = saved ? pad.height : NEW_HEIGHT;
        this.placedDistance = saved ? distance : null;
        this.placedLanding = saved && direction == Direction.TARGET
                ? new Vector(pad.target.x, pad.target.y, pad.target.z)
                : null;
        this.landing = placedLanding == null ? start.toVector() : placedLanding;
        this.held = !saved;
        this.heightChosen = saved;

        solve();
    }

    /**
     * Moves the target or the distance with the crosshair while the player holds it.
     *
     * @param player the player
     * @return true if it moved
     */
    public boolean follow(Player player) {
        return held && point(player);
    }

    /**
     * Picks up the target or the distance, which then follows the crosshair.
     */
    public void pickUp() {
        this.held = true;
    }

    /**
     * Places the target or the distance where it is.
     *
     * @return false if it is out of reach
     */
    public boolean place() {

        if (!trajectory.isReachable()) {
            return false;
        }

        if (direction == Direction.TARGET) {
            this.placedLanding = landing;
        } else {
            this.placedDistance = distance;
        }

        this.held = false;

        return true;
    }

    /**
     * Puts back what the player holds where it was last placed.
     *
     * @return false if nothing was ever placed
     */
    public boolean putBack() {

        if (!held) {
            return true;
        }

        if (!isPlaced()) {
            this.direction = other();
        }

        if (!isPlaced()) {
            return false;
        }

        if (direction == Direction.TARGET) {
            this.landing = placedLanding;
        } else {
            this.distance = placedDistance;
        }

        this.held = false;
        solve();

        return true;
    }

    private boolean point(Player player) {

        RayTraceResult result = player.rayTraceBlocks(VIEW_DISTANCE, FluidCollisionMode.NEVER);

        return direction == Direction.TARGET ? pointTarget(result) : pointDistance(player.getEyeLocation(), result);
    }

    private boolean pointTarget(RayTraceResult result) {

        if (result == null || result.getHitBlock() == null || result.getHitBlockFace() == null) {
            return false;
        }

        Vector before = landing;
        Block hit = result.getHitBlock();

        this.landing = isOnPad(hit)
                ? start.toVector()
                : Surface.landing(hit, result.getHitBlockFace()).toVector();

        solve();

        return !before.equals(landing);
    }

    private boolean pointDistance(Location eyes, RayTraceResult result) {

        double before = distance;
        Vector point;

        if (result != null && result.getHitBlock() != null) {
            point = isOnPad(result.getHitBlock()) ? start.toVector() : result.getHitPosition();
        } else {

            // Without a block in sight, the crosshair points at the height of the pad.
            double ahead = (start.getY() - eyes.getY()) / eyes.getDirection().getY();

            if (!Double.isFinite(ahead) || ahead < 0) {
                return false;
            }

            point = eyes.toVector().add(eyes.getDirection().multiply(ahead));
        }

        this.distance = Math.min(VIEW_DISTANCE,
                Math.round(Math.hypot(point.getX() - start.getX(), point.getZ() - start.getZ())));

        solve();

        return before != distance;
    }

    private boolean isOnPad(Block block) {
        return pad.getPositions().contains(Position.of(block));
    }

    /**
     * Changes between the two directions. The player holds the new one if it was never placed.
     */
    public void switchDirection() {

        this.direction = other();
        this.held = !isPlaced();
        solve();
    }

    private Direction other() {
        return direction == Direction.TARGET ? Direction.MOVEMENT : Direction.TARGET;
    }

    private boolean isPlaced() {
        return (direction == Direction.TARGET ? placedLanding : placedDistance) != null;
    }

    public boolean isHeld() {
        return held;
    }

    private void solve() {

        if (direction == Direction.MOVEMENT) {

            solve(new Vector(distance, 0, 0));
            this.blocked = false;
            return;
        }

        Vector offset = landing.clone().subtract(start.toVector());

        if (!heightChosen) {
            this.wantedHeight = defaultHeight(targetDistance());
        }

        solve(offset);
        this.blocked = trajectory.isReachable() && isBlocked(trajectory.points());
    }

    /** Takes the wanted height, or the lowest one above it that reaches the landing. */
    private void solve(Vector offset) {

        double highest = maxHeight(offset.getY());

        this.height = Math.min(wantedHeight, highest);
        this.trajectory = Trajectory.solve(offset, height);

        for (double raised = height + 1; raised <= highest && !trajectory.isReachable(); raised++) {

            Trajectory higher = Trajectory.solve(offset, raised);

            if (higher.isReachable()) {
                this.height = raised;
                this.trajectory = higher;
            }
        }
    }

    private static double maxHeight(double rise) {
        return Math.max(MIN_HEIGHT, Math.floor(Trajectory.MAX_HEIGHT - Math.max(rise, 0)));
    }

    private static double defaultHeight(double distance) {
        return distance == 0 ? VERTICAL_HEIGHT : Math.max(2, Math.round(distance / 4));
    }

    /**
     * Changes the height of the arc.
     *
     * @param blocks blocks to add, negative to lower it
     * @return false if it cannot go further
     */
    public boolean raise(int blocks) {

        double raised = height + blocks;
        boolean free = direction == Direction.MOVEMENT;
        Vector offset = free ? new Vector(distance, 0, 0) : landing.clone().subtract(start.toVector());

        if (raised < MIN_HEIGHT || raised > maxHeight(offset.getY())) {
            return false;
        }

        if (trajectory.isReachable() && !Trajectory.solve(offset, raised).isReachable()) {
            return false;
        }

        this.wantedHeight = raised;
        this.heightChosen = true;

        solve();

        return true;
    }

    /** Whether the arc hits a block before the landing, at the feet or at the head of a player. */
    private boolean isBlocked(List<Vector> points) {

        World world = start.getWorld();

        for (int i = 1; i < points.size(); i++) {

            Vector from = points.get(i - 1);
            Vector step = points.get(i).clone().subtract(from);
            double length = step.length();

            if (length < 1e-4) {
                continue;
            }

            for (double above : new double[]{0.1, PLAYER_HEIGHT}) {

                RayTraceResult hit = world.rayTraceBlocks(start.clone().add(from).add(0, above, 0), step, length,
                        FluidCollisionMode.NEVER, true);

                if (hit != null && hit.getHitPosition().distanceSquared(landing) > 2) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Writes the aim to the pad.
     *
     * @return false if the pad already had the same values
     */
    public boolean apply() {

        Vector target = new Vector(pad.target.x, pad.target.y, pad.target.z);
        boolean sameEnd = direction == Direction.TARGET ? target.equals(landing) : pad.distance == distance;

        if (pad.id != 0 && pad.direction == direction && pad.height == height && sameEnd) {
            return false;
        }

        pad.direction = direction;
        pad.aim(landing, getDistance(), height);

        return true;
    }

    public Pad getPad() {
        return pad;
    }

    public Direction getDirection() {
        return direction;
    }

    public Location getStart() {
        return start;
    }

    public Location getLanding() {
        return landing.toLocation(start.getWorld());
    }

    public Trajectory getTrajectory() {
        return trajectory;
    }

    /**
     * @return the longest distance of a landing at this level, with the best height, or 0 if it is too high
     */
    public double getReach() {

        double rise = direction == Direction.MOVEMENT ? 0 : landing.getY() - start.getY();
        double reach = 0;

        for (double raised = MIN_HEIGHT; raised <= maxHeight(rise); raised++) {
            reach = Math.max(reach, Trajectory.reach(rise, raised));
        }

        return reach;
    }

    public double getHeight() {
        return height;
    }

    public double getDistance() {
        return direction == Direction.MOVEMENT ? distance : targetDistance();
    }

    private double targetDistance() {
        return Math.hypot(landing.getX() - start.getX(), landing.getZ() - start.getZ());
    }

    public boolean isBlocked() {
        return blocked;
    }

}
