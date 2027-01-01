package top.vulpine.simpleLaunchPads.sound;

import org.bukkit.Material;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Finds the items sounds look like.
 */
final class SoundIcons {

    private static final String DEFAULT = "NOTE_BLOCK";

    /** What has no item with the same name. */
    private static final Map<String, String> ICONS = Map.ofEntries(
            Map.entry("armor", "IRON_CHESTPLATE"),
            Map.entry("axe", "IRON_AXE"),
            Map.entry("badlands", "RED_SAND"),
            Map.entry("bamboo_jungle", "BAMBOO"),
            Map.entry("bamboo_sapling", "BAMBOO"),
            Map.entry("basalt_deltas", "BASALT"),
            Map.entry("blastfurnace", "BLAST_FURNACE"),
            Map.entry("boat", "OAK_BOAT"),
            Map.entry("bottle", "GLASS_BOTTLE"),
            Map.entry("bubble_column", "WATER_BUCKET"),
            Map.entry("button", "STONE_BUTTON"),
            Map.entry("cave", "STONE"),
            Map.entry("cave_vines", "GLOW_BERRIES"),
            Map.entry("chain", "IRON_CHAIN"),
            Map.entry("cherry_grove", "CHERRY_LEAVES"),
            Map.entry("copper_chest_oxidized", "OXIDIZED_COPPER_CHEST"),
            Map.entry("copper_chest_weathered", "WEATHERED_COPPER_CHEST"),
            Map.entry("coral_block", "TUBE_CORAL_BLOCK"),
            Map.entry("creative", "GRASS_BLOCK"),
            Map.entry("credits", "WRITTEN_BOOK"),
            Map.entry("crimson_forest", "CRIMSON_NYLIUM"),
            Map.entry("crop", "WHEAT"),
            Map.entry("deadbush", "DEAD_BUSH"),
            Map.entry("deep_dark", "SCULK"),
            Map.entry("desert", "SAND"),
            Map.entry("dragon", "DRAGON_HEAD"),
            Map.entry("dragon_fireball", "DRAGON_BREATH"),
            Map.entry("dripstone_caves", "POINTED_DRIPSTONE"),
            Map.entry("dry_grass", "SHORT_DRY_GRASS"),
            Map.entry("dye", "WHITE_DYE"),
            Map.entry("enchantment_table", "ENCHANTING_TABLE"),
            Map.entry("end", "END_STONE"),
            Map.entry("end_flash", "END_STONE"),
            Map.entry("end_gateway", "END_STONE"),
            Map.entry("end_portal", "END_PORTAL_FRAME"),
            Map.entry("evoker_fangs", "EVOKER_SPAWN_EGG"),
            Map.entry("experience_orb", "EXPERIENCE_BOTTLE"),
            Map.entry("eyeblossom", "OPEN_EYEBLOSSOM"),
            Map.entry("fence_gate", "OAK_FENCE_GATE"),
            Map.entry("fire", "CAMPFIRE"),
            Map.entry("firecharge", "FIRE_CHARGE"),
            Map.entry("fish", "COD"),
            Map.entry("fishing_bobber", "FISHING_ROD"),
            Map.entry("flintandsteel", "FLINT_AND_STEEL"),
            Map.entry("flower_forest", "POPPY"),
            Map.entry("forest", "OAK_LOG"),
            Map.entry("froglight", "OCHRE_FROGLIGHT"),
            Map.entry("frozen_peaks", "PACKED_ICE"),
            Map.entry("fungus", "CRIMSON_FUNGUS"),
            Map.entry("game", "GRASS_BLOCK"),
            Map.entry("generic", "PLAYER_HEAD"),
            Map.entry("ghastling", "GHAST_SPAWN_EGG"),
            Map.entry("grove", "SPRUCE_SAPLING"),
            Map.entry("growing_plant", "KELP"),
            Map.entry("hanging_sign", "OAK_HANGING_SIGN"),
            Map.entry("hoe", "IRON_HOE"),
            Map.entry("horse_armor", "IRON_HORSE_ARMOR"),
            Map.entry("hostile", "ZOMBIE_HEAD"),
            Map.entry("hud", "WATER_BUCKET"),
            Map.entry("illusioner", "BOW"),
            Map.entry("item", "ITEM_FRAME"),
            Map.entry("jagged_peaks", "SNOW_BLOCK"),
            Map.entry("jungle", "JUNGLE_LOG"),
            Map.entry("lava", "LAVA_BUCKET"),
            Map.entry("leash_knot", "LEAD"),
            Map.entry("lightning_bolt", "LIGHTNING_ROD"),
            Map.entry("llama_carpet", "WHITE_CARPET"),
            Map.entry("lodestone_compass", "COMPASS"),
            Map.entry("lush_caves", "MOSS_BLOCK"),
            Map.entry("meadow", "CORNFLOWER"),
            Map.entry("menu", "PAINTING"),
            Map.entry("metal", "IRON_BLOCK"),
            Map.entry("metal_pressure_plate", "HEAVY_WEIGHTED_PRESSURE_PLATE"),
            Map.entry("mob_effect", "OMINOUS_BOTTLE"),
            Map.entry("music_disc", "MUSIC_DISC_CAT"),
            Map.entry("nautilus_saddle_equip", "SADDLE"),
            Map.entry("nautilus_saddle_underwater_equip", "SADDLE"),
            Map.entry("nether", "NETHERRACK"),
            Map.entry("nether_ore", "NETHER_QUARTZ_ORE"),
            Map.entry("nether_wastes", "NETHERRACK"),
            Map.entry("nylium", "CRIMSON_NYLIUM"),
            Map.entry("old_growth_taiga", "SPRUCE_LOG"),
            Map.entry("overworld", "GRASS_BLOCK"),
            Map.entry("player", "PLAYER_HEAD"),
            Map.entry("portal", "OBSIDIAN"),
            Map.entry("powder_snow", "POWDER_SNOW_BUCKET"),
            Map.entry("puffer_fish", "PUFFERFISH"),
            Map.entry("raid", "GOAT_HORN"),
            Map.entry("rain", "WATER_BUCKET"),
            Map.entry("roots", "CRIMSON_ROOTS"),
            Map.entry("shelf", "OAK_SHELF"),
            Map.entry("shovel", "IRON_SHOVEL"),
            Map.entry("shulker_bullet", "SHULKER_SHELL"),
            Map.entry("sign", "OAK_SIGN"),
            Map.entry("snowy_slopes", "SNOWBALL"),
            Map.entry("soul_escape", "SOUL_SAND"),
            Map.entry("soul_sand_valley", "SOUL_SAND"),
            Map.entry("sparse_jungle", "JUNGLE_LEAVES"),
            Map.entry("spear", "IRON_SPEAR"),
            Map.entry("spear_wood", "WOODEN_SPEAR"),
            Map.entry("stem", "CRIMSON_STEM"),
            Map.entry("stony_peaks", "CALCITE"),
            Map.entry("swamp", "LILY_PAD"),
            Map.entry("sweet_berry_bush", "SWEET_BERRIES"),
            Map.entry("thorns", "ENCHANTED_BOOK"),
            Map.entry("toast", "FILLED_MAP"),
            Map.entry("totem", "TOTEM_OF_UNDYING"),
            Map.entry("tripwire", "TRIPWIRE_HOOK"),
            Map.entry("under_water", "WATER_BUCKET"),
            Map.entry("underwater", "WATER_BUCKET"),
            Map.entry("warped_forest", "WARPED_NYLIUM"),
            Map.entry("wart_block", "NETHER_WART_BLOCK"),
            Map.entry("water", "WATER_BUCKET"),
            Map.entry("wet_grass", "SEAGRASS"),
            Map.entry("wood", "OAK_PLANKS"),
            Map.entry("wool", "WHITE_WOOL"));

