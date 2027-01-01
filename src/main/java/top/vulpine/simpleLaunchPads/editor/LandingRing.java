package top.vulpine.simpleLaunchPads.editor;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import top.vulpine.simpleLaunchPads.launch.FreeDirection;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * The ring where a free direction lands, with a line as high as its path.
 */
final class LandingRing {

    private static final double SPACING = 1.2;

    private static final int MAX_DOTS = 96;

    /** How long the landings are kept, since the ground can change. */
    private static final long MAX_AGE = TimeUnit.SECONDS.toNanos(5);

    /** How long after the last change the ring is drawn in full. */
    private static final long SETTLE = TimeUnit.MILLISECONDS.toNanos(300);

    private Vector start;

    private double distance;

    private double height;

    private List<Vector> ring;

    private long found;

    /** When the distance last changed. */
    private long moved = System.nanoTime() - SETTLE;

    /**
     * Finds the landings again if the pad changed or they are old.
     *
     * @param from the center of the pad
     * @param distance the distance of the pad
     * @param height the height of the pad
     * @return true if they were found again
     */
    boolean update(Location from, double distance, double height) {

        long now = System.nanoTime();

        if (ring != null && now - found < MAX_AGE && from.toVector().equals(start)
                && distance == this.distance && height == this.height) {
            return false;
        }

        if (ring != null && distance != this.distance) {
            this.moved = now;
        }

        this.start = from.toVector();
        this.distance = distance;
        this.height = height;
        this.ring = find(from);
        this.found = now;

        return true;
    }

    private List<Vector> find(Location from) {

        int dots = (int) Math.min(MAX_DOTS, 2 * Math.PI * distance / SPACING);
        List<Vector> landings = new ArrayList<>();

        for (int dot = 0; dot < dots; dot++) {
            landings.add(FreeDirection.landing(from,
                    new Vector(distance, 0, 0).rotateAroundY(2 * Math.PI * dot / dots), height));
        }

        return landings;
    }

    boolean isReady() {
        return ring != null;
    }

    void draw(Player player, Color color, double spacing, long time) {

        Location from = start.toLocation(player.getWorld());

        ArcRenderer.column(player, from, height, color, spacing);

        if (System.nanoTime() - moved < SETTLE) {
            ArcRenderer.movingDots(player, from, ring, color);
        } else {
            ArcRenderer.dots(player, from, ring, color, time);
        }
    }

}
