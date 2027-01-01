package top.vulpine.simpleLaunchPads.launch;

import org.bukkit.Location;
import org.bukkit.util.Vector;

import java.util.concurrent.TimeUnit;

/**
 * The first movements of a player after a long launch, which tell where they will land.
 */
final class Flight {

    private static final double TICK = TimeUnit.MILLISECONDS.toNanos(50);

    /** How many movements pass before the landing is checked, so the last speed that was set is in them. */
    private static final int MOVEMENTS = 5;

    /** The slowest climb that belongs to the launch and not to a jump, as a part of its speed. */
    private static final double CLIMB = 0.7;

    private final Vector end;

    private final double climb;

    private final long start = System.nanoTime();

    /** How long a speed takes to show in the movements, in ticks. */
    private int delay;

    private int movements;

    private Vector position;

    private Vector step;

    /**
     * @param end where the player has to land
     * @param up the vertical speed of the push
     */
    Flight(Vector end, double up) {
        this.end = end;
        this.climb = up * CLIMB;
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
        this.step = position.clone().subtract(from.toVector());

        return ++movements == MOVEMENTS;
    }

    /**
     * @return the speed that lands on the end, or null if the player already does
     */
    Vector correction() {
        return Trajectory.correct(position, step, end, delay - 1);
    }

}
