package top.vulpine.simpleLaunchPads.editor;

import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import top.vulpine.simpleLaunchPads.pad.PadManager;
import top.vulpine.simpleLaunchPads.pad.Position;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * The blocks a player paints with the crosshair while holding the click, for a new pad or for a saved one.
 */
public class Selection {

    private static final int REACH = 16;

    private static final int MAX_BLOCKS = 256;

    /** How long a selection is new, in nanoseconds. */
    private static final long NEW = TimeUnit.MILLISECONDS.toNanos(100);

    private final long started = System.nanoTime();

    private final PadManager pads;

    private final World world;

    private final Position first;

    /** The blocks the pad already has. */
    private final Set<Position> saved;

    private final Set<Position> positions = new LinkedHashSet<>();

    /** The blocks the crosshair passed over since the last click. */
    private final List<Position> trail = new ArrayList<>();

    /** Whether the item of the player is in use, which tells when the click is released. */
    private boolean exact;

    /** The block under the crosshair, or null if it is not at the height of the first one. */
    private Position last;

    /**
     * @param pads the pads
     * @param first the first block
     * @param saved the blocks the pad already has, empty for a new pad
     */
    public Selection(PadManager pads, Block first, Collection<Position> saved) {
        this.saved = Set.copyOf(saved);
        this.pads = pads;
        this.world = first.getWorld();
        this.first = Position.of(first);
        this.last = this.first;
        this.positions.add(this.first);
    }

    /**
     * Follows the crosshair, without adding blocks: the player may have released the click.
     *
     * @param player the player
     */
    public void follow(Player player) {

        Block looking = player.getTargetBlockExact(REACH);
        Position position = looking == null || looking.getY() != first.y() ? null : Position.of(looking);

        if (position != null && !position.equals(last)) {
            if (last == null) {
                trail.add(position);
            } else {
                trail.addAll(last.lineTo(position));
            }
        }

        this.last = position;
    }

    /**
     * Adds the blocks the crosshair passed over, for a click that is still held.
     *
     * @return true if there are more blocks
     */
    public boolean paint() {

        int before = positions.size();

        for (Position position : trail) {
            if (positions.size() < MAX_BLOCKS && canAdd(position)) {
                positions.add(position);
            }
        }

        trail.clear();

        return positions.size() > before;
    }

    private boolean canAdd(Position position) {
        return position.sides().stream().anyMatch(side -> positions.contains(side) || saved.contains(side))
                && pads.at(position) == null
                && !position.block(world).getType().isAir();
    }

    public boolean isExact() {
        return exact;
    }

    public void setExact() {
        this.exact = true;
    }

    public boolean isNew() {
        return System.nanoTime() - started < NEW;
    }

    public List<Position> getPositions() {
        return List.copyOf(positions);
    }

}
