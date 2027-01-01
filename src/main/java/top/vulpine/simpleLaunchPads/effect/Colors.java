package top.vulpine.simpleLaunchPads.effect;

import org.bukkit.Color;
import org.bukkit.DyeColor;
import top.vulpine.simpleLaunchPads.util.Names;

import java.util.Arrays;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * The colors of the particles.
 */
public final class Colors {

    public static final String RAINBOW = "rainbow";

    private static final Pattern HEX = Pattern.compile("#?[0-9a-fA-F]{6}");

    /** How many steps a turn of the rainbow has. */
    private static final int RAINBOW_STEPS = 60;

    private Colors() {
    }

    /**
     * @param text a color typed by a player
     * @return the color as it is saved, or null if it is not one
     */
    public static String parse(String text) {
        return HEX.matcher(text.trim()).matches()
                ? "#" + text.trim().replace("#", "").toUpperCase(Locale.ROOT)
                : null;
    }

    public static String of(DyeColor dye) {
        return String.format("#%06X", dye.getColor().asRGB());
    }

    /**
     * @param color the color as it is saved
     * @return the name of its dye, or the color itself
     */
    public static String nameOf(String color) {

        if (color.equals(RAINBOW)) {
            return Names.of(RAINBOW);
        }

        return Arrays.stream(DyeColor.values())
                .filter(dye -> of(dye).equals(color))
                .map(dye -> Names.of(dye.name().toLowerCase(Locale.ROOT)))
                .findFirst()
                .orElse(color);
    }

    /**
     * @param color the color as it is saved
     * @param step where the rainbow is
     * @return the color, white if it is not valid
     */
    static Color at(String color, long step) {

        if (color.equals(RAINBOW)) {
            return Color.fromRGB(java.awt.Color.HSBtoRGB((float) Math.floorMod(step, RAINBOW_STEPS) / RAINBOW_STEPS,
                    0.8f, 1) & 0xFFFFFF);
        }

        String hex = parse(color);

        return hex == null ? Color.WHITE : Color.fromRGB(Integer.parseInt(hex.substring(1), 16));
    }

}
