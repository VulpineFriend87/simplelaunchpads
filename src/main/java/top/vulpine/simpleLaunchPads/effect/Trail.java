package top.vulpine.simpleLaunchPads.effect;

import org.bukkit.Location;
import org.bukkit.block.data.BlockData;
import org.bukkit.util.Vector;
import top.vulpine.simpleLaunchPads.pad.Pad;

/**
 * The particles of a player in the air.
 */
final class Trail {

    /** The distance between two points, in blocks. */
    private static final double SPACING = 0.5;

    private static final int MAX_POINTS = 8;

    private final Pad pad;

    /** The block of the pad, which is out of reach during the flight on Folia. */
    private final BlockData block;

    private int tick;

    Trail(Pad pad, BlockData block) {
        this.pad = pad;
        this.block = block;
    }

    /**
     * Draws the particles of a movement.
     *
     * @param from where it started
     * @param to where it ended
     */
    void draw(Location from, Location to) {

        Effect effect = pad.effects.flight;
        int start = tick++;

        if (effect.isNone()) {
            return;
        }

        Vector step = to.toVector().subtract(from.toVector());
        Vector heading = step.clone().setY(0);
        int points = (int) Math.min(MAX_POINTS, Math.max(1, Math.ceil(step.length() / SPACING)));

        if (heading.lengthSquared() > 0) {
            heading.normalize();
        }

        for (int i = 1; i <= points; i++) {

            double part = (double) i / points;

            EffectPlayer.draw(effect, from.clone().add(step.clone().multiply(part)), block,
                    Shapes.flight(effect.shape, effect.amount, heading, start + part), start, null);
        }
    }

}
