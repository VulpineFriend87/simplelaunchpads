package top.vulpine.simpleLaunchPads.launch;

import org.bukkit.util.Vector;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

}
