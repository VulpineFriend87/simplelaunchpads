package top.vulpine.simpleLaunchPads.pad;

import eu.okaeri.configs.OkaeriConfig;
import eu.okaeri.configs.annotation.CustomKey;
import eu.okaeri.configs.annotation.Exclude;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.util.Vector;
import top.vulpine.simpleLaunchPads.effect.Effects;
import top.vulpine.simpleLaunchPads.launch.FreeDirection;
import top.vulpine.simpleLaunchPads.launch.Trajectory;
import top.vulpine.simpleLaunchPads.sound.LaunchSound;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;

/**
 * A launch pad: the blocks it is on, where it launches players and how high.
 */
public class Pad extends OkaeriConfig {

    /** The key of the pad in the file. */
    @Exclude
    public int id;

    @Exclude
    private volatile List<Position> positions;

    @CustomKey("world")
    public String world;

    @CustomKey("blocks")
    public List<String> blocks = new ArrayList<>();

    @CustomKey("direction")
    public Direction direction = Direction.MOVEMENT;

    @CustomKey("distance")
    public double distance;

    @CustomKey("height")
    public double height;

    @CustomKey("target")
    public Target target = new Target();

    @CustomKey("sound")
    public String sound = LaunchSound.DEFAULT;

    @CustomKey("volume")
    public float volume = 1;

    @CustomKey("pitch")
    public float pitch = 1;

    @CustomKey("effects")
    public Effects effects = new Effects();

    @CustomKey("permission")
    public boolean permission = false;

    public static class Target extends OkaeriConfig {

        @CustomKey("x")
        public double x;

        @CustomKey("y")
        public double y;

        @CustomKey("z")
        public double z;

        /**
         * @param world the world of the pad
         * @return the target
         */
        public Location in(World world) {
            return new Location(world, x, y, z);
        }

    }

    public static Pad at(List<Position> positions) {

        Pad pad = new Pad();
        pad.world = positions.get(0).world();
        pad.setPositions(positions);

        return pad;
    }

    /**
     * Sets where the pad launches to.
     *
     * @param landing where players land
     * @param distance blocks between the pad and the landing, without the height
     * @param height how high players go
     */
    public void aim(Vector landing, double distance, double height) {

        Target aimed = new Target();
        aimed.x = landing.getX();
        aimed.y = landing.getY();
        aimed.z = landing.getZ();

        this.target = aimed;
        this.distance = distance;
        this.height = height;
    }

    /**
     * @return the blocks of the pad
     */
    public List<Position> getPositions() {

        List<Position> parsed = positions;

        if (parsed == null) {
            parsed = blocks.stream().map(text -> Position.parse(world, text)).toList();
            positions = parsed;
        }

        return parsed;
    }

    void setPositions(List<Position> positions) {
        this.positions = List.copyOf(positions);
        this.blocks = new ArrayList<>(positions.stream().map(Position::text).toList());
    }

    /**
     * @param location where to measure from
     * @return the closest block of the pad
     */
    public Position nearest(Location location) {
        return getPositions().stream()
                .min(Comparator.comparingDouble(position -> position.distanceSquared(location)))
                .orElseThrow();
    }

    /**
     * @param in the world of the pad
     * @return the center of the pad, or of the block closest to it if it is not on the pad
     */
    public Location center(World in) {

        Location center = middle(in);
        center.setY(Surface.of(nearest(center).block(in)).getY());

        return center;
    }

    /**
     * @param in the world of the pad
     * @return the center of the pad at the bottom of its blocks
     */
    public Location middle(World in) {

        IntSummaryStatistics x = getPositions().stream().mapToInt(Position::x).summaryStatistics();
        IntSummaryStatistics z = getPositions().stream().mapToInt(Position::z).summaryStatistics();

        Location middle = new Location(in, (x.getMin() + x.getMax() + 1) / 2.0, getPositions().get(0).y(),
                (z.getMin() + z.getMax() + 1) / 2.0);
        Position nearest = nearest(middle);

        if (Math.abs(nearest.x() + 0.5 - middle.getX()) > 0.5 || Math.abs(nearest.z() + 0.5 - middle.getZ()) > 0.5) {
            middle.setX(nearest.x() + 0.5);
            middle.setZ(nearest.z() + 0.5);
        }

        return middle;
    }

    /**
     * Finds the path of a player.
     *
     * @param start where the player is
     * @param heading where the player is going, of length 1, or zero for a player who stands still
     * @return the path
     */
    public Trajectory launch(Location start, Vector heading) {

        if (direction == Direction.TARGET) {
            return Trajectory.solve(new Vector(target.x, target.y, target.z).subtract(start.toVector()), height);
        }

        Vector across = heading.clone().multiply(distanceFrom(start, heading));

        return FreeDirection.solve(FreeDirection.landing(start, across, height), height);
    }

    /** The distance between a player on the pad and the ring around its center. */
    private double distanceFrom(Location start, Vector heading) {

        Vector offset = start.toVector().subtract(middle(start.getWorld()).toVector()).setY(0);
        double outside = offset.lengthSquared() - distance * distance;

        if (outside >= 0) {
            return distance;
        }

        double along = offset.dot(heading);

        return Math.sqrt(along * along - outside) - along;
    }

}
