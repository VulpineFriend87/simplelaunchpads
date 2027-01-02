package top.vulpine.simpleLaunchPads.launch;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import top.vulpine.commons.log.LogAction;
import top.vulpine.commons.log.Logger;
import top.vulpine.simpleLaunchPads.SimpleLaunchPads;
import top.vulpine.simpleLaunchPads.pad.Pad;
import top.vulpine.simpleLaunchPads.util.PermissionChecker;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Launches players, and keeps them safe until they land.
 */
public class Launcher {

    /** How long a player cannot be launched again, in nanoseconds. */
    private static final long COOLDOWN = TimeUnit.MILLISECONDS.toNanos(500);

    /** How long the next movement of a player who lands on a pad is waited for, in ticks. */
    private static final int LANDING_TICKS = 2;

    /** How long after its end a path still has its own gravity, in ticks. */
    private static final int LATE_TICKS = 10;

    /** The slowest movement that has a direction, in blocks. */
    private static final double MOVING = 0.01;

    /** How far below the feet is the block that slows a player down. */
    private static final double GROUND_DEPTH = 0.5;

    private final SimpleLaunchPads plugin;

    /** When each player in the air was launched. */
    private final Map<UUID, Long> launched = new ConcurrentHashMap<>();

    private final Map<UUID, Movement> movements = new ConcurrentHashMap<>();

    /** The last path of each player in the air. */
    private final Map<UUID, Trajectory> pushed = new ConcurrentHashMap<>();

    /** The long launches whose landing is checked. */
    private final Map<UUID, Flight> flights = new ConcurrentHashMap<>();

    /**
     * The last movement of a player.
     *
     * @param heading where the player went, of length 1, or zero for a player who stood still
     * @param falling whether the player went down
     */
    private record Movement(Vector heading, boolean falling) {

        private static final Movement NONE = new Movement(new Vector(), false);

    }

    private enum Action implements LogAction {
        LAUNCH
    }

    public Launcher(SimpleLaunchPads plugin) {
        this.plugin = plugin;
    }

    /**
     * Remembers where a player is going.
     *
     * @param player the player
     * @param from where the movement started
     * @param to where it ended
     */
    public void move(Player player, Location from, Location to) {

        Vector heading = new Vector(to.getX() - from.getX(), 0, to.getZ() - from.getZ());
        double length = heading.length();

        movements.put(player.getUniqueId(), new Movement(
                length < MOVING ? new Vector() : heading.multiply(1 / length), to.getY() < from.getY()));

        plugin.getEffects().move(player, from, to);

        Flight flight = flights.get(player.getUniqueId());

        if (flight != null && flight.move(from, to)) {
            plugin.getScheduler().runAtEntityLater(player, () -> correct(player, flight), 1L);
        }
    }

    /**
     * Launches a player who stepped on a pad, if they can use it.
     *
     * @param player the player
     * @param pad the pad
     */
    public void step(Player player, Pad pad) {

        if (player.getGameMode() == GameMode.SPECTATOR || player.isFlying() || player.isInsideVehicle()) {
            return;
        }

        if (isCoolingDown(player) || plugin.getWand().isHeldBy(player)) {
            return;
        }

        if (pad.permission && !PermissionChecker.hasPermission(player, "pad", String.valueOf(pad.id))) {
            return;
        }

        launched.put(player.getUniqueId(), System.nanoTime());

        Movement contact = lastMovement(player);

        // A speed set while the server handles a movement is lost if the player touches the ground in it.
        plugin.getScheduler().runAtEntityLater(player, () -> await(player, pad, contact, LANDING_TICKS), 1L);
    }

    /** Players who land can jump again at once, and the server knows only with their next movement. */
    private void await(Player player, Pad pad, Movement contact, int ticks) {

        if (!contact.falling() || ticks == 0 || lastMovement(player) != contact) {
            launch(player, pad);
            return;
        }

        plugin.getScheduler().runAtEntityLater(player, () -> await(player, pad, contact, ticks - 1), 1L);
    }