    private SoundIcons() {
    }

    /**
     * @param path the key of a sound, without the namespace
     * @return the material it looks like
     */
    static String of(String path) {

        String[] parts = path.split("\\.");
        List<String> names = new ArrayList<>();

        if (parts[0].equals("music_disc")) {
            names.add(path.replace('.', '_'));
        } else if (parts[0].equals("music") || parts[0].equals("ambient")) {
            // The biome tells more than the dimension.
            names.add(parts[parts.length - 1]);
        }

        if (parts.length > 1) {
            names.add(parts[1]);
        }

        names.add(parts[0]);

        return names.stream().map(SoundIcons::find).filter(Objects::nonNull).findFirst().orElse(DEFAULT);
    }

    private static String find(String name) {

        String wood = name.replace("nether_wood", "crimson").replace("wooden_", "oak_").replace("_wood", "");
        List<String> candidates = new ArrayList<>(List.of(name + "_spawn_egg", name, name + "_block"));

        if (ICONS.containsKey(name)) {
            candidates.add(ICONS.get(name));
        }

        candidates.add(wood);
        candidates.add(wood + "_planks");

        // Variants of a mob, such as 'baby_cat' and 'wolf_angry'.
        for (int i = name.indexOf('_'); i > 0; i = name.indexOf('_', i + 1)) {
            candidates.add(name.substring(i + 1) + "_spawn_egg");
            candidates.add(name.substring(0, i) + "_spawn_egg");
        }

        return candidates.stream()
                .map(candidate -> Material.matchMaterial(candidate.toUpperCase(Locale.ROOT)))
                .filter(material -> material != null && material.isItem() && !material.isAir())
                .map(Material::name)
                .findFirst()
                .orElse(null);
    }

}
