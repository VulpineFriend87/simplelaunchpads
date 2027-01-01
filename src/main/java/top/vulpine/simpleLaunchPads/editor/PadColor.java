package top.vulpine.simpleLaunchPads.editor;

import org.bukkit.Color;
import top.vulpine.simpleLaunchPads.pad.Pad;

import java.util.List;

/**
 * The color of each saved pad. Green, yellow and red are left to the editor.
 */
final class PadColor {

    private static final List<Color> COLORS = List.of(
            Color.fromRGB(0x55FFFF),
            Color.fromRGB(0xFF9628),
            Color.fromRGB(0xFF6EC8),
            Color.fromRGB(0x4678FF),
            Color.fromRGB(0xFFE1AA),
            Color.fromRGB(0xAA46FF)
    );

    private PadColor() {
    }

    static Color of(Pad pad) {
        return COLORS.get(Math.floorMod(pad.id - 1, COLORS.size()));
    }

    /**
     * @param pad the pad
     * @return its color as a text tag
     */
    static String tag(Pad pad) {
        return String.format("<#%06X>", of(pad).asRGB());
    }

}
