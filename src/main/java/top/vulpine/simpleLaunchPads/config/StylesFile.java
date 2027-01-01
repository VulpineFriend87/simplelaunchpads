package top.vulpine.simpleLaunchPads.config;

import eu.okaeri.configs.OkaeriConfig;
import eu.okaeri.configs.annotation.CustomKey;
import eu.okaeri.configs.annotation.Header;
import top.vulpine.simpleLaunchPads.effect.Colors;
import top.vulpine.simpleLaunchPads.effect.Effect;
import top.vulpine.simpleLaunchPads.effect.Effects;
import top.vulpine.simpleLaunchPads.effect.Shape;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The ready-made particles.
 */
@Header("SimpleLaunchPads styles")
@Header("")
@Header("A style has particles on the blocks, at the launch and in flight. Pads keep a copy of their style.")
@Header("Particle: a particle of the game, or 'none'")
@Header("Color: #RRGGBB or 'rainbow', for particles with a color")
@Header("Shape: SQUARE, CIRCLE, SPIRAL, WAVE, FOUNTAIN, SCATTER")
@Header("Amount: from 1 to 10")
@Header("")
public class StylesFile extends OkaeriConfig {

    @CustomKey("styles")
    public Map<String, Style> styles = styles();

    public static class Style extends OkaeriConfig {

        @CustomKey("name")
        public String name = "";

        @CustomKey("icon")
        public String icon = "BLAZE_POWDER";

        @CustomKey("effects")
        public Effects effects = new Effects();

    }

    /**
     * @param name the key of a style
     * @return a copy of its particles, or none if it does not exist
     */
    public Effects ofNewPads(String name) {

        Style style = styles.get(name);

        return style == null ? new Effects() : style.effects.copy();
    }

    private static Map<String, Style> styles() {

        Map<String, Style> styles = new LinkedHashMap<>();
        String white = "#FFFFFF";

        styles.put("cloud", style("Cloud", "WHITE_WOOL",
                Effect.of("dust", white, Shape.CIRCLE, 3),
                Effect.of("cloud", white, Shape.CIRCLE, 4),
                Effect.of("cloud", white, Shape.SCATTER, 1)));
        styles.put("flame", style("Flame", "BLAZE_POWDER",
                Effect.of("small_flame", white, Shape.SQUARE, 3),
                Effect.of("flame", white, Shape.WAVE, 4),
                Effect.of("flame", white, Shape.SPIRAL, 2)));
        styles.put("soul", style("Soul", "SOUL_TORCH",
                Effect.of("soul_fire_flame", white, Shape.SPIRAL, 3),
                Effect.of("soul", white, Shape.CIRCLE, 3),
                Effect.of("soul_fire_flame", white, Shape.WAVE, 2)));
        styles.put("ender", style("Ender", "ENDER_PEARL",
                Effect.of("portal", white, Shape.SCATTER, 5),
                Effect.of("reverse_portal", white, Shape.SPIRAL, 6),
                Effect.of("reverse_portal", white, Shape.SPIRAL, 3)));
        styles.put("magic", style("Magic", "ENCHANTING_TABLE",
                Effect.of("enchant", white, Shape.FOUNTAIN, 4),
                Effect.of("witch", white, Shape.WAVE, 4),
                Effect.of("enchanted_hit", white, Shape.SCATTER, 3)));
        styles.put("frost", style("Frost", "SNOWBALL",
                Effect.of("snowflake", white, Shape.CIRCLE, 2),
                Effect.of("snowflake", white, Shape.WAVE, 5),
                Effect.of("snowflake", white, Shape.SCATTER, 2)));
        styles.put("electric", style("Electric", "LIGHTNING_ROD",
                Effect.of("electric_spark", white, Shape.SQUARE, 4),
                Effect.of("electric_spark", white, Shape.SPIRAL, 6),
                Effect.of("electric_spark", white, Shape.WAVE, 3)));
        styles.put("rainbow", style("Rainbow", "AMETHYST_SHARD",
                Effect.of("dust", Colors.RAINBOW, Shape.SPIRAL, 6),
                Effect.of("dust", Colors.RAINBOW, Shape.CIRCLE, 8),
                Effect.of("dust", Colors.RAINBOW, Shape.SPIRAL, 3)));
        styles.put("totem", style("Totem", "TOTEM_OF_UNDYING",
                Effect.of("dust", "#FED83D", Shape.WAVE, 4),
                Effect.of("totem_of_undying", white, Shape.FOUNTAIN, 6),
                Effect.of("dust", "#80C71F", Shape.WAVE, 3)));

        return styles;
    }

    private static Style style(String name, String icon, Effect block, Effect launch, Effect flight) {

        Style style = new Style();
        style.name = name;
        style.icon = icon;
        style.effects = Effects.of(block, launch, flight);

        return style;
    }

}
