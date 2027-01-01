package top.vulpine.simpleLaunchPads.editor;

import com.tcoded.folialib.wrapper.task.WrappedTask;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import top.vulpine.commons.text.Colorize;
import top.vulpine.simpleLaunchPads.SimpleLaunchPads;
import top.vulpine.simpleLaunchPads.config.Config;
import top.vulpine.simpleLaunchPads.launch.Trajectory;
import top.vulpine.simpleLaunchPads.pad.Blocks;
import top.vulpine.simpleLaunchPads.pad.Direction;
import top.vulpine.simpleLaunchPads.pad.Pad;
import top.vulpine.simpleLaunchPads.pad.PadManager;
import top.vulpine.simpleLaunchPads.pad.Position;
import top.vulpine.simpleLaunchPads.pad.Surface;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Creates and aims pads for the players holding a wand.
 */
public class Editor {

    private static final long SWEEP_TICKS = 10;

    private static final long DRAW_TICKS = 2;

    /** How often the arcs of the pads nearby are drawn, in draws. */
    private static final int NEARBY_INTERVAL = 4;

    /** How often the outlines and the action bar are drawn, in draws. */
    private static final int OUTLINE_INTERVAL = 2;

    /** How often the ring of the pad in the editor is drawn, in draws. */
    private static final int RING_INTERVAL = 2;

    private static final double NEARBY_RADIUS = 96;

    private static final int NEARBY_LIMIT = 16;

    /** How far blocks are outlined, in blocks. */
    private static final double OUTLINE_RANGE = 96;

    /** How far from a pad a player can go while aiming it, in blocks. */
    private static final double AIM_RANGE = 3 * Trajectory.MAX_DISTANCE;

    private static final int REACH = 5;

    private static final String SEPARATOR = " <dark_gray>| ";

    /** The longest pause between two clicks of a button that is being held down. */
    private static final long HELD_CLICK = TimeUnit.MILLISECONDS.toNanos(350);

    /** How long after a right click a left click can be its own. */
    private static final long OWN_CLICK = TimeUnit.MILLISECONDS.toNanos(100);

    /** How long a notice stays above the hotbar. */
    private static final long NOTICE_TIME = TimeUnit.MILLISECONDS.toNanos(1500);

    /** How long after the last scroll the slot is sent again. */
    private static final long SCROLL_END = TimeUnit.MILLISECONDS.toNanos(250);

    private static final Color READY = Color.fromRGB(85, 255, 85);

    private static final Color BLOCKED = Color.fromRGB(255, 255, 85);

    private static final Color OUT_OF_REACH = Color.fromRGB(255, 85, 85);

    private static final Color FREE = Color.fromRGB(200, 200, 200);

    private final SimpleLaunchPads plugin;

    private final Map<UUID, WrappedTask> holders = new ConcurrentHashMap<>();

    private final Map<UUID, Selection> selections = new ConcurrentHashMap<>();

    private final Map<UUID, Aim> aims = new ConcurrentHashMap<>();

    /** The last notice of each player. */
    private final Map<UUID, Notice> notices = new ConcurrentHashMap<>();

    private final Map<UUID, Change> changes = new ConcurrentHashMap<>();

    /** The pad each player is looking at. */
    private final Map<UUID, Pad> looks = new ConcurrentHashMap<>();

    /** The rings of the free directions each player sees, by pad. */
    private final Map<UUID, Map<Pad, LandingRing>> rings = new ConcurrentHashMap<>();

    /** When each player last scrolled. */
    private final Map<UUID, Long> scrolls = new ConcurrentHashMap<>();

    private final Map<UUID, Long> clicks = new ConcurrentHashMap<>();

    /**
     * A pad whose blocks a player is changing, with what it had before.
     */
    private record Change(Pad pad, List<Position> positions, Pad.Target target, double distance) {
    }

    private record Notice(String text, long time) {
    }

    public Editor(SimpleLaunchPads plugin) {
        this.plugin = plugin;
        plugin.getScheduler().runTimer(this::findHolders, SWEEP_TICKS, SWEEP_TICKS);
    }

