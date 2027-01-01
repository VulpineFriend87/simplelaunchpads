package top.vulpine.simpleLaunchPads.menu;

import top.vulpine.menus.item.Placeholders;
import top.vulpine.simpleLaunchPads.SimpleLaunchPads;
import top.vulpine.simpleLaunchPads.pad.Pad;
import top.vulpine.simpleLaunchPads.sound.LaunchSound;
import top.vulpine.simpleLaunchPads.sound.Sounds;
import top.vulpine.simpleLaunchPads.util.Names;

import java.util.Locale;

/**
 * The placeholders the menus of a pad share.
 */
final class PadPlaceholders {

    private PadPlaceholders() {
    }

    static void sound(SimpleLaunchPads plugin, Placeholders placeholders, Pad pad) {

        boolean fixed = pad.sound.equals(LaunchSound.DEFAULT) || pad.sound.equals(LaunchSound.NONE);

        placeholders
                .set("pad", pad.id)
                .set("sound", fixed ? Names.of(pad.sound) : Sounds.nameOf(pad.sound))
                .set("volume", String.format(Locale.ROOT, "%.1f", pad.volume))
                .set("pitch", String.format(Locale.ROOT, "%.1f", pad.pitch));
    }

}
