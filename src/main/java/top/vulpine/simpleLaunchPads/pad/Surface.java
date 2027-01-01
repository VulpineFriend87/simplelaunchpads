package top.vulpine.simpleLaunchPads.pad;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;

/**
 * Where players stand on a block.
 */
public final class Surface {

    /** How far above a block a player already counts as standing on it. */
    private static final double REACH = 0.1;

    private Surface() {
    }

    /**
     * @param block the block
     * @return the center of its surface
     */
    public static Location of(Block block) {
        return new Location(block.getWorld(), block.getX() + 0.5, heightOf(block), block.getZ() + 0.5);
    }

    /**
     * @param block the block
     * @param y the height of a player's feet
     * @return true if the player stands on it
     */
    public static boolean isOn(Block block, double y) {

        double above = y - heightOf(block);

        return !block.getType().isAir() && above >= -0.01 && above <= REACH;
    }

    /**
     * Finds the ground at a clicked face: the top of the block, or the floor in front of a wall.
     *
     * @param block the block
     * @param face the face
     * @return the center of that ground
     */
    public static Location landing(Block block, BlockFace face) {

        Block ground = block;

        if (!block.isPassable() && face != BlockFace.UP && !block.getRelative(BlockFace.UP).isPassable()) {
            ground = block.getRelative(face);
        }

        while (ground.isPassable() && ground.getY() > ground.getWorld().getMinHeight()) {
            ground = ground.getRelative(BlockFace.DOWN);
        }

        return of(ground);
    }

    private static double heightOf(Block block) {
        return block.isPassable() ? block.getY() : block.getBoundingBox().getMaxY();
    }

}