    private void findHolders() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!holders.containsKey(player.getUniqueId())) {
                plugin.getScheduler().runAtEntity(player, task -> watch(player));
            }
        }
    }

    private void watch(Player player) {

        if (!plugin.getWand().isHeldBy(player) || holders.containsKey(player.getUniqueId())) {
            return;
        }

        long[] ticks = {0};
        WrappedTask task = plugin.getScheduler().runAtEntityTimer(player, () -> tick(player, ticks[0]++), 1, 1);

        if (task != null) {
            holders.put(player.getUniqueId(), task);
        }
    }

    private void tick(Player player, long tick) {

        Selection selection = selections.get(player.getUniqueId());

        if (selection != null && player.isHandRaised()) {
            selection.setExact();
            paint(player, selection);
        }

        if (tick % DRAW_TICKS == 0) {
            draw(player, tick / DRAW_TICKS);
        }
    }

    private void paint(Player player, Selection selection) {

        selection.follow(player);

        if (selection.paint()) {
            plugin.getFeedback().select(player);
        }
    }

    /**
     * @param player the player
     * @return true if the player has the wand in hand
     */
    public boolean isHolding(Player player) {
        return holders.containsKey(player.getUniqueId());
    }

    public boolean isSelecting(Player player) {
        return selections.containsKey(player.getUniqueId());
    }

    /**
     * Ends the selection of a player whose item was in use.
     *
     * @param player the player
     */
    public void release(Player player) {

        Selection selection = selections.get(player.getUniqueId());

        if (selection != null && selection.isExact()) {
            paint(player, selection);
            clicks.remove(player.getUniqueId());
            finishSelection(player, selection);
        }
    }

    /**
     * Cancels the selection of a player who starts sneaking. The client sends no left clicks while an item is in use.
     *
     * @param player the player
     */
    public void sneak(Player player) {
        if (selections.containsKey(player.getUniqueId())) {
            // The rest of the hold would start a new selection.
            clicks.put(player.getUniqueId(), System.nanoTime());
            cancel(player);
        }
    }

    private void draw(Player player, long draw) {

        if (!player.isOnline() || !plugin.getWand().isHeldBy(player)) {
            stop(player);
            return;
        }

        holdWand(player);

        // A menu shows the particles of the pad.
        if (plugin.getMenus().current(player).isPresent()) {
            return;
        }

        Selection selection = selections.get(player.getUniqueId());
        Aim aim = aims.get(player.getUniqueId());
        Pad changing = changing(player);

        if (selection != null) {
            drawSelection(player, selection, changing, draw);
        } else if (aim != null) {
            drawAim(player, aim, draw);
        } else if (changing != null) {
            drawBlocks(player, changing, draw);
        } else {
            drawIdle(player, draw);
        }
    }

    private Pad changing(Player player) {

        Change change = changes.get(player.getUniqueId());

        return change == null ? null : change.pad();
    }

    /** A client that scrolls fast can stay on another slot, so it is sent the slot again when it stops. */
    private void holdWand(Player player) {

        Long time = scrolls.get(player.getUniqueId());

        if (time != null && System.nanoTime() - time >= SCROLL_END) {
            scrolls.remove(player.getUniqueId(), time);
            player.getInventory().setHeldItemSlot(player.getInventory().getHeldItemSlot());
        }
    }

    private void drawSelection(Player player, Selection selection, Pad changing, long draw) {

        List<Position> positions = selection.getPositions();
        long now = System.nanoTime();

        if (selection.isExact()) {

            if (!player.isHandRaised()) {
                finishSelection(player, selection);
                return;
            }
        } else if (now - clicks.getOrDefault(player.getUniqueId(), now) >= HELD_CLICK) {

            // The client sends clicks while the button is down, and nothing when it is released.
            // A late click of the same hold would place the target.
            clicks.put(player.getUniqueId(), now);

            finishSelection(player, selection);
            return;
        }

        selection.follow(player);

        Config.Messages messages = plugin.getConfiguration().messages;
        List<Position> all = new ArrayList<>(positions);

        if (changing != null) {
            all.addAll(changing.getPositions());
        }

        outline(player, all, READY, draw);

        if (changing == null) {
            player.sendActionBar(Colorize.color(messages.selecting.replace("%blocks%", String.valueOf(all.size()))));
        } else {
            showBlocks(player, changing, all.size());
        }
    }

    /** Opens the editor for a new pad, or adds the blocks to the pad being changed. */
    private void finishSelection(Player player, Selection selection) {

        Pad changing = changing(player);

        selections.remove(player.getUniqueId());

        if (changing == null) {

            Pad pad = Pad.at(selection.getPositions());
            pad.effects = plugin.getStyles().ofNewPads(plugin.getConfiguration().defaultStyle);

            startAim(player, pad);

        } else if (plugin.getPads().exists(changing)) {
            plugin.getPads().addBlocks(changing, selection.getPositions());
            plugin.getFeedback().add(player);
        }
    }

    private boolean place(Player player, Aim aim) {

        aim.follow(player);

        if (aim.isHeld() && !aim.place()) {
            plugin.getFeedback().refuse(player);
            return false;
        }

        return true;
    }

    private void drawAim(Player player, Aim aim, long draw) {

        Pad pad = aim.getPad();

        if (isDeleted(pad)) {
            finish(player);
            return;
        }

        if (isFar(player, pad.nearest(player.getLocation()), AIM_RANGE)) {
            finish(player);
            refuse(player, plugin.getConfiguration().messages.padTooFar);
            return;
        }

        boolean moved = aim.follow(player);
        boolean reachable = aim.getTrajectory().isReachable();

        if (moved) {
            plugin.getFeedback().move(player, aim.getDistance(), reachable);
        }

        Config.Messages messages = plugin.getConfiguration().messages;
        boolean free = aim.getDirection() == Direction.MOVEMENT;
        Color color = READY;
        String status = messages.statusDistance;

        if (!reachable) {
            color = OUT_OF_REACH;
            status = outOfReach(aim);
        } else if (aim.isBlocked()) {
            color = BLOCKED;
            status = messages.statusBlocked;
        }

        String notice = noticeOf(player);

        if (reachable && notice != null) {
            status = notice;
        }

        if (free) {

            LandingRing ring = ring(player, pad);

            boolean changed = ring.update(aim.getStart(), aim.getDistance(), aim.getHeight());

            if (changed || draw % RING_INTERVAL == 0) {
                ring.draw(player, color, ArcRenderer.FINE, draw * DRAW_TICKS);
            }

        } else {
            ArcRenderer.arc(player, aim.getStart(), aim.getTrajectory().points(), aim.getLanding(), color,
                    reachable && !moved ? ArcRenderer.FINE : ArcRenderer.COARSE, draw * DRAW_TICKS);
        }

        outline(player, pad.getPositions(), color, draw);

        player.sendActionBar(Colorize.color((free ? messages.editingFree : messages.editingTarget)
                .replace("%status%", status)
                .replace("%action%", aim.isHeld() ? messages.actionPlace : messages.actionMove)
                .replace("%distance%", String.format(Locale.ROOT, free ? "%.0f" : "%.1f", aim.getDistance()))
                .replace("%height%", String.format(Locale.ROOT, "%.0f", aim.getHeight()))));
    }

    private boolean isDeleted(Pad pad) {
        return pad.id != 0 && !plugin.getPads().exists(pad);
    }

    private void drawBlocks(Player player, Pad pad, long draw) {

        if (isDeleted(pad) || isFar(player, pad.nearest(player.getLocation()), OUTLINE_RANGE)) {
            finish(player);
            return;
        }

        outline(player, pad.getPositions(), PadColor.of(pad), draw);

        Block looking = player.getTargetBlockExact(REACH);

        if (looking != null && !pad.getPositions().contains(Position.of(looking))) {
            outline(player, List.of(Position.of(looking)), canAdd(pad, Position.of(looking)) ? READY : OUT_OF_REACH, draw);
        }

        showBlocks(player, pad, pad.getPositions().size());
    }

    private void showBlocks(Player player, Pad pad, int blocks) {

        Config.Messages messages = plugin.getConfiguration().messages;
        String notice = noticeOf(player);

        player.sendActionBar(Colorize.color(messages.changingBlocks
                .replace("%status%", notice == null ? messages.statusBlocks : notice)
                .replace("%color%", PadColor.tag(pad))
                .replace("%pad%", String.valueOf(pad.id))
                .replace("%blocks%", String.valueOf(blocks))));
    }

    private boolean canAdd(Pad pad, Position position) {
        return plugin.getPads().at(position) == null
                && position.sides().stream().anyMatch(pad.getPositions()::contains);
    }

    private void drawIdle(Player player, long draw) {

        Block block = player.getTargetBlockExact(REACH);
        Pad looking = block == null ? null : plugin.getPads().at(block);

        if (looking == null) {
            looks.remove(player.getUniqueId());
        } else if (looks.put(player.getUniqueId(), looking) != looking) {
            plugin.getFeedback().look(player);
        }

        if (draw % NEARBY_INTERVAL == 0) {

            boolean ready = true;

            // Finding the landings is slow, so it happens for one new pad at a time.
            for (Pad pad : plugin.getPads().near(player.getLocation(), NEARBY_RADIUS, NEARBY_LIMIT)) {

                Location middle = pad.middle(player.getWorld());

                if (!middle.isChunkLoaded() || !Bukkit.isOwnedByCurrentRegion(middle)) {
                    continue;
                }

                ready &= !drawPad(player, pad, pad == looking, ready, draw);
            }
        }

        if (block == null) {
            hint(player, null);
            return;
        }

        Config.Messages messages = plugin.getConfiguration().messages;

        if (looking == null) {
            outline(player, List.of(Position.of(block)), FREE, draw);
            hint(player, messages.lookingAtBlock);
            return;
        }

        outline(player, looking.getPositions(), PadColor.of(looking), draw);
        hint(player, messages.lookingAtPad
                .replace("%color%", PadColor.tag(looking))
                .replace("%pad%", String.valueOf(looking.id)));
    }

    /** Shows the last notice and what the wand does, which can be null. */
    private void hint(Player player, String text) {

        String notice = noticeOf(player);

        if (notice != null) {
            text = text == null ? notice : notice + SEPARATOR + text;
        }

        if (text != null) {
            player.sendActionBar(Colorize.color(text));
        }
    }

    /** Shows a notice at the start of the action bar. */
    private void notify(Player player, String text) {

        notices.put(player.getUniqueId(), new Notice(text, System.nanoTime()));

        // The action bar is only drawn with the wand in hand.
        if (!plugin.getWand().isHeldBy(player)) {
            player.sendActionBar(Colorize.color(text));
        }
    }

    private String noticeOf(Player player) {

        Notice notice = notices.get(player.getUniqueId());

        return notice == null || System.nanoTime() - notice.time() >= NOTICE_TIME ? null : notice.text();
    }

    /** Returns true if the landings of the pad were found again. */
    private boolean drawPad(Player player, Pad pad, boolean looking, boolean canUpdate, long draw) {

        Location start = pad.center(player.getWorld());
        double spacing = looking ? ArcRenderer.FINE : ArcRenderer.COARSE;
        Color color = PadColor.of(pad);
        boolean updated = false;

        if (pad.direction == Direction.TARGET) {

            Trajectory trajectory = pad.launch(start, new Vector());

            ArcRenderer.arc(player, start, trajectory.points(), pad.target.in(player.getWorld()),
                    trajectory.isReachable() ? color : OUT_OF_REACH, spacing, draw * DRAW_TICKS);

        } else if (canUpdate || ring(player, pad).isReady()) {

            LandingRing ring = ring(player, pad);

            updated = canUpdate && ring.update(start, pad.distance, pad.height);
            ring.draw(player, color, spacing, draw * DRAW_TICKS);
        }

        if (!looking) {
            outline(player, pad.getPositions(), color, draw);
        }

        return updated;
    }

    private LandingRing ring(Player player, Pad pad) {
        return rings.computeIfAbsent(player.getUniqueId(), id -> new IdentityHashMap<>())
                .computeIfAbsent(pad, key -> new LandingRing());
    }

    private void outline(Player player, List<Position> positions, Color color, long draw) {

        if (draw % OUTLINE_INTERVAL != 0) {
            return;
        }

        List<Position> near = positions.stream().filter(position -> !isFar(player, position, OUTLINE_RANGE)).toList();

        ArcRenderer.outline(player, Outline.of(near,
                position -> Surface.of(position.block(player.getWorld())).getY()), color, draw * DRAW_TICKS);
    }

    private static boolean isFar(Player player, Position position, double range) {
        return position.distanceSquared(player.getLocation()) > range * range;
    }

    /**
     * Handles a right click with the wand.
     *
     * @param player the player
     * @param block the clicked block, or null for a click in the air
     */
    public void use(Player player, Block block) {

        boolean held = isHeldDown(player);
        Selection selection = selections.get(player.getUniqueId());

        if (selection != null) {

            paint(player, selection);
            return;
        }

        if (held) {
            return;
        }

        Aim aim = aims.get(player.getUniqueId());

        if (aim != null) {
            if (!aim.isHeld()) {
                aim.pickUp();
                plugin.getFeedback().pickUp(player);
            } else if (place(player, aim)) {
                plugin.getFeedback().place(player);
            }
            return;
        }

        if (block == null) {
            return;
        }

        Pad changing = changing(player);
        Pad pad = plugin.getPads().at(block);

        if (changing != null) {
            change(player, changing, block, pad);
        } else if (pad != null) {
            plugin.getMenus().open(player, plugin.getPadMenu(), pad);
            plugin.getFeedback().start(player);
        } else {
            selections.put(player.getUniqueId(), new Selection(plugin.getPads(), block, List.of()));
            plugin.getFeedback().select(player);
        }
    }

    /**
     * Opens the editor of a pad.
     *
     * @param player the player
     * @param pad the pad
     */
    public void edit(Player player, Pad pad) {
        if (canEdit(player, pad)) {
            startAim(player, pad);
        }
    }

    private void startAim(Player player, Pad pad) {
        notices.remove(player.getUniqueId());
        aims.put(player.getUniqueId(), new Aim(pad, player.getWorld()));
        plugin.getFeedback().start(player);
    }

    /**
     * Starts adding blocks to a pad and removing them.
     *
     * @param player the player
     * @param pad the pad
     */
    public void changeBlocks(Player player, Pad pad) {
        if (canEdit(player, pad)) {
            notices.remove(player.getUniqueId());
            changes.put(player.getUniqueId(), new Change(pad, pad.getPositions(), pad.target, pad.distance));
            plugin.getFeedback().start(player);
        }
    }

    private boolean canEdit(Player player, Pad pad) {

        Config.Messages messages = plugin.getConfiguration().messages;
        boolean holding = plugin.getWand().isHeldBy(player);

        if (holding && !isFar(player, pad.nearest(player.getLocation()), OUTLINE_RANGE)) {
            return true;
        }

        refuse(player, holding ? messages.padTooFar : messages.wandNeeded);

        return false;
    }

    private void change(Player player, Pad pad, Block block, Pad owner) {

        Config.Messages messages = plugin.getConfiguration().messages;
        PadManager pads = plugin.getPads();
        Position position = Position.of(block);

        if (owner == pad) {

            List<Position> left = pad.getPositions().stream().filter(other -> !other.equals(position)).toList();

            if (left.isEmpty()) {
                refuse(player, messages.lastBlock);
            } else if (Blocks.group(left.get(0), left).size() != left.size()) {
                refuse(player, messages.splitBlocks);
            } else {
                pads.removeBlock(pad, position);
                plugin.getFeedback().remove(player);
            }

        } else if (canAdd(pad, position)) {
            selections.put(player.getUniqueId(), new Selection(pads, block, pad.getPositions()));
            plugin.getFeedback().select(player);
        } else {
            refuse(player, owner == null ? messages.notAdjacent : messages.otherPad);
        }
    }

    /** Says why a landing is out of reach. */
    private String outOfReach(Aim aim) {

        Config.Messages messages = plugin.getConfiguration().messages;

        return aim.getDistance() <= Trajectory.MAX_DISTANCE
                ? messages.statusTooHigh
                : messages.statusOutOfReach.replace("%max%", String.format(Locale.ROOT, "%.0f", Trajectory.MAX_DISTANCE));
    }

    private void refuse(Player player, String text) {
        notify(player, text);
        plugin.getFeedback().refuse(player);
    }

    private boolean isHeldDown(Player player) {

        long now = System.nanoTime();
        Long last = clicks.put(player.getUniqueId(), now);

        return last != null && now - last < HELD_CLICK;
    }

    /**
     * Leaves the editor or the blocks of a pad, and keeps the changes.
     *
     * @param player the player
     */
    public void finish(Player player) {

        Aim aim = aims.get(player.getUniqueId());

        if (aim != null && !isDeleted(aim.getPad()) && aim.putBack()) {
            aims.remove(player.getUniqueId());
            save(player, aim);
            return;
        }

        Change change = changes.remove(player.getUniqueId());

        if (change != null) {

            selections.remove(player.getUniqueId());
            player.sendActionBar(Colorize.color(""));

            if (!isDeleted(change.pad()) && !change.positions().equals(change.pad().getPositions())) {
                player.sendMessage(Colorize.color(plugin.getConfiguration().messages.padUpdated
                        .replace("%pad%", String.valueOf(change.pad().id))));
            }

            plugin.getFeedback().save(player);
            return;
        }

        cancel(player);
    }

    /**
     * Saves the pads in the editor and closes it for everyone.
     */
    public void finishAll() {

        for (Aim aim : aims.values()) {

            Pad pad = aim.getPad();

            if (!isDeleted(pad) && (pad.id != 0 || !isTaken(pad)) && aim.putBack() && aim.apply()) {
                plugin.getPads().save(pad);
            }
        }

        aims.clear();
        changes.clear();
        selections.clear();
    }

    private boolean isTaken(Pad pad) {
        return pad.getPositions().stream().anyMatch(position -> plugin.getPads().at(position) != null);
    }

    private void save(Player player, Aim aim) {

        Config.Messages messages = plugin.getConfiguration().messages;
        PadManager pads = plugin.getPads();
        Pad pad = aim.getPad();
        boolean created = pad.id == 0;

        if (created && isTaken(pad)) {
            refuse(player, messages.otherPad);
            return;
        }

        player.sendActionBar(Colorize.color(""));

        if (aim.apply()) {
            pads.save(pad);
            player.sendMessage(Colorize.color((created ? messages.padCreated : messages.padUpdated)
                    .replace("%pad%", String.valueOf(pad.id))));
        }

        plugin.getFeedback().save(player);
    }

    /**
     * Handles a left click with the wand.
     *
     * @param player the player
     */
    public void leftClick(Player player) {

        Long last = clicks.get(player.getUniqueId());

        Selection selection = selections.get(player.getUniqueId());

        // Some right clicks are followed by a left click of their own.
        boolean own = selection == null
                ? last != null && System.nanoTime() - last < OWN_CLICK
                : selection.isNew();

        if (own) {
            return;
        }

        if (selection != null) {
            // The rest of the hold would start a new selection.
            clicks.put(player.getUniqueId(), System.nanoTime());
        }

        if (player.isSneaking()) {
            cancel(player);
            return;
        }

        if (selection != null) {
            finishSelection(player, selection);
        }

        Aim aim = aims.get(player.getUniqueId());

        if (selection == null && aim != null && !place(player, aim)) {
            return;
        }

        if (selection == null || changes.containsKey(player.getUniqueId())) {
            finish(player);
        }
    }

    /**
     * Changes the height of the arc being aimed.
     *
     * @param player the player
     * @param blocks blocks to add, negative to remove them
     * @return false if the player is not aiming
     */
    public boolean scroll(Player player, int blocks) {

        Aim aim = aims.get(player.getUniqueId());

        if (aim == null && !selections.containsKey(player.getUniqueId())) {
            return false;
        }

        scrolls.put(player.getUniqueId(), System.nanoTime());

        if (aim == null) {
            return true;
        }

        if (aim.raise(blocks)) {
            notices.remove(player.getUniqueId());
            plugin.getFeedback().height(player, aim.getHeight(), aim.getTrajectory().isReachable());
        } else {
            Config.Messages messages = plugin.getConfiguration().messages;
            refuse(player, blocks < 0 ? messages.lowestHeight : messages.highestHeight);
        }

        return true;
    }

    /**
     * Changes between a free direction and a fixed target.
     *
     * @param player the player
     * @return false if the player is not aiming
     */
    public boolean switchDirection(Player player) {

        Aim aim = aims.get(player.getUniqueId());

        if (aim == null) {
            return false;
        }

        aim.switchDirection();
        plugin.getFeedback().switchDirection(player);

        return true;
    }

    /**
     * Stops selecting, aiming or changing blocks, and leaves the pad as it was.
     *
     * @param player the player
     */
    public void cancel(Player player) {

        boolean selecting = selections.remove(player.getUniqueId()) != null;
        boolean aiming = aims.remove(player.getUniqueId()) != null;
        Change change = changes.remove(player.getUniqueId());

        if (change != null && !isDeleted(change.pad())
                && !change.positions().equals(change.pad().getPositions())) {
            plugin.getPads().restore(change.pad(), change.positions(), change.target(), change.distance());
        }

        if (selecting || aiming || change != null) {
            notify(player, plugin.getConfiguration().messages.aimCancelled);
            plugin.getFeedback().cancel(player);
        }
    }

    /**
     * Forgets a player who put the wand away.
     *
     * @param player the player
     */
    public void stop(Player player) {

        finish(player);
        clicks.remove(player.getUniqueId());
        looks.remove(player.getUniqueId());
        notices.remove(player.getUniqueId());
        rings.remove(player.getUniqueId());
        scrolls.remove(player.getUniqueId());

        WrappedTask task = holders.remove(player.getUniqueId());

        if (task != null) {
            task.cancel();
        }
    }

}
