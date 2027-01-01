package top.vulpine.simpleLaunchPads.pad;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.util.ArrayList;
import java.util.List;

/**
 * A block a pad is on.
 */
public record Position(String world, int x, int y, int z) {

    public static Position of(Block block) {
        return new Position(block.getWorld().getName(), block.getX(), block.getY(), block.getZ());
    }

    /**
     * @param world the world
     * @param text the coordinates, as written by {@link #text()}
     * @return the position
     */
    public static Position parse(String world, String text) {

        String[] parts = text.split(",");

        if (parts.length != 3) {
            throw new IllegalArgumentException("invalid block '" + text + "'");
        }

        return new Position(world, Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim()),
                Integer.parseInt(parts[2].trim()));
    }

    public String text() {
        return x + ", " + y + ", " + z;
    }

    /**
     * @return the blocks that touch this one at the same height: north, east, south and west
     */
    public List<Position> sides() {
        return List.of(new Position(world, x, y, z - 1), new Position(world, x + 1, y, z),
                new Position(world, x, y, z + 1), new Position(world, x - 1, y, z));
    }

    /**
     * @param end another block at the same height
     * @return the blocks on the way to it, side by side, without this one
     */
    public List<Position> lineTo(Position end) {

        List<Position> line = new ArrayList<>();
        int width = Math.abs(end.x - x);
        int length = Math.abs(end.z - z);
        int nextX = x;
        int nextZ = z;

        for (int stepsX = 0, stepsZ = 0; stepsX < width || stepsZ < length; ) {

            if ((2 * stepsX + 1) * length < (2 * stepsZ + 1) * width) {
                nextX += Integer.signum(end.x - x);
                stepsX++;
            } else {
                nextZ += Integer.signum(end.z - z);
                stepsZ++;
            }

            line.add(new Position(world, nextX, y, nextZ));
        }

        return line;
    }

    /**
     * @param in the world of this position
     * @return the block
     */
    public Block block(World in) {
        return in.getBlockAt(x, y, z);
    }

    /**
     * @param location where to measure from, in any world
     * @return the squared distance, or infinity in another world
     */
    public double distanceSquared(Location location) {

        if (!location.getWorld().getName().equals(world)) {
            return Double.POSITIVE_INFINITY;
        }

        double dx = x + 0.5 - location.getX();
        double dy = y + 0.5 - location.getY();
        double dz = z + 0.5 - location.getZ();

        return dx * dx + dy * dy + dz * dz;
    }

}
