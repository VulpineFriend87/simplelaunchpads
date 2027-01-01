package top.vulpine.simpleLaunchPads.menu;

import top.vulpine.menus.item.Placeholders;
import top.vulpine.simpleLaunchPads.SimpleLaunchPads;
import top.vulpine.simpleLaunchPads.config.Config;
import top.vulpine.simpleLaunchPads.effect.Colors;
import top.vulpine.simpleLaunchPads.effect.Effect;
import top.vulpine.simpleLaunchPads.effect.Particles;
import top.vulpine.simpleLaunchPads.effect.Place;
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

    static Placeholders effect(Effect effect) {

        Particles.Entry entry = Particles.find(effect.particle);

        return Placeholders.create()
                .set("particle", entry == null ? Names.of(effect.particle) : entry.name())
                .set("icon", entry == null || entry.icon() == null ? ParticleMenu.DEFAULT_ICON : entry.icon())
                .set("color", Colors.nameOf(effect.color))
                .set("shape", Names.of(effect.shape.name().toLowerCase(Locale.ROOT)))
                .set("amount", effect.amount);
    }

    static String nameOf(SimpleLaunchPads plugin, Place place) {

        Config.Messages messages = plugin.getConfiguration().messages;

        return switch (place) {
            case BLOCK -> messages.placeBlock;
            case LAUNCH -> messages.placeLaunch;
            case FLIGHT -> messages.placeFlight;
        };
    }

}
