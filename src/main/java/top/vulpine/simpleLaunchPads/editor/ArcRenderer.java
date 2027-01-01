package top.vulpine.simpleLaunchPads.editor;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.List;

/**
 * Draws arcs and outlines in particles that only one player sees.
 */
public final class ArcRenderer {

    public static final double FINE = 0.4;

    public static final double COARSE = 0.9;

    private static final float SIZE = 0.6f;

    /** Smaller dots also disappear sooner. */
    private static final float MOVING_SIZE = 0.35f;

    private static final int MOVING_STEP = 2;

    /** Half the side of a square as big as a block. */
    private static final double BLOCK = 0.5;

    /** How far above the ground lines are drawn. */
    private static final double LIFT = 0.1;

    /** How many ticks of the path there are between two lights. */
    private static final int LIGHT_DISTANCE = 12;

    /** How many ticks the square at the landing takes to grow. */
    private static final int PULSE_TICKS = 16;

    /** How far dots keep their size, in blocks. Farther ones are drawn bigger. */
    private static final double FULL_SIZE = 32;

    private static final double MAX_SCALE = 2;

    private ArcRenderer() {
    }

    /**
     * Draws an arc with lights that move along it, and a square that grows where it lands.
     *
     * @param player who sees it
     * @param start where the arc starts
     * @param points the path, relative to the start
     * @param end where it lands
     * @param color its color
     * @param spacing the distance between its dots
     * @param time the current tick, for what moves
     */
    public static void arc(Player player, Location start, List<Vector> points, Location end, Color color,
                           double spacing, long time) {

        line(player, start, points, color, spacing, time);

        square(player, end, BLOCK, color);
        square(player, end, BLOCK * (1 + (double) (time % PULSE_TICKS) / PULSE_TICKS), color);
    }

    /**
     * Draws a line from the ground up, with a square at its top.
     *
     * @param player who sees it
     * @param start where the line starts
     * @param height its height
     * @param color its color
     * @param spacing the distance between its dots
     */
    public static void column(Player player, Location start, double height, Color color, double spacing) {

        for (double above = spacing; above < height; above += spacing) {
            dot(player, start.clone().add(0, above, 0), color, SIZE);
        }

        square(player, start.clone().add(0, height - LIFT, 0), BLOCK, color);
    }

    /**
     * Draws points with lights that run through them.
     *
     * @param player who sees them
     * @param start what the points are relative to
     * @param points the points
     * @param color their color
     * @param time the current tick, for the lights
     */
    public static void dots(Player player, Location start, List<Vector> points, Color color, long time) {
        for (int i = 0; i < points.size(); i++) {

            boolean light = i % LIGHT_DISTANCE == time / 2 % LIGHT_DISTANCE;

            dot(player, start.clone().add(points.get(i)).add(0, LIFT, 0), light ? Color.WHITE : color, SIZE);
        }
    }

    /**
     * Draws some of the points, for points that move: dots stay for a while, and would pile up.
     *
     * @param player who sees them
     * @param start what the points are relative to
     * @param points the points
     * @param color their color
     */
    public static void movingDots(Player player, Location start, List<Vector> points, Color color) {
        for (int i = 0; i < points.size(); i += MOVING_STEP) {
            dot(player, start.clone().add(points.get(i)).add(0, LIFT, 0), color, MOVING_SIZE);
        }
    }

    private static void line(Player player, Location start, List<Vector> points, Color color, double spacing,
                             long time) {

        for (int i = 1; i < points.size(); i++) {

            Vector from = points.get(i - 1);
            Vector step = points.get(i).clone().subtract(from);
            int dots = Math.max(1, (int) Math.ceil(step.length() / spacing));

            for (int dot = 0; dot < dots; dot++) {
                dot(player, start.clone().add(from).add(step.clone().multiply((double) dot / dots)), color, SIZE);
            }
        }

        for (int i = (int) (time % LIGHT_DISTANCE); i < points.size(); i += LIGHT_DISTANCE) {
            dot(player, start.clone().add(points.get(i)), Color.WHITE, SIZE * 2);
        }
    }

    /**
     * Draws the outline of a group of blocks, with lights that run around it.
     *
     * @param player who sees it
     * @param points the points of the outline
     * @param color its color
     * @param time the current tick, for the lights
     */
    public static void outline(Player player, List<Vector> points, Color color, long time) {

        int lights = Outline.SIDE_POINTS * 4;

        for (int i = 0; i < points.size(); i++) {

            boolean light = i % lights == time / 2 % lights;
            Location location = points.get(i).toLocation(player.getWorld()).add(0, LIFT, 0);

            dot(player, location, light ? Color.WHITE : color, light ? SIZE * 1.5f : SIZE);
        }
    }

    private static void square(Player player, Location center, double half, Color color) {
        for (int i = 0; i < Outline.SIDE_POINTS; i++) {

            double along = -half + 2 * half * i / Outline.SIDE_POINTS;

            dot(player, center.clone().add(along, LIFT, -half), color, SIZE);
            dot(player, center.clone().add(half, LIFT, along), color, SIZE);
            dot(player, center.clone().add(-along, LIFT, half), color, SIZE);
            dot(player, center.clone().add(-half, LIFT, -along), color, SIZE);
        }
    }

    private static void dot(Player player, Location location, Color color, float size) {

        double distance = location.distance(player.getEyeLocation());
        float scale = (float) Math.max(1, Math.min(distance / FULL_SIZE, MAX_SCALE));

        // Without force, the client hides what is more than 32 blocks away.
        player.spawnParticle(Particle.DUST, location, 1, 0, 0, 0, 0,
                new Particle.DustOptions(color, size * scale), true);
    }

}