    private void launch(Player player, Pad pad) {

        Location start = player.getLocation();

        if (!player.isOnline() || !start.getWorld().getName().equals(pad.world)) {
            return;
        }

        Vector heading = lastMovement(player).heading();
        Trajectory path = pad.launch(start, heading);
        Vector held = Trajectory.thrust(heading, player.isSprinting());
        double slipperiness = slipperiness(player, start);
        Trajectory trajectory = path.pushes(slipperiness) > 0 ? path.steered(held) : path;

        player.setFallDistance(0);
        Gravity.set(player, trajectory.getGravity());
        player.setVelocity(trajectory.push(slipperiness));

        int pushes = trajectory.pushes(slipperiness);

        flights.remove(player.getUniqueId());
        pushed.put(player.getUniqueId(), trajectory);

        for (int i = 1; i <= pushes; i++) {
            int tick = i;
            plugin.getScheduler().runAtEntityLater(player, () -> push(player, trajectory, tick), tick);
        }

        if (trajectory.getGravity() < Trajectory.GRAVITY) {
            // A player who missed the landing falls as usual.
            plugin.getScheduler().runAtEntityLater(player, () -> {
                if (pushed.get(player.getUniqueId()) == trajectory) {
                    Gravity.reset(player);
                }
            }, (long) trajectory.getTicks() + LATE_TICKS);
        }

        if (pushes > 0) {
            flights.put(player.getUniqueId(), new Flight(end(start, path), trajectory, held,
                    player.getVelocity().getY(), pushes));
        }

        plugin.getSound().launch(player, pad);
        plugin.getEffects().launch(player, pad);

        Logger.debug(Action.LAUNCH, player.getName() + " launched by pad " + pad.id + ".");
    }

    private static Vector end(Location start, Trajectory trajectory) {

        List<Vector> points = trajectory.points();

        return start.toVector().add(points.get(points.size() - 1));
    }

    /** Sets the speed of the path again, unless the player left it. */
    private void push(Player player, Trajectory trajectory, int tick) {
        if (pushed.get(player.getUniqueId()) == trajectory) {
            player.setVelocity(trajectory.glide(tick));
        }
    }

    private void correct(Player player, Flight flight) {

        if (flights.get(player.getUniqueId()) != flight) {
            return;
        }

        Vector speed = flight.correction();

        if (speed != null) {
            player.setVelocity(speed);
        }
    }

    private Movement lastMovement(Player player) {
        return movements.getOrDefault(player.getUniqueId(), Movement.NONE);
    }

    @SuppressWarnings("deprecation")
    private static double slipperiness(Player player, Location location) {
        return player.isOnGround()
                ? location.clone().subtract(0, GROUND_DEPTH, 0).getBlock().getType().getSlipperiness()
                : 1;
    }

    /**
     * Forgets a player who landed, a tick later: the fall damage comes after the movement.
     *
     * @param player the player
     */
    public void land(Player player) {

        UUID id = player.getUniqueId();
        Long time = launched.get(id);

        if (time != null && !isCoolingDown(player)) {
            plugin.getScheduler().runAtEntityLater(player, () -> {
                if (launched.remove(id, time)) {
                    stop(player);
                    plugin.getEffects().stop(player);
                }
            }, 1L);
        }
    }

    public void forget(Player player) {
        plugin.getEffects().stop(player);
        launched.remove(player.getUniqueId());
        movements.remove(player.getUniqueId());
        stop(player);
    }

    /**
     * Ends the push of a player who is somewhere else.
     *
     * @param player the player
     */
    public void stop(Player player) {
        Gravity.reset(player);
        pushed.remove(player.getUniqueId());
        flights.remove(player.getUniqueId());
    }

    /**
     * @param player the player
     * @return true from a launch to the landing
     */
    public boolean isLaunched(Player player) {
        return launched.containsKey(player.getUniqueId());
    }

    private boolean isCoolingDown(Player player) {

        Long time = launched.get(player.getUniqueId());

        return time != null && System.nanoTime() - time < COOLDOWN;
    }

}
