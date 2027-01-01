package top.vulpine.simpleLaunchPads.launch;

import org.bukkit.Location;
import org.bukkit.util.Vector;

import java.util.concurrent.TimeUnit;

/**
 * The movements of a player after a long launch, which tell where they will land.
 */
final class Flight {

    private static final double TICK = TimeUnit.MILLISECONDS.toNanos(50);

    /** How many movements after a speed that was set the landing is checked. */
    private static final int MOVEMENTS = 3;

    /** The slowest climb that belongs to the launch and not to a jump, as a part of its speed. */
    private static final double CLIMB = 0.7;

    private final Vector end;

    private final double climb;

    private final Trajectory trajectory;

    private final long start = System.nanoTime();

    /** How long a speed takes to show in the movements, in ticks. */
    private int delay;

    private int movements;

    /** The movement after which the landing is checked. */
    private int check;

    private Vector position;

    private Vector step;

    /** How much the movement keys speed up the player, as of the last movement. */
    private Vector thrust = new Vector();

    /**
     * @param end where the player has to land
     * @param trajectory the path of the player
     * @param up the vertical speed of the push
     * @param pushes how many ticks after the push the speed is set again
     */
    Flight(Vector end, Trajectory trajectory, double up, int pushes) {
        this.end = end;
        this.climb = up * CLIMB;
        this.trajectory = trajectory;
        this.check = pushes + MOVEMENTS;
    }

    /**
     * @param from where the movement started
     * @param to where it ended
     * @return true if it is time to check the landing
     */
    boolean move(Location from, Location to) {

        if (movements == 0) {

            if (to.getY() - from.getY() < climb) {
                return false;
            }

            this.delay = (int) Math.ceil((System.nanoTime() - start) / TICK);
        }

        this.position = to.toVector();

        Vector next = position.clone().subtract(from.toVector());

        if (step != null) {
            this.thrust = Trajectory.thrustBetween(step, next);
        }

        this.step = next;

        return ++movements == check;
    }

    /**
     * @return the speed that lands on the end, or null if the player already does
     */
    Vector correction() {

        this.check = movements + delay + MOVEMENTS - 1;

        return trajectory.correct(position, step, thrust, end, delay - 1);
    }

}
