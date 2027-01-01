package top.vulpine.simpleLaunchPads.effect;

import org.bukkit.Color;
import org.bukkit.Particle;
import org.bukkit.block.data.BlockData;
import top.vulpine.simpleLaunchPads.util.Names;

import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The particles of the game that a pad can show.
 */
public final class Particles {

    public static final String NONE = "none";

    private static final Set<Class<?>> COLORED = Set.of(Particle.DustOptions.class, Particle.DustTransition.class,
            Color.class);

    private static final Set<Class<?>> SUPPORTED = Set.of(Void.class, BlockData.class, Float.class, Integer.class);

    /** One covers the screen with a guardian, the other draws the icon of a block. */
    private static final Set<String> HIDDEN = Set.of("elder_guardian", "block_marker");

    private static final Map<String, String> ICONS = Map.ofEntries(
            Map.entry("angry_villager", "VILLAGER_SPAWN_EGG"),
            Map.entry("ash", "BASALT"),
            Map.entry("block", "STONE"),
            Map.entry("block_crumble", "CRACKED_STONE_BRICKS"),
            Map.entry("bubble", "WATER_BUCKET"),
            Map.entry("bubble_column_up", "SOUL_SAND"),
            Map.entry("bubble_pop", "WATER_BUCKET"),
            Map.entry("campfire_cosy_smoke", "CAMPFIRE"),
            Map.entry("campfire_signal_smoke", "HAY_BLOCK"),
            Map.entry("cherry_leaves", "CHERRY_LEAVES"),
            Map.entry("cloud", "WHITE_WOOL"),
            Map.entry("composter", "COMPOSTER"),
            Map.entry("copper_fire_flame", "COPPER_INGOT"),
            Map.entry("crimson_spore", "CRIMSON_NYLIUM"),
            Map.entry("crit", "IRON_SWORD"),
            Map.entry("current_down", "MAGMA_BLOCK"),
            Map.entry("damage_indicator", "REDSTONE"),
            Map.entry("dolphin", "DOLPHIN_SPAWN_EGG"),
            Map.entry("dragon_breath", "DRAGON_BREATH"),
            Map.entry("dripping_dripstone_lava", "POINTED_DRIPSTONE"),
            Map.entry("dripping_dripstone_water", "POINTED_DRIPSTONE"),
            Map.entry("dripping_honey", "HONEY_BOTTLE"),
            Map.entry("dripping_lava", "LAVA_BUCKET"),
            Map.entry("dripping_obsidian_tear", "CRYING_OBSIDIAN"),
            Map.entry("dripping_water", "WATER_BUCKET"),
            Map.entry("dust", "REDSTONE"),
            Map.entry("dust_color_transition", "SCULK_SENSOR"),
            Map.entry("dust_pillar", "MACE"),
            Map.entry("dust_plume", "DECORATED_POT"),
            Map.entry("effect", "POTION"),
            Map.entry("egg_crack", "SNIFFER_EGG"),
            Map.entry("electric_spark", "LIGHTNING_ROD"),
            Map.entry("enchant", "ENCHANTING_TABLE"),
            Map.entry("enchanted_hit", "DIAMOND_SWORD"),
            Map.entry("end_rod", "END_ROD"),
            Map.entry("entity_effect", "POTION"),
            Map.entry("explosion", "TNT"),
            Map.entry("explosion_emitter", "TNT"),
            Map.entry("falling_dripstone_lava", "POINTED_DRIPSTONE"),
            Map.entry("falling_dripstone_water", "POINTED_DRIPSTONE"),
            Map.entry("falling_dust", "SAND"),
            Map.entry("falling_honey", "HONEY_BLOCK"),
            Map.entry("falling_lava", "LAVA_BUCKET"),
            Map.entry("falling_nectar", "BEE_NEST"),
            Map.entry("falling_obsidian_tear", "CRYING_OBSIDIAN"),
            Map.entry("falling_spore_blossom", "SPORE_BLOSSOM"),
            Map.entry("falling_water", "WATER_BUCKET"),
            Map.entry("firefly", "FIREFLY_BUSH"),
            Map.entry("firework", "FIREWORK_ROCKET"),
            Map.entry("fishing", "FISHING_ROD"),
            Map.entry("flame", "TORCH"),
            Map.entry("flash", "GLOWSTONE_DUST"),
            Map.entry("glow", "GLOW_BERRIES"),
            Map.entry("glow_squid_ink", "GLOW_INK_SAC"),
            Map.entry("gust", "WIND_CHARGE"),
            Map.entry("gust_emitter_large", "WIND_CHARGE"),
            Map.entry("gust_emitter_small", "WIND_CHARGE"),
            Map.entry("happy_villager", "EMERALD"),
            Map.entry("heart", "POPPY"),
            Map.entry("infested", "SILVERFISH_SPAWN_EGG"),
            Map.entry("instant_effect", "SPLASH_POTION"),
            Map.entry("item_cobweb", "COBWEB"),
            Map.entry("item_slime", "SLIME_BALL"),
            Map.entry("item_snowball", "SNOWBALL"),
            Map.entry("landing_honey", "HONEY_BOTTLE"),
            Map.entry("landing_lava", "LAVA_BUCKET"),
            Map.entry("landing_obsidian_tear", "CRYING_OBSIDIAN"),
            Map.entry("large_smoke", "COAL_BLOCK"),
            Map.entry("lava", "LAVA_BUCKET"),
            Map.entry("mycelium", "MYCELIUM"),
            Map.entry("nautilus", "NAUTILUS_SHELL"),
            Map.entry("note", "NOTE_BLOCK"),
            Map.entry("ominous_spawning", "OMINOUS_BOTTLE"),
            Map.entry("pale_oak_leaves", "PALE_OAK_LEAVES"),
            Map.entry("poof", "BONE_MEAL"),
            Map.entry("portal", "OBSIDIAN"),
            Map.entry("raid_omen", "OMINOUS_BOTTLE"),
            Map.entry("rain", "WATER_BUCKET"),
            Map.entry("reverse_portal", "ENDER_PEARL"),
            Map.entry("scrape", "COPPER_INGOT"),
            Map.entry("sculk_charge", "SCULK"),
            Map.entry("sculk_charge_pop", "SCULK"),
            Map.entry("sculk_soul", "SCULK_CATALYST"),
            Map.entry("shriek", "SCULK_SHRIEKER"),
            Map.entry("small_flame", "CANDLE"),
            Map.entry("small_gust", "WIND_CHARGE"),
            Map.entry("smoke", "COAL"),
            Map.entry("sneeze", "PANDA_SPAWN_EGG"),
            Map.entry("snowflake", "POWDER_SNOW_BUCKET"),
            Map.entry("sonic_boom", "WARDEN_SPAWN_EGG"),
            Map.entry("soul", "SOUL_SOIL"),
            Map.entry("soul_fire_flame", "SOUL_TORCH"),
            Map.entry("spit", "LLAMA_SPAWN_EGG"),
            Map.entry("splash", "WATER_BUCKET"),
            Map.entry("spore_blossom_air", "SPORE_BLOSSOM"),
            Map.entry("squid_ink", "INK_SAC"),
            Map.entry("sweep_attack", "NETHERITE_SWORD"),
            Map.entry("tinted_leaves", "OAK_LEAVES"),
            Map.entry("totem_of_undying", "TOTEM_OF_UNDYING"),
            Map.entry("trial_omen", "OMINOUS_BOTTLE"),
            Map.entry("trial_spawner_detection", "TRIAL_KEY"),
            Map.entry("trial_spawner_detection_ominous", "OMINOUS_TRIAL_KEY"),
            Map.entry("underwater", "KELP"),
            Map.entry("vault_connection", "TRIAL_KEY"),
            Map.entry("warped_spore", "WARPED_NYLIUM"),
            Map.entry("wax_off", "GOLDEN_AXE"),
            Map.entry("wax_on", "HONEYCOMB"),
            Map.entry("white_ash", "BONE_MEAL"),
            Map.entry("white_smoke", "CALCITE"),
            Map.entry("witch", "WITCH_SPAWN_EGG"));

