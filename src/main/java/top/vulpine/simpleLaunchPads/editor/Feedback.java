package top.vulpine.simpleLaunchPads.editor;

import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;
import top.vulpine.simpleLaunchPads.SimpleLaunchPads;
import top.vulpine.simpleLaunchPads.launch.Trajectory;

/**
 * The sounds of the wand: short ticks and taps, like the vibrations of a phone.
 */
public class Feedback {

    private static final String TICK = "block.note_block.hat";

    private static final String TAP = "ui.button.click";

    private static final float LOW = 1.5f;

    private static final float HIGH = 2;

    /** The distance with the highest pitch. */
    private static final double FAR = 30;

    private final SimpleLaunchPads plugin;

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
     */
    public void height(Player player, double height) {
        play(player, TICK, 0.5f, pitch(height / Trajectory.MAX_HEIGHT));
    }

    /**
     * @param player the player
     * @param distance the new distance
     */
    public void move(Player player, double distance) {
        play(player, TICK, 0.25f, pitch(distance / FAR));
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

    /** The pitch of a value from 0 to 1. */
    private static float pitch(double value) {
        return (float) (LOW + (HIGH - LOW) * Math.min(value, 1));
    }

    private void later(Player player, long ticks, String sound, float volume, float pitch) {
        plugin.getScheduler().runAtEntityLater(player, () -> play(player, sound, volume, pitch), ticks);
    }

    private void play(Player player, String sound, float volume, float pitch) {
        if (plugin.getConfiguration().wand.sounds) {
            player.playSound(player, sound, SoundCategory.PLAYERS, volume, pitch);
        }
    }

}
