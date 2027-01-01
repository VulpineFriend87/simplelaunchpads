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
import top.vulpine.simpleLaunchPads.pad.Pad;
import top.vulpine.simpleLaunchPads.pad.Position;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Draws the particles of the pads.
 */
public class EffectPlayer {

    /** How long the blocks of a pad are remembered, in ticks. */
    private static final int AREA_TICKS = 40;

    /** How far particles are seen, in blocks. */
    private static final double VIEW_DISTANCE = 32;

    private static final double LIFT = 0.1;

    /** The size of the dust of a line. Smaller dust lasts less, so the line does not fill its way. */
    private static final float LINE_SIZE = 0.6f;

    private final SimpleLaunchPads plugin;

    /** The path each player is shown from a menu. */
    private final Map<UUID, WrappedTask> previews = new ConcurrentHashMap<>();

    /** The particles of the launched players. */
    private final Map<UUID, Trail> trails = new ConcurrentHashMap<>();

    private final Map<Integer, Known> areas = new ConcurrentHashMap<>();

    private volatile long time;

    /**
     * The blocks of a pad at a time.
     */
    private record Known(Area area, List<Position> positions, Around around, long time) {
    }

    public EffectPlayer(SimpleLaunchPads plugin) {
        this.plugin = plugin;
        plugin.getScheduler().runTimer(this::drawBlocks, Shapes.BLOCK_TICKS, Shapes.BLOCK_TICKS);
    }

    private void drawBlocks() {

        this.time += Shapes.BLOCK_TICKS;

        for (Pad pad : plugin.getPads().all()) {

            World world = pad.effects.block.isNone() ? null : Bukkit.getWorld(pad.world);

            if (world == null) {
                continue;
            }

            Location location = pad.getPositions().get(0).block(world).getLocation();

            List<Player> viewers = location.isChunkLoaded() ? viewers(location) : List.of();

            if (!viewers.isEmpty()) {
                plugin.getScheduler().runAtLocation(location, task -> drawBlock(pad, world, viewers));
            }
        }
    }

    /** The players near a pad, without the ones who edit pads with no menu open. */
    private List<Player> viewers(Location location) {
        return location.getWorld().getPlayers().stream()
                .filter(player -> player.getLocation().distanceSquared(location) <= VIEW_DISTANCE * VIEW_DISTANCE)
                .filter(player -> !plugin.getEditor().isHolding(player) || plugin.getMenus().current(player).isPresent())
                .toList();
    }

    private void drawBlock(Pad pad, World world, List<Player> viewers) {

        Effect effect = pad.effects.block;
        Known known = areas.get(pad.id);

        if (known == null || known.positions() != pad.getPositions() || known.around() != effect.around
                || time - known.time() > AREA_TICKS) {
            known = new Known(Area.of(pad.getPositions(), world, effect.around), pad.getPositions(), effect.around, time);
            areas.put(pad.id, known);
        }

        draw(effect, new Location(world, 0, 0, 0), blockOf(pad, world), Shapes.block(effect, known.area(), time), time,
                viewers);
    }

    private void launch(Pad pad, World world) {

        Effect effect = pad.effects.launch.copy();

        if (effect.isNone()) {
            return;
        }

        BlockData block = blockOf(pad, world);
        Area area = Area.of(pad.getPositions(), world, effect.around);
        Location base = new Location(world, 0, 0, 0);
        int[] tick = {0};

        plugin.getScheduler().runAtLocationTimer(pad.getPositions().get(0).block(world).getLocation(), task -> {

            if (tick[0] >= Shapes.LAUNCH_TICKS) {
                task.cancel();
                return;
            }

            draw(effect, base, block, Shapes.launch(effect, area, tick[0]), tick[0]++ * 4L, null);
        }, 1, 1);
    }

    /**
     * Starts the particles of a launched player.
     *
     * @param player the player
     * @param pad the pad
     */
    public void launch(Player player, Pad pad) {
        launch(pad, player.getWorld());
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
                launch(pad, world);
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

    /** Draws particles for some players, or for everyone near them if the players are null. */
    static void draw(Effect effect, Location base, BlockData block, List<Shapes.Dot> dots, long step,
                     List<Player> viewers) {

        Particles.Entry entry = Particles.find(effect.particle);

        if (entry == null) {
            return;
        }

        for (int i = 0; i < dots.size(); i++) {

            Shapes.Dot dot = dots.get(i);
            Location location = base.clone().add(dot.offset()).add(0, LIFT, 0);
            Vector speed = dot.speed();
            Object data = entry.data(Colors.at(effect.color, step + i * 2L), block,
                    effect.shape.hasLines() ? LINE_SIZE : 1);

            // With a count of 0 the offsets are the speed.
            int count = speed == null ? 1 : 0;
            Vector offset = speed == null ? new Vector() : speed;

            base.getWorld().spawnParticle(entry.particle(), viewers, null,
                    location.getX(), location.getY(), location.getZ(), count,
                    offset.getX(), offset.getY(), offset.getZ(), speed == null ? 0 : 1, data, false);
        }
    }

}
