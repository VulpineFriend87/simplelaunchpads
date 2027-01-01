package top.vulpine.simpleLaunchPads.pad;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Groups of blocks that touch each other.
 */
public final class Blocks {

    private Blocks() {
    }

    /**
     * Finds the blocks that can be reached from one of them, side by side.
     *
     * @param start the block to start from
     * @param positions the blocks
     * @return the blocks in its group, starting with it
     */
    public static List<Position> group(Position start, Collection<Position> positions) {

        Set<Position> left = new HashSet<>(positions);
        List<Position> group = new ArrayList<>();
        Deque<Position> next = new ArrayDeque<>(List.of(start));

        left.remove(start);

        while (!next.isEmpty()) {

            Position position = next.poll();
            group.add(position);

            for (Position side : position.sides()) {
                if (left.remove(side)) {
                    next.add(side);
                }
            }
        }

        return group;
    }

}
