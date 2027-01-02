package top.vulpine.simpleLaunchPads.launch;

import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Flight")
class FlightTest {

    private static final double GROUND = 0.6;

    private static final Vector SPRINT = Trajectory.thrust(new Vector(1, 0, 0), true);

    private static final Vector NONE = new Vector();

    /**
     * @param landing where the player lands
     * @param corrections how many times their speed was corrected
     */
    private record Result(Vector landing, int corrections) {
    }

    @ParameterizedTest
    @CsvSource({"49,4,0,1", "49,4,-1,0", "49,4,0.7,0.7", "49,8,0,-1", "80,4,0,1", "43,1,0,1"})
    @DisplayName("players who press another key are never pushed back")
    void steers(double distance, double height, double x, double z) {

        Vector other = Trajectory.thrust(new Vector(x, 0, z), false);

        for (int from = 0; from < 20; from++) {
            for (int length : new int[]{3, 6, 40}) {

                int pressed = from;

                Result result = fly(distance, height, SPRINT,
                        tick -> tick >= pressed && tick < pressed + length ? other : SPRINT);

                assertEquals(0, result.corrections(), "pressed at " + from + " for " + length);
            }
        }
    }

    @ParameterizedTest
    @CsvSource({"49,4", "49,8", "80,4", "43,1", "96,2"})
    @DisplayName("players who hold the same key land on the target without a correction")
    void holds(double distance, double height) {

        Result result = fly(distance, height, SPRINT, tick -> SPRINT);

        assertEquals(0, result.corrections());
        assertEquals(distance, result.landing().getX(), 1);
    }

    @ParameterizedTest
    @CsvSource({"49,4", "49,8", "80,4", "96,2"})
    @DisplayName("players who release the keys still land on the target")
    void releases(double distance, double height) {

        Result result = fly(distance, height, SPRINT, tick -> tick < 5 ? SPRINT : NONE);

        assertTrue(result.corrections() > 0);
        assertEquals(distance, result.landing().getX(), 1);
    }

    private interface Keys {

        Vector at(int tick);

    }

    private static Result fly(double distance, double height, Vector held, Keys keys) {

        Vector end = new Vector(distance, 0, 0);
        Trajectory trajectory = Trajectory.solve(end, height).steered(held);
        int pushes = trajectory.pushes(GROUND);
        Vector speed = trajectory.push(GROUND);
        Flight flight = new Flight(end, trajectory, held, speed.getY(), pushes);

        Vector position = new Vector();
        boolean check = false;
        int corrections = 0;

        for (int tick = 0; tick <= (int) trajectory.getTicks(); tick++) {

            if (check) {

                Vector corrected = flight.correction();

                if (corrected != null) {
                    speed = corrected;
                    corrections++;
                }
            }

            if (tick >= 1 && tick <= pushes) {
                speed = trajectory.glide(tick);
            }

            speed.add(keys.at(tick));

            Location from = position.toLocation(null);
            double part = tick == (int) trajectory.getTicks() ? trajectory.getTicks() - tick : 1;

            position.add(speed.clone().multiply(part));
            check = part == 1 && flight.move(from, position.toLocation(null));
            speed = new Vector(speed.getX() * 0.91, (speed.getY() - trajectory.getGravity()) * 0.98, speed.getZ() * 0.91);
        }

        return new Result(position, corrections);
    }

}
