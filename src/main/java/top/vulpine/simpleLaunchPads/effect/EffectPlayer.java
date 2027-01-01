package top.vulpine.simpleLaunchPads.effect;

import com.tcoded.folialib.wrapper.task.WrappedTask;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import top.vulpine.simpleLaunchPads.SimpleLaunchPads;
import top.vulpine.simpleLaunchPads.editor.Outline;
import top.vulpine.simpleLaunchPads.pad.Pad;
import top.vulpine.simpleLaunchPads.pad.Position;
import top.vulpine.simpleLaunchPads.pad.Surface;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Draws the particles of the pads.
 */
public class EffectPlayer {

    /** How often the particles on the blocks are drawn, in ticks. */
    private static final int BLOCK_TICKS = 4;

    /** How far particles are seen, in blocks. */
    private static final double VIEW_DISTANCE = 32;

    private static final double LIFT = 0.1;

    private final SimpleLaunchPads plugin;

    /** The path each player is shown from a menu. */
    private final Map<UUID, WrappedTask> previews = new ConcurrentHashMap<>();

    /** The particles of the launched players. */
    private final Map<UUID, Trail> trails = new ConcurrentHashMap<>();

    private volatile long time;

    public EffectPlayer(SimpleLaunchPads plugin) {
        this.plugin = plugin;
        plugin.getScheduler().runTimer(this::drawBlocks, BLOCK_TICKS, BLOCK_TICKS);
    }

    private void drawBlocks() {

        this.time += BLOCK_TICKS;

        for (Pad pad : plugin.getPads().all()) {

            World world = pad.effects.block.isNone() ? null : Bukkit.getWorld(pad.world);

            if (world == null) {
                continue;
            }

            Location location = pad.getPositions().get(0).block(world).getLocation();

            if (isSeen(location)) {
                plugin.getScheduler().runAtLocation(location, task -> drawBlock(pad, world));
            }
        }
    }

    private static boolean isSeen(Location location) {
        return location.isChunkLoaded() && location.getWorld().getPlayers().stream()
                .anyMatch(player -> player.getLocation().distanceSquared(location) <= VIEW_DISTANCE * VIEW_DISTANCE);
    }

    private void drawBlock(Pad pad, World world) {

        Effect effect = pad.effects.block;
        List<Position> positions = pad.getPositions();
        Location center = pad.center(world);
        List<Vector> outline = Outline.of(positions, position -> Surface.of(position.block(world)).getY()).stream()
                .map(point -> point.subtract(center.toVector()))
                .toList();
        double radius = outline.stream().mapToDouble(point -> Math.max(Math.abs(point.getX()), Math.abs(point.getZ())))
                .max().orElse(0.5);

        draw(effect, center, blockOf(pad, world), Shapes.block(effect.shape, effect.amount, outline, radius, time), time);
    }

    private void launch(Pad pad, Location start) {

        Effect effect = pad.effects.launch.copy();

        if (effect.isNone()) {
            return;
        }

        BlockData block = blockOf(pad, start.getWorld());
        int[] tick = {0};

        plugin.getScheduler().runAtLocationTimer(start, task -> {

            if (tick[0] >= Shapes.LAUNCH_TICKS) {
                task.cancel();
                return;
            }

            draw(effect, start, block, Shapes.launch(effect.shape, effect.amount, tick[0]), tick[0]++ * 4L);
        }, 1, 1);
    }

    /**
     * Starts the particles of a launched player.
     *
     * @param player the player
     * @param pad the pad
     */
    public void launch(Player player, Pad pad) {
        launch(pad, player.getLocation());
        trails.put(player.getUniqueId(), new Trail(pad, blockOf(pad, player.getWorld())));
    }

    /**
     * Draws the particles of a launched player who moved.
     *
     * @param player the player
     * @param from where the movement started
     * @param to where it ended
     */
    public void move(Player player, Location from, Location to) {

        Trail trail = trails.get(player.getUniqueId());

        if (trail != null) {
            trail.draw(from, to);
        }
    }

    public void stop(Player player) {
        trails.remove(player.getUniqueId());
    }

    /**
     * Shows a player the particles of a launch.
     *
     * @param player the player
     * @param pad the pad
     * @param place which particles, or null for all of them
     */
    public void preview(Player player, Pad pad, Place place) {

        World world = Bukkit.getWorld(pad.world);
        WrappedTask last = previews.remove(player.getUniqueId());

        if (last != null) {
            last.cancel();
        }

        if (world == null || place == Place.BLOCK) {
            return;
        }

        Vector heading = player.getLocation().getDirection().setY(0);
        Location first = pad.getPositions().get(0).block(world).getLocation();

        if (heading.lengthSquared() > 0) {
            heading.normalize();
        }

        plugin.getScheduler().runAtLocation(first, task -> {

            Location start = pad.center(world);

            if (place != Place.FLIGHT) {
                launch(pad, start);
            }

            if (place != Place.LAUNCH) {
                previewFlight(player, new Trail(pad, blockOf(pad, world)), start,
                        pad.launch(start, heading).points());
            }
        });
    }

    private void previewFlight(Player player, Trail trail, Location start, List<Vector> points) {

        int[] tick = {0};

        WrappedTask preview = plugin.getScheduler().runAtLocationTimer(start, () -> {

            int next = ++tick[0];

            if (next < points.size()) {
                trail.draw(start.clone().add(points.get(next - 1)), start.clone().add(points.get(next)));
                return;
            }

            WrappedTask done = previews.remove(player.getUniqueId());

            if (done != null) {
                done.cancel();
            }
        }, 1, 1);

        previews.put(player.getUniqueId(), preview);
    }

    private static BlockData blockOf(Pad pad, World world) {

        BlockData block = pad.getPositions().get(0).block(world).getBlockData();

        return block.getMaterial().isAir() ? Material.STONE.createBlockData() : block;
    }

    static void draw(Effect effect, Location base, BlockData block, List<Shapes.Dot> dots, long step) {

        Particles.Entry entry = Particles.find(effect.particle);

        if (entry == null) {
            return;
        }

        for (int i = 0; i < dots.size(); i++) {

            Shapes.Dot dot = dots.get(i);
            Location location = base.clone().add(dot.offset()).add(0, LIFT, 0);
            Vector speed = dot.speed();
            Object data = entry.data(Colors.at(effect.color, step + i * 2L), block);

            // With a count of 0 the offsets are the speed.
            if (speed == null) {
                base.getWorld().spawnParticle(entry.particle(), location, 1, 0, 0, 0, 0, data);
            } else {
                base.getWorld().spawnParticle(entry.particle(), location, 0, speed.getX(), speed.getY(), speed.getZ(),
                        1, data);
            }
        }
    }

}
