package top.vulpine.simpleLaunchPads.editor;

import org.bukkit.util.Vector;
import top.vulpine.simpleLaunchPads.pad.Position;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.ToDoubleFunction;

/**
 * The line around a group of blocks.
 */
public final class Outline {

    /** How many points there are on the side of a block. */
    public static final int SIDE_POINTS = 5;

    private record Corner(int x, int y, int z) {
    }

    private record Side(Position block, Corner from, Corner to) {
    }

    private Outline() {
    }

    /**
     * @param positions the blocks
     * @param height the height of the surface of a block
     * @return the points of the line, in the order of a walk around the blocks
     */
    public static List<Vector> of(Collection<Position> positions, ToDoubleFunction<Position> height) {

        Map<Corner, Deque<Side>> sides = sidesOf(new HashSet<>(positions));
        List<Vector> points = new ArrayList<>();

        while (!sides.isEmpty()) {

            Corner corner = sides.keySet().iterator().next();

            while (sides.containsKey(corner)) {

                Deque<Side> starting = sides.get(corner);
                Side side = starting.poll();

                if (starting.isEmpty()) {
                    sides.remove(corner);
                }

                addPoints(points, side, height.applyAsDouble(side.block()));
                corner = side.to();
            }
        }

        return points;
    }

    /** The sides no other block touches, clockwise, by the corner they start from. */
    private static Map<Corner, Deque<Side>> sidesOf(Set<Position> positions) {

        Map<Corner, Deque<Side>> sides = new LinkedHashMap<>();

        for (Position position : positions) {

            int x = position.x();
            int y = position.y();
            int z = position.z();

            Corner[] corners = {new Corner(x, y, z), new Corner(x + 1, y, z),
                    new Corner(x + 1, y, z + 1), new Corner(x, y, z + 1)};
            List<Position> neighbors = position.sides();

            for (int i = 0; i < corners.length; i++) {
                if (!positions.contains(neighbors.get(i))) {
                    sides.computeIfAbsent(corners[i], corner -> new ArrayDeque<>())
                            .add(new Side(position, corners[i], corners[(i + 1) % corners.length]));
                }
            }
        }

        return sides;
    }

    private static void addPoints(List<Vector> points, Side side, double height) {
        for (int i = 0; i < SIDE_POINTS; i++) {

            double along = (double) i / SIDE_POINTS;

            points.add(new Vector(side.from().x() + (side.to().x() - side.from().x()) * along, height,
                    side.from().z() + (side.to().z() - side.from().z()) * along));
        }
    }

}
