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

    /** How many ticks after the push the speed can be set again. */
    public static final int GLIDE_TICKS = 2;

    /** The smallest miss worth a correction, in blocks. */
    private static final double MIN_CORRECTION = 0.75;

    /** A bigger miss means that something stopped the player, in blocks. */
    private static final double MAX_CORRECTION = 8;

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
     * @return the path, which players cannot follow if the point is out of reach
     */
    public static Trajectory solve(Vector offset, double height) {

        double top = Math.max(offset.getY(), 0) + height;
        double up = verticalSpeed(top);
        double ticks = ticksUntil(up, offset.getY());

        double distance = Math.hypot(offset.getX(), offset.getZ());
        double forward = distance / travel(ticks);

        boolean reachable = top <= MAX_HEIGHT && forward <= MAX_SPEED;
        double scale = distance == 0 ? 0 : forward / distance;

        return new Trajectory(new Vector(offset.getX() * scale, up, offset.getZ() * scale), ticks, reachable);
    }

    /**
     * @param rise how high the landing is above the start, in blocks
     * @param height blocks between the top of the arc and the higher of its two ends
     * @return the longest distance a player can be launched to, 0 if the arc is too high
     */
    public static double reach(double rise, double height) {

        double top = Math.max(rise, 0) + height;

        return top > MAX_HEIGHT ? 0 : MAX_SPEED * travel(ticksUntil(verticalSpeed(top), rise));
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

    /**
     * @param slipperiness how slippery the ground is, 1 for a player in the air
     * @return true if friction asks for a push above the fastest speed
     */
    public boolean needsGlide(double slipperiness) {
        return ticks > GLIDE_TICKS + 1 && pushSpeed(slipperiness) > MAX_SPEED;
    }

    /**
     * Finds the speed of a player on the path after a push at the fastest speed, as if the ground had no friction.
     *
     * @param tick how long after the push, in ticks
     * @return the speed
     */
    public Vector glide(int tick) {

        double left = speed() * travel(ticks) - MAX_SPEED;
        double forward = Math.min(left / travel(ticks - 1), MAX_SPEED);
        double up = fall(velocity.getY());

        for (int i = 1; i < tick; i++) {
            forward *= HORIZONTAL_DRAG;
            up = fall(up);
        }

        return forward(forward, up);
    }

    /**
     * Finds the speed that brings a player in the air to a landing.
     *
     * @param position where the player is
     * @param step their last movement
     * @param end where they have to land
     * @param ahead how many more movements they make before the speed reaches them
     * @return the speed, or null if they already land there or something stopped them
     */
    static Vector correct(Vector position, Vector step, Vector end, int ahead) {

        Vector at = position.clone();
        Vector speed = next(step);
        double ticks = ticksUntil(speed.getY(), end.getY() - at.getY());
        double off = across(end.clone().subtract(at).subtract(speed.clone().multiply(travel(ticks)))).length();

        if (off < MIN_CORRECTION || off > MAX_CORRECTION) {
            return null;
        }

        for (int i = 0; i < ahead; i++) {
            at.add(speed);
            speed = next(speed);
        }

        ticks = ticksUntil(speed.getY(), end.getY() - at.getY());

        if (ticks < 1) {
            return null;
        }

        Vector corrected = across(end.clone().subtract(at)).multiply(1 / travel(ticks));

        return corrected.length() > MAX_SPEED ? null : corrected.setY(speed.getY());
    }

    private static Vector next(Vector speed) {
        return new Vector(speed.getX() * HORIZONTAL_DRAG, fall(speed.getY()), speed.getZ() * HORIZONTAL_DRAG);
    }

    private static Vector across(Vector vector) {
        return vector.setY(0);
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
            speed = next(speed);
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