    private static final Map<String, Entry> ALL = new LinkedHashMap<>();

    static {
        Arrays.stream(Particle.values())
                .filter(Particles::isSupported)
                .map(particle -> new Entry(particle, keyOf(particle), Names.of(keyOf(particle))))
                .sorted(Comparator.comparing(Entry::name))
                .forEach(entry -> ALL.put(entry.key(), entry));
    }

    /**
     * @param particle the particle
     * @param key its key
     * @param name its name
     */
    public record Entry(Particle particle, String key, String name) {

        /**
         * @return the material it looks like, or null
         */
        public String icon() {
            return ICONS.get(key);
        }

        public boolean isColored() {
            return COLORED.contains(particle.getDataType());
        }

        /**
         * @param color the color, for particles that have one
         * @param block the block, for particles of blocks
         * @param size the size, for particles that have one
         * @return what the particle needs to be drawn, or null
         */
        Object data(Color color, BlockData block, float size) {

            Class<?> type = particle.getDataType();

            if (type == Particle.DustOptions.class) {
                return new Particle.DustOptions(color, size);
            }

            if (type == Particle.DustTransition.class) {
                return new Particle.DustTransition(color, Color.WHITE, size);
            }

            if (type == Color.class) {
                return color;
            }

            if (type == BlockData.class) {
                return block;
            }

            if (type == Float.class) {
                return 1f;
            }

            return type == Integer.class ? 0 : null;
        }

    }

    private Particles() {
    }

    private static boolean isSupported(Particle particle) {
        return !HIDDEN.contains(keyOf(particle))
                && (COLORED.contains(particle.getDataType()) || SUPPORTED.contains(particle.getDataType()));
    }

    private static String keyOf(Particle particle) {
        return particle.getKey().getKey();
    }

    public static List<Entry> all() {
        return List.copyOf(ALL.values());
    }

    /**
     * @param key the key of a particle
     * @return the particle, or null if this version does not have it
     */
    public static Entry find(String key) {
        return ALL.get(key);
    }

    public static List<Entry> search(String text) {
        return ALL.values().stream().filter(entry -> Names.matches(entry.key() + " " + entry.name(), text)).toList();
    }

}
