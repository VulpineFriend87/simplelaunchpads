package top.vulpine.simpleLaunchPads.editor;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import top.vulpine.menus.Menus;
import top.vulpine.simpleLaunchPads.SimpleLaunchPads;
import top.vulpine.simpleLaunchPads.launch.Trajectory;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * The sounds of the wand: short ticks and taps, like the vibrations of a phone.
 */
public class Feedback implements Listener {

    private static final String TICK = "block.note_block.hat";

    private static final String TAP = "ui.button.click";

    private static final float LOW = 1.5f;

    private static final float HIGH = 2;

    /** The pitch of the ticks while the landing is out of reach. */
    private static final float DULL = 0.7f;

    /** The distance with the highest pitch. */
    private static final double FAR = 30;

    /** How long a click in a menu that made its own sound has no other, in nanoseconds. */
    private static final long SAME_CLICK = TimeUnit.MILLISECONDS.toNanos(20);

    private final SimpleLaunchPads plugin;

    /** When each player last heard something. */
    private final Map<UUID, Long> played = new ConcurrentHashMap<>();

    public Feedback(SimpleLaunchPads plugin) {
        this.plugin = plugin;
    }

    public void look(Player player) {
        play(player, TICK, 0.15f, HIGH);
    }

    public void start(Player player) {
        play(player, TAP, 0.2f, HIGH);
    }

    /**
     * @param player the player
     * @param height the new height
     * @param reachable whether the landing is in reach
     */
    public void height(Player player, double height, boolean reachable) {
        play(player, TICK, 0.5f, reachable ? pitch(height / Trajectory.MAX_HEIGHT) : DULL);
    }

    /**
     * @param player the player
     * @param distance the new distance
     * @param reachable whether the landing is in reach
     */
    public void move(Player player, double distance, boolean reachable) {
        play(player, TICK, 0.25f, reachable ? pitch(distance / FAR) : DULL);
    }

    public void select(Player player) {
        play(player, TICK, 0.5f, HIGH);
    }

    public void pickUp(Player player) {
        play(player, TAP, 0.2f, 1.6f);
    }

    public void place(Player player) {
        play(player, TAP, 0.35f, HIGH);
    }

    public void add(Player player) {
        play(player, TAP, 0.35f, HIGH);
    }

    public void remove(Player player) {
        play(player, TAP, 0.3f, 1.3f);
    }

    public void switchDirection(Player player) {
        play(player, TICK, 0.5f, LOW);
        later(player, 1, TICK, 0.5f, HIGH);
    }

    public void save(Player player) {
        play(player, TAP, 0.25f, 1.6f);
        later(player, 2, TAP, 0.4f, HIGH);
    }

    public void cancel(Player player) {
        play(player, TAP, 0.3f, 1);
    }

    public void refuse(Player player) {
        play(player, TAP, 0.35f, 0.7f);
        later(player, 2, TAP, 0.35f, 0.7f);
    }

    public void delete(Player player) {
        play(player, TAP, 0.4f, 1);
        later(player, 2, TAP, 0.4f, 0.6f);
    }

    /**
     * Plays a tick for a value changed in a menu, higher for higher values.
     *
     * @param player the player
     * @param value the new value
     * @param min the lowest value
     * @param max the highest value
     * @param down whether the player lowered it
     */
    public void value(Player player, double value, double min, double max, boolean down) {
        if (value == (down ? min : max)) {
            play(player, TAP, 0.3f, 1);
        } else {
            play(player, TICK, 0.5f, pitch((value - min) / (max - min)));
        }
    }

    /**
     * Leaves the current click without a sound.
     *
     * @param player the player
     */
    public void mute(Player player) {
        played.put(player.getUniqueId(), System.nanoTime());
    }

    /** Runs after the buttons, which can close the menu. */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onMenuClick(InventoryClickEvent event) {

        InventoryHolder holder = event.getInventory().getHolder(false);
        ItemStack item = event.getCurrentItem();

        if (holder == null || !holder.getClass().getPackageName().equals(Menus.class.getPackageName())
                || event.getRawSlot() >= event.getInventory().getSize() || isFiller(item)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();
        Long last = played.get(player.getUniqueId());

        if (last == null || System.nanoTime() - last > SAME_CLICK) {
            play(player, TAP, 0.2f, HIGH);
        }
    }

    private static boolean isFiller(ItemStack item) {

        Component name = item == null || !item.hasItemMeta() ? null : item.getItemMeta().displayName();

        return name == null || PlainTextComponentSerializer.plainText().serialize(name).isBlank();
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        played.remove(event.getPlayer().getUniqueId());
    }

    /** The pitch of a value from 0 to 1. */
    private static float pitch(double value) {
        return (float) (LOW + (HIGH - LOW) * Math.min(value, 1));
    }

    private void later(Player player, long ticks, String sound, float volume, float pitch) {
        plugin.getScheduler().runAtEntityLater(player, () -> play(player, sound, volume, pitch), ticks);
    }

    private void play(Player player, String sound, float volume, float pitch) {

        mute(player);

        if (plugin.getConfiguration().wand.sounds) {
            player.playSound(player, sound, SoundCategory.PLAYERS, volume, pitch);
        }
    }

}
