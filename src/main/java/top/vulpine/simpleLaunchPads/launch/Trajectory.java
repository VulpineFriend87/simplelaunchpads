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

    public static final double GRAVITY = 0.08;

    private static final double MIN_GRAVITY = 1e-4;

    /** The fastest a player lands, in blocks per tick. Faster players slide past the landing. */
    private static final double MAX_LANDING_SPEED = 1;

    /** How long a path goes on after the last push at least, in ticks, so it can be corrected. */
    private static final int GLIDE = 18;

    private static final double VERTICAL_DRAG = 0.98;

    private static final double HORIZONTAL_DRAG = 0.91;

    /** How high a player gets at the fastest speed. */
    public static final double MAX_HEIGHT = heightOf(MAX_SPEED, GRAVITY);

    /** The longest launch, in blocks. */
    public static final double MAX_DISTANCE = 96;

    /** How many ticks the speed is set again after a single push that friction slows down. */
    private static final int GLIDE_TICKS = 2;

    /** The smallest miss worth a correction, in blocks. */
    private static final double MIN_CORRECTION = 0.75;

    /** A slower player was stopped by something, in blocks per tick. */
    private static final double MIN_SPEED = 0.2;

    private final Vector velocity;

    private final double ticks;

    /** How long the forward speed stays the same, in ticks. */
    private final int hold;

    private final double gravity;

    private final boolean reachable;

    private Trajectory(Vector velocity, double ticks, int hold, double gravity, boolean reachable) {
        this.velocity = velocity;
        this.ticks = ticks;
        this.hold = hold;
        this.gravity = gravity;
        this.reachable = reachable;
    }

    /**
     * Finds the path that lands on a point. An arc that is too short for the distance, or that ends too fast,
     * has less gravity. Then the push gets longer.
     *
     * @param offset the landing point, relative to the start
     * @param height blocks between the top of the arc and the higher of its two ends
     * @return the path, which players cannot follow if the point is out of reach
     */
    public static Trajectory solve(Vector offset, double height) {

        double top = Math.max(offset.getY(), 0) + height;
        double gravity = GRAVITY;
        double up = verticalSpeed(top, gravity);
        double ticks = ticksUntil(up, offset.getY(), gravity);

        double distance = Math.hypot(offset.getX(), offset.getZ());
        double needed = distance / MAX_SPEED;
        int hold = 1;

        if (!isLongEnough(ticks, needed)) {

            double natural = ticks;
            double longer = Math.max(natural, GLIDE);

            while (needed > travel(longer, hold)) {
                hold++;
                longer = Math.max(natural, hold - 1 + GLIDE);
            }

            if (hold == 1) {
                longer = ticksFor(natural, needed);
            }

            if (longer > natural) {
                gravity = gravityFor(top, offset.getY(), longer);
                up = verticalSpeed(top, gravity);
                ticks = ticksUntil(up, offset.getY(), gravity);
            }
        }

        double scale = 1 / travel(ticks, hold);

        return new Trajectory(new Vector(offset.getX() * scale, up, offset.getZ() * scale), ticks, hold, gravity,
                top <= MAX_HEIGHT && distance <= MAX_DISTANCE);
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
     * so a single push is stronger for them.
     *
     * @param slipperiness how slippery the ground is, 1 for a player in the air
     * @return the speed of the push
     */
    public Vector push(double slipperiness) {
        return hold > 1 ? velocity.clone() : forward(Math.min(pushSpeed(slipperiness), MAX_SPEED), velocity.getY());
    }

    /**
     * @param slipperiness how slippery the ground is, 1 for a player in the air
     * @return how many ticks after the push the speed has to be set again
     */
    public int pushes(double slipperiness) {

        // One more than the push lasts makes up for a late one.
        if (hold > 1) {
            return Math.min(hold, (int) (MAX_DISTANCE / MAX_SPEED) + 1);
        }

        return ticks > GLIDE_TICKS + 1 && pushSpeed(slipperiness) > MAX_SPEED ? GLIDE_TICKS : 0;
    }

    /**
     * Finds the speed of a player on the path after a push at the fastest speed, as if the ground had no friction.
     *
     * @param tick how long after the push, in ticks
     * @return the speed
     */
    public Vector glide(int tick) {

        if (hold > 1) {
            return speedAt(tick);
        }

        double left = speed() * travel(ticks) - MAX_SPEED;
        double forward = Math.min(left / travel(ticks - 1), MAX_SPEED);

        return forward(forward * Math.pow(HORIZONTAL_DRAG, tick - 1), speedAt(tick).getY());
    }

    private Vector speedAt(int tick) {

        double up = velocity.getY();

        for (int i = 0; i < tick; i++) {
            up = fall(up, gravity);
        }

        return forward(speed() * Math.pow(HORIZONTAL_DRAG, Math.max(0, tick - hold + 1)), up);
    }

    /**
     * @return how fast a player on the path falls, {@link #GRAVITY} for a path that needs no change
     */
    public double getGravity() {
        return gravity;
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
    Vector correct(Vector position, Vector step, Vector end, int ahead) {

        Vector at = position.clone();
        Vector speed = next(step);
        double ticks = ticksUntil(speed.getY(), end.getY() - at.getY(), gravity);
        double off = across(end.clone().subtract(at).subtract(speed.clone().multiply(travel(ticks)))).length();

        if (off < MIN_CORRECTION || across(step.clone()).length() < MIN_SPEED) {
            return null;
        }

        for (int i = 0; i < ahead; i++) {
            at.add(speed);
            speed = next(speed);
        }

        ticks = ticksUntil(speed.getY(), end.getY() - at.getY(), gravity);

        if (ticks < 1) {
            return null;
        }

        Vector corrected = across(end.clone().subtract(at)).multiply(1 / travel(ticks));

        if (corrected.length() > MAX_SPEED) {
            corrected.multiply(MAX_SPEED / corrected.length());
        }

        return corrected.setY(speed.getY());
    }

    private Vector next(Vector speed) {
        return new Vector(speed.getX() * HORIZONTAL_DRAG, fall(speed.getY(), gravity), speed.getZ() * HORIZONTAL_DRAG);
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

        List<Vector> points = new ArrayList<>();
        Vector position = new Vector();

        points.add(position.clone());

        for (int tick = 0; tick < (int) ticks; tick++) {
            position.add(speedAt(tick));
            points.add(position.clone());
        }

        points.add(position.clone().add(speedAt((int) ticks).multiply(ticks - (int) ticks)));

        return points;
    }

    private static double fall(double up, double gravity) {
        return (up - gravity) * VERTICAL_DRAG;
    }

    private static double heightOf(double up, double gravity) {

        double height = 0;

        for (double speed = up; speed > 0; speed = fall(speed, gravity)) {
            height += speed;
        }

        return height;
    }

    private static double verticalSpeed(double height, double gravity) {

        double low = 0;
        double high = MAX_SPEED;

        for (int i = 0; i < 40; i++) {

            double middle = (low + high) / 2;

            if (heightOf(middle, gravity) < height) {
                low = middle;
            } else {
                high = middle;
            }
        }

        return high;
    }

    /** The time until a player comes down to a height, or to the top of the arc if it is below it. */
    private static double ticksUntil(double up, double height, double gravity) {

        double y = 0;
        int tick = 0;

        for (double speed = up; ; speed = fall(speed, gravity)) {

            if (speed < 0 && y + speed <= height) {
                return tick + Math.max(0, (height - y) / speed);
            }

            y += speed;
            tick++;
        }
    }

    /** The strongest gravity with which an arc lasts long enough. */
    private static double gravityFor(double top, double height, double ticks) {

        double low = MIN_GRAVITY;
        double high = GRAVITY;

        for (int i = 0; i < 40; i++) {

            double middle = (low + high) / 2;

            if (ticksUntil(verticalSpeed(top, middle), height, middle) < ticks) {
                high = middle;
            } else {
                low = middle;
            }
        }

        return low;
    }

    /** Whether a single push covers a distance, as a part of the fastest speed, and is slow enough at its end. */
    private static boolean isLongEnough(double ticks, double needed) {

        double covered = travel(ticks);

        return needed <= covered
                && needed * MAX_SPEED / covered * Math.pow(HORIZONTAL_DRAG, ticks) <= MAX_LANDING_SPEED;
    }

    /** The shortest time in which a single push is enough. */
    private static double ticksFor(double shortest, double needed) {

        double low = shortest;
        double high = GLIDE;

        for (int i = 0; i < 40; i++) {

            double middle = (low + high) / 2;

            if (isLongEnough(middle, needed)) {
                high = middle;
            } else {
                low = middle;
            }
        }

        return high;
    }

    /** The distance covered by a player who stays at one block per tick for some ticks. */
    private static double travel(double ticks, int hold) {
        return hold - 1 + travel(ticks - hold + 1);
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
