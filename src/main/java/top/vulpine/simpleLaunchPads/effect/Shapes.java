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
    static final int LAUNCH_TICKS = 12;

    /** How often the particles on the blocks are drawn, in ticks. */
    static final int BLOCK_TICKS = 2;

    /** How many draws there are between two of a shape that does not run. */
    private static final int STILL_INTERVAL = 2;

    /** The most particles of a large pad in a draw. */
    private static final int MAX_DOTS = 160;

    private static final double TURN = 2 * Math.PI;

    /** The slowest a line runs, in blocks per tick. */
    private static final double RUN_SPEED = 0.25;

    /** The longest time a line takes to run around a pad, in ticks. */
    private static final double RUN_TICKS = 60;

    /** The distance between two particles of a line, in blocks. */
    private static final double RUN_SPACING = 0.15;

    private static final double RISE_TICKS = 40;

    private static final double RISE_HEIGHT = 1.5;

    /** Half the width of a block that particles stay in. */
    private static final double INSIDE = 0.45;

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
     * @param effect the effect
     * @param area the blocks of the pad
     * @param time the current tick
     * @return the particles of a draw
     */
    static List<Dot> block(Effect effect, Area area, long time) {

        List<Dot> dots = new ArrayList<>();
        int amount = effect.amount;

        if (!effect.shape.hasLines() && time / BLOCK_TICKS % STILL_INTERVAL != 0) {
            return dots;
        }

        switch (effect.shape) {
            case SQUARE -> along(area, amount / 2.0, time * 0.05, (contour, distance) ->
                    dots.add(still(contour.at(distance))));
            case WAVE -> along(area, amount / 2.0, time * 0.05, (contour, distance) ->
                    dots.add(still(contour.at(distance).add(up(0.3 + 0.3 * Math.sin(distance * 2 + time * 0.15))))));
            case CHASE -> run(dots, effect, area, time, BLOCK_TICKS, 0);
            case SPIRAL -> run(dots, effect, area, time, BLOCK_TICKS, RISE_HEIGHT);
            case CIRCLE -> {

                int count = Math.max(2, Math.min(amount * 2, MAX_DOTS / area.blocks().size()));

                for (Vector block : area.blocks()) {
                    ring(dots, block, 0.38, count, time * TURN / 80);
                }
            }
            case FOUNTAIN -> {
                for (int i = 0; i < total(amount, area, 60); i++) {
                    dots.add(new Dot(inside(area), new Vector(random(0.03), 0.2 + random(0.05), random(0.03))));
                }
            }
            case SCATTER -> {
                for (int i = 0; i < total(amount, area, 60); i++) {
                    dots.add(still(inside(area).add(up(0.5 + random(0.5)))));
                }
            }
        }

        return dots;
    }

    /**
     * @param effect the effect
     * @param area the blocks of the pad
     * @param tick how long after the launch, in ticks
     * @return the particles of a tick
     */
    static List<Dot> launch(Effect effect, Area area, int tick) {

        List<Dot> dots = new ArrayList<>();
        double part = (double) tick / LAUNCH_TICKS;
        int amount = effect.amount;

        switch (effect.shape) {
            case SQUARE -> along(area, amount, 0, (contour, distance) -> {

                // Fast at the start, then slower.
                double out = (1 - (1 - part) * (1 - part)) * (effect.around == Around.PAD ? 1.6 : 0.5);

                dots.add(still(contour.at(distance).add(contour.outward(distance).multiply(out))));
            });
            case WAVE -> along(area, amount, 0, (contour, distance) ->
                    dots.add(still(contour.at(distance).add(up(part * 2.5)))));
            case CHASE -> race(dots, effect, area, tick, 0);
            case SPIRAL -> race(dots, effect, area, tick, 3);
            case CIRCLE -> {

                int count = Math.max(2, Math.min(amount * 2, MAX_DOTS / area.blocks().size()));

                for (Vector block : area.blocks()) {
                    ring(dots, block.clone().add(up(part * 2)), 0.45 - part * 0.35, count, tick * TURN / 24);
                }
            }
            case FOUNTAIN -> {
                for (int i = 0; i < total(amount, area, 40) && tick < LAUNCH_TICKS / 2; i++) {
                    dots.add(new Dot(inside(area).add(up(Math.random() * part * 4)),
                            new Vector(random(0.03), 0.5 + random(0.2), random(0.03))));
                }
            }
            case SCATTER -> {
                for (int i = 0; i < total(amount * 4, area, 80) && tick < 3; i++) {

                    double angle = random(Math.PI);
                    Vector speed = new Vector(Math.cos(angle), 0, Math.sin(angle)).multiply(0.1 + Math.random() * 0.15);

                    dots.add(new Dot(inside(area), speed.setY(0.05 + Math.random() * 0.2)));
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
        Vector feet = new Vector();

        switch (shape) {
            case SQUARE -> {
                for (int i = 0; i < amount * 2; i++) {

                    double along = 2.0 * i / amount;
                    double side = (along % 1) * 2 * FLIGHT_RADIUS - FLIGHT_RADIUS;

                    dots.add(still(switch ((int) along) {
                        case 0 -> new Vector(side, 0, -FLIGHT_RADIUS);
                        case 1 -> new Vector(FLIGHT_RADIUS, 0, side);
                        case 2 -> new Vector(-side, 0, FLIGHT_RADIUS);
                        default -> new Vector(-FLIGHT_RADIUS, 0, -side);
                    }));
                }
            }
            case CHASE, CIRCLE -> ring(dots, feet, FLIGHT_RADIUS, amount * 2, 0);
            case SPIRAL -> ring(dots, feet, FLIGHT_RADIUS, amount, time * TURN / 12);
            case WAVE -> {

                Vector side = new Vector(-heading.getZ(), 0, heading.getX());

                for (int i = 0; i < amount; i++) {
                    double along = Math.sin(time * TURN / 16 + i * TURN / amount);
                    dots.add(still(side.clone().multiply(along * FLIGHT_RADIUS * 1.5)));
                }
            }
            case FOUNTAIN -> {
                for (int i = 0; i < amount; i++) {
                    dots.add(new Dot(new Vector(random(0.2), 0, random(0.2)),
                            new Vector(random(0.05), -0.2, random(0.05))));
                }
            }
            case SCATTER -> {
                for (int i = 0; i < amount; i++) {
                    dots.add(still(new Vector(random(0.35), random(0.2), random(0.35))));
                }
            }
        }

        return dots;
    }

    private interface Point {
        void draw(Contour contour, double distance);
    }

    /** Draws evenly spaced points on every line around the blocks. */
    private static void along(Area area, double perBlock, double moved, Point point) {

        double length = area.contours().stream().mapToDouble(Contour::length).sum();
        double density = Math.min(perBlock, MAX_DOTS / length);

        for (Contour contour : area.contours()) {

            int count = Math.max(1, (int) Math.round(contour.length() * density));

            for (int i = 0; i < count; i++) {
                point.draw(contour, moved + contour.length() * i / count);
            }
        }
    }

    /** Draws lines that run around the blocks, as long as the amount. */
    private static void run(List<Dot> dots, Effect effect, Area area, long time, int ticks, double height) {
        for (Contour contour : area.contours()) {

            double speed = Math.max(RUN_SPEED, contour.length() / RUN_TICKS);
            int count = count(speed * ticks + (effect.amount - 1) * RUN_SPACING, effect, area);

            for (int line = 0; line < effect.lines; line++) {

                double head = time * speed + contour.length() * line / effect.lines;
                double part = (time / RISE_TICKS + (double) line / effect.lines) % 1;

                for (int i = 0; i < count; i++) {
                    dots.add(still(contour.at(head - i * RUN_SPACING).add(up(part * height))));
                }
            }
        }
    }

    /** Draws lines that run around the blocks once and a half during a launch. */
    private static void race(List<Dot> dots, Effect effect, Area area, int tick, double height) {
        for (Contour contour : area.contours()) {

            double speed = contour.length() * 1.5 / LAUNCH_TICKS;
            int count = count(speed, effect, area);
            int rows = 1 + effect.amount / 4;

            for (int line = 0; line < effect.lines; line++) {
                for (int i = 0; i < count; i++) {

                    double moved = tick + (double) i / count;
                    Vector point = contour.at(moved * speed + contour.length() * line / effect.lines)
                            .add(up(moved / LAUNCH_TICKS * height));

                    for (int row = 0; row < rows; row++) {
                        dots.add(still(point.clone().add(up(row * 0.2))));
                    }
                }
            }
        }
    }

    private static int count(double length, Effect effect, Area area) {
        return Math.max(1, Math.min((int) Math.ceil(length / RUN_SPACING),
                MAX_DOTS / area.contours().size() / effect.lines));
    }

    private static int total(int amount, Area area, int limit) {
        return Math.min(limit, (int) Math.ceil(amount * Math.sqrt(area.blocks().size())));
    }

    private static void ring(List<Dot> dots, Vector center, double radius, int count, double angle) {
        for (int i = 0; i < count; i++) {

            double around = angle + TURN * i / count;

            dots.add(still(center.clone().add(new Vector(Math.cos(around) * radius, 0, Math.sin(around) * radius))));
        }
    }

    private static Dot still(Vector offset) {
        return new Dot(offset, null);
    }

    private static Vector up(double height) {
        return new Vector(0, height, 0);
    }

    /** A random point on the blocks. */
    private static Vector inside(Area area) {

        Vector block = area.blocks().get(ThreadLocalRandom.current().nextInt(area.blocks().size()));

        return block.clone().add(new Vector(random(INSIDE), 0, random(INSIDE)));
    }

    /** A random number between the two sides of zero. */
    private static double random(double limit) {
        return ThreadLocalRandom.current().nextDouble(-limit, limit);
    }

}
