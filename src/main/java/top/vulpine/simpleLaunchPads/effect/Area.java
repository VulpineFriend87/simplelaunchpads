package top.vulpine.simpleLaunchPads.effect;

import org.bukkit.World;
import org.bukkit.util.Vector;
import top.vulpine.simpleLaunchPads.editor.Outline;
import top.vulpine.simpleLaunchPads.pad.Position;
import top.vulpine.simpleLaunchPads.pad.Surface;

import java.util.Collection;
import java.util.List;
import java.util.function.ToDoubleFunction;

/**
 * The blocks of a pad and the lines around them.
 *
 * @param contours the line around the pad, or around each block
 * @param blocks the centers of the surfaces of the blocks
 */
record Area(List<Contour> contours, List<Vector> blocks) {

    /** How big the line around a single block is, as a part of the block. */
    private static final double INSET = 0.8;

    static Area of(List<Position> positions, World world, Around around) {
        return of(positions, position -> Surface.of(position.block(world)).getY(), around);
    }

    static Area of(List<Position> positions, ToDoubleFunction<Position> height, Around around) {

        List<Vector> blocks = positions.stream()
                .map(position -> new Vector(position.x() + 0.5, height.applyAsDouble(position), position.z() + 0.5))
                .toList();

        if (around == Around.PAD) {
            return new Area(List.of(contour(positions, height)), blocks);
        }

        return new Area(positions.stream().map(position -> {

            Vector center = new Vector(position.x() + 0.5, height.applyAsDouble(position), position.z() + 0.5);
            Contour contour = contour(List.of(position), height);

            return new Contour(contour.points().stream()
                    .map(point -> point.subtract(center).multiply(INSET).add(center))
                    .toList(), contour.length() * INSET);
        }).toList(), blocks);
    }

    private static Contour contour(Collection<Position> positions, ToDoubleFunction<Position> height) {

        List<Vector> points = Outline.of(positions, height);

        return new Contour(points, (double) points.size() / Outline.SIDE_POINTS);
    }

}
