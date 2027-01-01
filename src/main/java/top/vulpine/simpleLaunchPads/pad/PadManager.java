package top.vulpine.simpleLaunchPads.pad;

import eu.okaeri.configs.ConfigManager;
import eu.okaeri.configs.yaml.bukkit.YamlBukkitConfigurer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.util.Vector;
import top.vulpine.commons.log.LogAction;
import top.vulpine.commons.log.Logger;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * The pads of the server, kept in {@code pads.yml}.
 */
public class PadManager {

    private final File file;

    private PadsFile pads;

    private volatile ConcurrentSkipListMap<Integer, Pad> byId = new ConcurrentSkipListMap<>();

    private volatile Map<Position, Pad> byPosition = Map.of();

    private enum Action implements LogAction {
        PADS
    }

    public PadManager(File file) {
        this.file = file;
    }

    /**
     * Reads the pads from disk.
     *
     * @return false if the file could not be read
     */
    public synchronized boolean load() {

        try {

            PadsFile loaded = ConfigManager.create(PadsFile.class, (it) -> {
                it.withConfigurer(new YamlBukkitConfigurer());
                it.withBindFile(file);
                it.saveDefaults();
                it.load(true);
            });

            ConcurrentSkipListMap<Integer, Pad> ids = new ConcurrentSkipListMap<>();
            Map<Position, Pad> positions = new ConcurrentHashMap<>();

            loaded.pads.forEach((id, pad) -> {

                pad.id = Integer.parseInt(id);

                if (pad.getPositions().isEmpty()) {
                    Logger.warn(Action.PADS, "Pad " + id + " has no blocks, skipping it.");
                    return;
                }

                ids.put(pad.id, pad);
                pad.getPositions().forEach(position -> positions.put(position, pad));
            });

            this.pads = loaded;
            this.byId = ids;
            this.byPosition = positions;

        } catch (Exception e) {
            Logger.error(Action.PADS, "Failed to load pads: " + e.getMessage());
            e.printStackTrace();
            return false;
        }

        Logger.debug(Action.PADS, "Loaded " + byId.size() + " pads.");

        return true;
    }

    public boolean isEmpty() {
        return byPosition.isEmpty();
    }

    /**
     * @param block the block to look at
     * @return its pad, or null
     */
    public Pad at(Block block) {
        return at(Position.of(block));
    }

    public Pad at(Position position) {
        return byPosition.get(position);
    }

    /**
     * @param pad the pad
     * @return true if the pad was not deleted
     */
    public boolean exists(Pad pad) {
        return byId.get(pad.id) == pad;
    }

    /**
     * @return every pad, by id
     */
    public List<Pad> all() {
        return List.copyOf(byId.values());
    }

    /**
     * @param location where to look around
     * @param radius the distance in blocks
     * @param limit how many pads at most
     * @return the nearest pads, closest first
     */
    public List<Pad> near(Location location, double radius, int limit) {

        record Near(Pad pad, double distance) {
        }

        return byId.values().stream()
                .map(pad -> new Near(pad, pad.nearest(location).distanceSquared(location)))
                .filter(near -> near.distance() <= radius * radius)
                .sorted(Comparator.comparingDouble(Near::distance))
                .limit(limit)
                .map(Near::pad)
                .toList();
    }

    /**
     * Saves a pad, giving it an id if it is new.
     *
     * @param pad the pad
     */
    public synchronized void save(Pad pad) {

        if (pad.id == 0) {
            pad.id = byId.isEmpty() ? 1 : byId.lastKey() + 1;
        }

        pads.pads.put(String.valueOf(pad.id), pad);
        byId.put(pad.id, pad);
        pad.getPositions().forEach(position -> byPosition.put(position, pad));
        pads.save();

        Logger.debug(Action.PADS, "Saved pad " + pad.id + ".");
    }

    /**
     * Saves the settings of a pad, if it was not deleted.
     *
     * @param pad the pad
     */
    public synchronized void update(Pad pad) {
        if (exists(pad)) {
            save(pad);
        }
    }

    /**
     * Adds blocks to a pad, without the ones that belong to another.
     *
     * @param pad the pad
     * @param added the blocks
     */
    public synchronized void addBlocks(Pad pad, List<Position> added) {

        List<Position> positions = new ArrayList<>(pad.getPositions());
        added.stream().filter(position -> at(position) == null).forEach(positions::add);

        move(pad, positions);
        save(pad);
    }

    /**
     * Removes a block from a pad.
     *
     * @param pad the pad
     * @param position the block
     * @return false if it is the last one
     */
    public synchronized boolean removeBlock(Pad pad, Position position) {

        List<Position> positions = new ArrayList<>(pad.getPositions());
        positions.remove(position);

        if (positions.isEmpty()) {
            return false;
        }

        move(pad, positions);
        byPosition.remove(position, pad);
        save(pad);

        return true;
    }

    /**
     * Puts back the blocks of a pad, without the ones that now belong to another.
     *
     * @param pad the pad
     * @param before the blocks it had
     * @param target the target it had
     * @param distance the distance it had
     */
    public synchronized void restore(Pad pad, List<Position> before, Pad.Target target, double distance) {

        List<Position> positions = before.stream()
                .filter(position -> at(position) == null || at(position) == pad)
                .toList();

        if (positions.isEmpty()) {
            return;
        }

        pad.getPositions().forEach(position -> byPosition.remove(position, pad));
        pad.setPositions(positions);
        pad.target = target;
        pad.distance = distance;

        save(pad);
    }

    /** Changes the blocks of a pad. A target on the pad itself moves with its center. */
    private static void move(Pad pad, List<Position> positions) {

        World world = Bukkit.getWorld(pad.world);

        if (world == null || pad.direction != Direction.TARGET) {
            pad.setPositions(positions);
            return;
        }

        Vector target = new Vector(pad.target.x, pad.target.y, pad.target.z);
        boolean onPad = target.distanceSquared(pad.center(world).toVector()) < 1e-4;

        pad.setPositions(positions);

        Vector center = pad.center(world).toVector();
        Vector landing = onPad ? center : target;

        pad.aim(landing, Math.hypot(landing.getX() - center.getX(), landing.getZ() - center.getZ()), pad.height);
    }

    public synchronized void delete(Pad pad) {

        pads.pads.remove(String.valueOf(pad.id));
        byId.remove(pad.id);
        pad.getPositions().forEach(position -> byPosition.remove(position, pad));
        pads.save();

        Logger.debug(Action.PADS, "Deleted pad " + pad.id + ".");
    }

}
