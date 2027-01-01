package top.vulpine.simpleLaunchPads.sound;

import org.bukkit.Location;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import top.vulpine.simpleLaunchPads.SimpleLaunchPads;
import top.vulpine.simpleLaunchPads.pad.Pad;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Plays the sounds of the pads.
 */
public class LaunchSound implements Listener {

    public static final String DEFAULT = "default";

    public static final String NONE = "none";

    /** How far a sound with a volume of 1 is heard, in blocks. */
    private static final double RANGE = 16;

    /** The volume of a sound that is heard from far below. */
    private static final float FAR_VOLUME = 400;

    /** How far below the player a sound is at least, as a part of how far it is heard. */
    private static final double MIN_DEPTH = 0.06;

    private final SimpleLaunchPads plugin;

    /** The last sound each player listened to in a menu. */
    private final Map<UUID, String> previews = new ConcurrentHashMap<>();

    public LaunchSound(SimpleLaunchPads plugin) {
        this.plugin = plugin;
    }

    /**
     * @param pad the pad
     * @return the key of its sound, or null for none
     */
    public String of(Pad pad) {

        List<String> sounds = plugin.getConfiguration().launch.sounds;

        if (pad.sound.equals(DEFAULT)) {
            return sounds.isEmpty() ? null : sounds.get(0);
        }

        return pad.sound.equals(NONE) ? null : pad.sound;
    }

    /**
     * Plays the sound of a pad for a launched player and for the players around.
     *
     * @param player the launched player
     * @param pad the pad
     */
    public void launch(Player player, Pad pad) {

        String sound = of(pad);

        if (sound == null) {
            return;
        }

        playFor(player, sound, pad);

        for (Player other : player.getTrackedBy()) {
            other.playSound(player, sound, SoundCategory.PLAYERS, pad.volume, pad.pitch);
        }
    }

    /**
     * Plays a sound for a player in a menu, in place of the last one.
     *
     * @param player the player
     * @param sound the key of the sound, or null for none
     * @param pad the pad, for the volume and the pitch
     */
    public void preview(Player player, String sound, Pad pad) {

        stop(player);

        if (sound != null) {
            previews.put(player.getUniqueId(), sound);
            playFor(player, sound, pad);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        stop((Player) event.getPlayer());
    }

    private void stop(Player player) {

        String last = previews.remove(player.getUniqueId());

        if (last != null) {
            player.stopSound(last, SoundCategory.PLAYERS);
        }
    }

    /**
     * Plays a sound from far below, which a fast player hears in the middle wherever they look.
     * A sound next to them would jump from side to side.
     */
    private static void playFor(Player player, String sound, Pad pad) {

        double depth = RANGE * FAR_VOLUME * Math.max(1 - pad.volume, MIN_DEPTH);
        Location below = player.getLocation().subtract(0, depth, 0);

        player.playSound(below, sound, SoundCategory.PLAYERS, FAR_VOLUME, pad.pitch);
    }

}
