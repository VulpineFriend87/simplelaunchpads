package top.vulpine.simpleLaunchPads.launch;

import org.bukkit.util.Vector;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Trajectory")
class TrajectoryTest {

    @ParameterizedTest
    @CsvSource({"10,0,0,3", "0,12,5,1", "-8,-20,14,4", "25,3,-25,8", "0.4,0,0,10", "0,0,0,1"})
    @DisplayName("the path ends on the target and peaks at the height")
    void lands(double x, double y, double z, double height) {

        Trajectory trajectory = Trajectory.solve(new Vector(x, y, z), height);
        List<Vector> points = trajectory.points();
        Vector end = points.get(points.size() - 1);

        assertTrue(trajectory.isReachable());
        assertEquals(x, end.getX(), 1e-6);
        assertEquals(y, end.getY(), 1e-6);
        assertEquals(z, end.getZ(), 1e-6);

        double top = points.stream().mapToDouble(Vector::getY).max().orElseThrow();
        assertEquals(Math.max(y, 0) + height, top, 1e-6);
    }

    @Test
    @DisplayName("a target out of reach is reported")
    void tooFar() {

        Trajectory far = Trajectory.solve(new Vector(120, 0, 0), 5);

        assertFalse(far.isReachable());
        assertTrue(far.push(0.6).length() < Trajectory.MAX_SPEED + 2);
        assertFalse(Trajectory.solve(new Vector(0, 50, 0), 30).isReachable());
    }

    @ParameterizedTest
    @CsvSource({"1", "2", "5", "20"})
    @DisplayName("every height reaches every distance")
    void heights(double height) {
        for (double distance = 1; distance <= Trajectory.MAX_DISTANCE; distance++) {

            Trajectory trajectory = Trajectory.solve(new Vector(distance, 0, 0), height);
            List<Vector> points = trajectory.points();

            assertTrue(trajectory.isReachable());
            assertEquals(0, points.get(points.size() - 1).distance(new Vector(distance, 0, 0)), 1e-6);
            assertEquals(height, points.stream().mapToDouble(Vector::getY).max().orElseThrow(), 1e-6);

            for (int i = 1; i < points.size(); i++) {
                assertTrue(points.get(i).getX() - points.get(i - 1).getX() <= Trajectory.MAX_SPEED + 1e-9);
            }
        }
    }

    @ParameterizedTest
    @CsvSource({"10,0,0,3,1", "10,0,0,3,0.6", "12,2,-6,4,0.8", "20,0,8,8,0.6", "25,0,0,10,0.6", "30,0,10,8,0.6", "38,0,0,10,0.6", "0,0,0,5,0.6", "43,0,0,1,0.6", "43,0,0,4,0.6",
            "30,0,30,2,1", "96,0,0,1,0.6", "60,8,0,1,0.8", "50,-9,0,1,0.6"})
    @DisplayName("players land on the target from the air and from the ground")
    void push(double x, double y, double z, double height, double slipperiness) {

        Trajectory trajectory = Trajectory.solve(new Vector(x, y, z), height);
        Vector speed = trajectory.push(slipperiness);
        Vector position = new Vector();
        int whole = (int) trajectory.getTicks();

        assertTrue(trajectory.isReachable());

        for (int tick = 0; tick <= whole; tick++) {

            if (tick >= 1 && tick <= trajectory.pushes(slipperiness)) {
                speed = trajectory.glide(tick);
            }

            double drag = tick == 0 ? 0.91 * slipperiness : 0.91;

            position.add(speed.clone().multiply(tick == whole ? trajectory.getTicks() - whole : 1));
            speed = new Vector(speed.getX() * drag, (speed.getY() - trajectory.getGravity()) * 0.98, speed.getZ() * drag);
        }

        assertEquals(0, position.distance(new Vector(x, y, z)), 1e-6);
    }

    @ParameterizedTest
    @CsvSource({"49,2,1,true", "49,4,1,true", "49,8,1,true", "49,4,1,false", "48,4,-1,true", "96,4,1,true", "60,1,0,false"})
    @DisplayName("players who hold the movement keys land on the target without a correction")
    void steered(double distance, double height, double heading, boolean sprinting) {

        Vector end = new Vector(distance, 0, 0);
        Vector thrust = Trajectory.thrust(new Vector(heading, 0, 0), sprinting);
        Trajectory trajectory = Trajectory.solve(end, height).steered(thrust);
        int pushes = trajectory.pushes(0.6);
        int whole = (int) trajectory.getTicks();

        Vector position = new Vector();
        Vector step = trajectory.push(0.6).add(thrust);
        Vector before = step;

        for (int tick = 0; tick <= whole; tick++) {

            if (tick >= 1) {
                before = step;
                step = tick <= pushes ? trajectory.glide(tick).add(thrust) : next(step, trajectory).add(thrust);
            }

            position.add(step.clone().multiply(tick == whole ? trajectory.getTicks() - whole : 1));

            if (tick > pushes + 1 && tick < whole) {
                assertEquals(0, Trajectory.thrustBetween(before, step).distance(thrust), 1e-9);
                assertNull(trajectory.correct(position, step, thrust, end, 1));
            }
        }

        assertEquals(0, position.distance(end), 0.5);
    }

    @Test
    @DisplayName("a miss is corrected early in the flight and never right before the landing")
    void correction() {

        Vector end = new Vector(49, 0, 0);
        Trajectory trajectory = Trajectory.solve(end, 4);
        List<Vector> points = trajectory.points();
        Vector beyond = new Vector(3, 0, 0);

        for (int tick : new int[]{8, points.size() - 5}) {

            Vector position = points.get(tick).clone().add(beyond);
            Vector step = points.get(tick).clone().subtract(points.get(tick - 1));
            Vector speed = trajectory.correct(position, step, new Vector(), end, 0);

            if (tick == 8) {
                assertNotNull(speed);
                assertTrue(speed.getX() < step.getX() * 0.91);
            } else {
                assertNull(speed);
            }
        }
    }

    private static Vector next(Vector speed, Trajectory trajectory) {
        return new Vector(speed.getX() * 0.91, (speed.getY() - trajectory.getGravity()) * 0.98, speed.getZ() * 0.91);
    }

}
