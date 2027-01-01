package top.vulpine.simpleLaunchPads.effect;

import org.bukkit.util.Vector;

import java.util.List;

/**
 * The line around one or more blocks.
 *
 * @param points its points, clockwise
 * @param length its length in blocks
 */
record Contour(List<Vector> points, double length) {

    /**
     * @param distance how far along the line, in blocks
     * @return the point there
     */
    Vector at(double distance) {

        double index = index(distance);
        Vector from = points.get((int) index);
        Vector step = points.get(((int) index + 1) % points.size()).clone().subtract(from);

        // A pad with a hole has two lines.
        return step.lengthSquared() > 1 ? from.clone() : from.clone().add(step.multiply(index % 1));
    }

    /**
     * @param distance how far along the line, in blocks
     * @return the direction away from the blocks, of length 1
     */
    Vector outward(double distance) {

        int index = (int) index(distance);
        Vector step = points.get((index + 1) % points.size()).clone().subtract(points.get(index)).setY(0);

        return step.lengthSquared() == 0 ? step : new Vector(step.getZ(), 0, -step.getX()).normalize();
    }

    private double index(double distance) {

        double part = distance / length;

        return Math.min((part - Math.floor(part)) * points.size(), points.size() - 1e-6);
    }

}
