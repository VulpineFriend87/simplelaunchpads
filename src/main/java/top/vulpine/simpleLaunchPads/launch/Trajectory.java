package top.vulpine.simpleLaunchPads.launch;

import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

/**
 * The path of a player in the air after one push, by vanilla physics.
 */
public final class Trajectory {

    /** The fastest speed every supported client accepts, in blocks per tick. */
    public static final double MAX_SPEED = 3.9;

    private static final double GRAVITY = 0.08;

    private static final double VERTICAL_DRAG = 0.98;

    private static final double HORIZONTAL_DRAG = 0.91;

    /** How high a player gets at the fastest speed. */
    public static final double MAX_HEIGHT = heightOf(MAX_SPEED);

    /** How slippery most blocks are. */
    private static final double GROUND = 0.6;

    private final Vector velocity;

    private final double ticks;

    private final boolean reachable;

    private Trajectory(Vector velocity, double ticks, boolean reachable) {
        this.velocity = velocity;
        this.ticks = ticks;
        this.reachable = reachable;
    }

    /**
     * Finds the push that lands on a point.
     *
     * @param offset the landing point, relative to the start
     * @param height blocks between the top of the arc and the higher of its two ends
     * @return the path, which falls short if the point is out of reach
     */
    public static Trajectory solve(Vector offset, double height) {

        double top = Math.max(offset.getY(), 0) + height;
        double up = verticalSpeed(top);
        double ticks = ticksUntil(up, offset.getY());

        double distance = Math.hypot(offset.getX(), offset.getZ());
        double forward = distance / travel(ticks);

        // Friction slows a player who starts from the ground.
        double fastest = MAX_SPEED * groundTravel(ticks, GROUND) / travel(ticks);

        boolean reachable = top <= MAX_HEIGHT && forward <= fastest;
        double scale = distance == 0 ? 0 : Math.min(forward, fastest) / distance;

        return new Trajectory(new Vector(offset.getX() * scale, up, offset.getZ() * scale), ticks, reachable);
    }

    public boolean isReachable() {
        return reachable;
    }

    /**
     * @return the time in the air, in ticks
     */
    public double getTicks() {
        return ticks;
    }

    /**
     * Finds the speed that starts the path. Friction slows the first tick of a player on the ground,
     * so the push is stronger for them.
     *
     * @param slipperiness how slippery the ground is, 1 for a player in the air
     * @return the speed of the push
     */
    public Vector push(double slipperiness) {
        return forward(Math.min(pushSpeed(slipperiness), MAX_SPEED), velocity.getY());
    }

    private double pushSpeed(double slipperiness) {
        return speed() * travel(ticks) / groundTravel(ticks, slipperiness);
    }

    private double speed() {
        return Math.hypot(velocity.getX(), velocity.getZ());
    }

    private Vector forward(double speed, double up) {

        double scale = speed() == 0 ? 0 : speed / speed();

        return new Vector(velocity.getX() * scale, up, velocity.getZ() * scale);
    }

    /**
     * @return the path relative to the start, one point per tick and one where it ends
     */
    public List<Vector> points() {
        return points(0);
    }

    /**
     * @param after how long the path goes on after its end, in ticks
     * @return the path relative to the start, one point per tick and one where it ends
     */
    public List<Vector> points(int after) {

        double ticks = this.ticks + after;

        List<Vector> points = new ArrayList<>();
        Vector position = new Vector();
        Vector speed = velocity.clone();

        points.add(position.clone());

        for (int tick = 0; tick < (int) ticks; tick++) {
            position.add(speed);
            points.add(position.clone());
            speed.setX(speed.getX() * HORIZONTAL_DRAG).setY(fall(speed.getY())).setZ(speed.getZ() * HORIZONTAL_DRAG);
        }

        points.add(position.clone().add(speed.multiply(ticks - (int) ticks)));

        return points;
    }

    private static double fall(double up) {
        return (up - GRAVITY) * VERTICAL_DRAG;
    }

    private static double heightOf(double up) {

        double height = 0;

        for (double speed = up; speed > 0; speed = fall(speed)) {
            height += speed;
        }

        return height;
    }

    private static double verticalSpeed(double height) {

        double low = 0;
        double high = MAX_SPEED;

        for (int i = 0; i < 40; i++) {

            double middle = (low + high) / 2;

            if (heightOf(middle) < height) {
                low = middle;
            } else {
                high = middle;
            }
        }

        return high;
    }

    /** The time until a player comes down to a height, or to the top of the arc if it is below it. */
    private static double ticksUntil(double up, double height) {

        double y = 0;
        int tick = 0;

        for (double speed = up; ; speed = fall(speed)) {

            if (speed < 0 && y + speed <= height) {
                return tick + Math.max(0, (height - y) / speed);
            }

            y += speed;
            tick++;
        }
    }

    /** The distance covered by a player who starts at one block per tick from the ground. */
    private static double groundTravel(double ticks, double slipperiness) {
        return 1 + (travel(ticks) - 1) * slipperiness;
    }

    /** The distance covered by a player who starts at one block per tick. */
    private static double travel(double ticks) {

        int whole = (int) ticks;
        double drag = Math.pow(HORIZONTAL_DRAG, whole);

        return (1 - drag) / (1 - HORIZONTAL_DRAG) + (ticks - whole) * drag;
    }

}
