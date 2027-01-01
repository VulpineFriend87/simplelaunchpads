package top.vulpine.simpleLaunchPads.effect;

import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Finds where the particles of an effect are, tick by tick.
 */
final class Shapes {

    /** How long a launch effect lasts, in ticks. */
    static final int LAUNCH_TICKS = 10;

    private static final double TURN = 2 * Math.PI;

    /** How long a spiral on a block takes to rise, in ticks. */
    private static final double RISE_TICKS = 40;

    private static final double RISE_HEIGHT = 2;

    /** How long a wave on a block takes to grow, in ticks. */
    private static final double WAVE_TICKS = 24;

    /** How many ticks after each other the waves of a launch start. */
    private static final int WAVE_DELAY = 3;

    private static final double LAUNCH_RADIUS = 2.5;

    private static final double FLIGHT_RADIUS = 0.45;

    /**
     * A particle.
     *
     * @param offset where it is
     * @param speed where it goes, or null if it stays
     */
    record Dot(Vector offset, Vector speed) {
    }

    private Shapes() {
    }

    /**
     * @param shape the shape
     * @param amount the amount of the effect
     * @param outline the line around the blocks, relative to the center
     * @param radius half the width of the pad
     * @param time the current tick
     * @return the particles of a tick, relative to the center of the pad
     */
    static List<Dot> block(Shape shape, int amount, List<Vector> outline, double radius, long time) {

        List<Dot> dots = new ArrayList<>();

        switch (shape) {
            case SQUARE -> {

                // Large pads have a longer line.
                int count = Math.max(amount * 2, amount * outline.size() / 10);

                for (int i = 0; i < count; i++) {
                    dots.add(still(outline.get((int) ((i * outline.size() / count + time / 2) % outline.size()))));
                }
            }
            case CIRCLE -> ring(dots, radius + 0.25, amount * 2, time / RISE_TICKS * TURN / 4, 0);
            case SPIRAL -> {
                for (int i = 0; i < amount; i++) {
                    double part = (time / RISE_TICKS + (double) i / amount) % 1;
                    dots.add(still(around(radius + 0.1, part * 2 * TURN, part * RISE_HEIGHT)));
                }
            }
            case WAVE -> {
                double part = time % WAVE_TICKS / WAVE_TICKS;
                ring(dots, radius * 0.3 + part * (radius + 0.5), amount * 3, 0, 0);
            }
            case FOUNTAIN -> {
                for (int i = 0; i < amount; i++) {
                    dots.add(new Dot(inside(radius * 0.5), new Vector(random(0.05), 0.2 + random(0.05), random(0.05))));
                }
            }
            case SCATTER -> {
                for (int i = 0; i < amount; i++) {
                    dots.add(still(inside(radius).setY(0.5 + random(0.5))));
                }
            }
        }

        return dots;
    }

    /**
     * @param shape the shape
     * @param amount the amount of the effect
     * @param tick how long after the launch, in ticks
     * @return the particles of a tick, relative to where the player was launched from
     */
    static List<Dot> launch(Shape shape, int amount, int tick) {

        List<Dot> dots = new ArrayList<>();
        double part = (double) tick / LAUNCH_TICKS;

        switch (shape) {
            case SQUARE -> square(dots, 0.5 + part * (LAUNCH_RADIUS - 0.5), amount * 4, 0);
            case CIRCLE -> ring(dots, 0.5 + part * (LAUNCH_RADIUS - 0.5), amount * 4, 0, 0);
            case SPIRAL -> {
                for (int half = 0; half < 2; half++) {
                    double step = part + half * 0.5 / LAUNCH_TICKS;
                    ring(dots, 0.9, amount, step * 1.5 * TURN, step * 3);
                }
            }
            case WAVE -> {
                for (int start = 0; start <= tick && start <= 2 * WAVE_DELAY; start += WAVE_DELAY) {
                    ring(dots, 0.4 + (tick - start) * 0.3, amount * 3, start, 0);
                }
            }
            case FOUNTAIN -> {
                for (int i = 0; i < amount * 2 && tick < LAUNCH_TICKS / 2; i++) {
                    dots.add(new Dot(inside(0.4), new Vector(random(0.15), 0.4 + random(0.2), random(0.15))));
                }
            }
            case SCATTER -> {
                for (int i = 0; i < amount * 6 && tick < 3; i++) {
                    dots.add(still(inside(1.2).setY(0.6 + random(0.6))));
                }
            }
        }

        return dots;
    }

    /**
     * @param shape the shape
     * @param amount the amount of the effect
     * @param heading where the player goes, of length 1, without the height
     * @param time the current tick, with its parts
     * @return the particles around a point of the path
     */
    static List<Dot> flight(Shape shape, int amount, Vector heading, double time) {

        List<Dot> dots = new ArrayList<>();

        switch (shape) {
            case SQUARE -> square(dots, FLIGHT_RADIUS, amount * 2, 0);
            case CIRCLE -> ring(dots, FLIGHT_RADIUS, amount * 2, 0, 0);
            case SPIRAL -> ring(dots, FLIGHT_RADIUS, amount, time * TURN / 12, 0);
            case WAVE -> {

                Vector side = new Vector(-heading.getZ(), 0, heading.getX());

                for (int i = 0; i < amount; i++) {
                    double along = Math.sin(time * TURN / 16 + i * TURN / amount);
                    dots.add(still(side.clone().multiply(along * FLIGHT_RADIUS * 1.5)));
                }
            }
            case FOUNTAIN -> {
                for (int i = 0; i < amount; i++) {
                    dots.add(new Dot(inside(0.2), new Vector(random(0.05), -0.2, random(0.05))));
                }
            }
            case SCATTER -> {
                for (int i = 0; i < amount; i++) {
                    dots.add(still(inside(0.35).setY(random(0.2))));
                }
            }
        }

        return dots;
    }

    private static void ring(List<Dot> dots, double radius, int count, double angle, double above) {
        for (int i = 0; i < count; i++) {
            dots.add(still(around(radius, angle + TURN * i / count, above)));
        }
    }

    private static void square(List<Dot> dots, double half, int count, double above) {
        for (int i = 0; i < count; i++) {

            double along = 4.0 * i / count;
            double side = (along % 1) * 2 * half - half;

            dots.add(still(switch ((int) along) {
                case 0 -> new Vector(side, above, -half);
                case 1 -> new Vector(half, above, side);
                case 2 -> new Vector(-side, above, half);
                default -> new Vector(-half, above, -side);
            }));
        }
    }

    private static Dot still(Vector offset) {
        return new Dot(offset, null);
    }

    private static Vector around(double radius, double angle, double above) {
        return new Vector(Math.cos(angle) * radius, above, Math.sin(angle) * radius);
    }

    private static Vector inside(double half) {
        return new Vector(random(half), 0, random(half));
    }

    /** A random number between the two sides of zero. */
    private static double random(double limit) {
        return ThreadLocalRandom.current().nextDouble(-limit, limit);
    }

}
