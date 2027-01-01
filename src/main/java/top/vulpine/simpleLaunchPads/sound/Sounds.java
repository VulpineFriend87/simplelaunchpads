package top.vulpine.simpleLaunchPads.sound;

import org.bukkit.Keyed;
import org.bukkit.Material;
import org.bukkit.Registry;
import top.vulpine.simpleLaunchPads.util.Names;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * The sounds of the game, by category and by what makes them.
 */
public final class Sounds {

    private static final String NAMESPACE = "minecraft:";

    public enum Category {

        BLOCKS("block"), ENTITIES("entity"), ITEMS("item"), AMBIENT("ambient"), MUSIC("music", "music_disc"),
        INTERFACE("ui"), WEATHER("weather"), OTHER;

        private final Set<String> prefixes;

        Category(String... prefixes) {
            this.prefixes = Set.of(prefixes);
        }

        private static Category of(String prefix) {
            return Stream.of(values()).filter(category -> category.prefixes.contains(prefix)).findFirst().orElse(OTHER);
        }

    }

    public sealed interface Entry permits Group, Single {

        String name();

    }

    /**
     * The sounds of a block, a mob or an item.
     *
     * @param name its name
     * @param icon the material it looks like, or null
     * @param sounds its sounds
     */
    public record Group(String name, String icon, List<Single> sounds) implements Entry {
    }

    /**
     * @param key the key of the sound
     * @param name its name
     */
    public record Single(String key, String name) implements Entry {
    }

    private final Map<Category, List<Entry>> byCategory = new EnumMap<>(Category.class);

    private final List<Single> all = new ArrayList<>();

    public Sounds() {

        Map<Category, Map<String, List<String>>> groups = new EnumMap<>(Category.class);

        // The type of a sound is a class or an interface, by version.
        for (Object sound : Registry.SOUNDS) {

            String key = ((Keyed) sound).getKey().getKey();
            String[] parts = key.split("\\.", 3);

            if (parts.length < 2) {
                continue;
            }

            String group = parts.length == 3 ? parts[1] : parts[0].equals("music_disc") ? parts[0] : key;

            groups.computeIfAbsent(Category.of(parts[0]), category -> new TreeMap<>())
                    .computeIfAbsent(group, name -> new ArrayList<>())
                    .add(key);
            all.add(new Single(key, nameOf(key)));
        }

        all.sort(Comparator.comparing(Single::name));
        groups.forEach((category, byGroup) -> byCategory.put(category, entries(byGroup)));
    }

    private static List<Entry> entries(Map<String, List<String>> groups) {

        List<Entry> entries = new ArrayList<>();

        groups.forEach((group, keys) -> {

            if (keys.size() == 1) {
                entries.add(new Single(keys.get(0), nameOf(keys.get(0))));
                return;
            }

            entries.add(new Group(Names.of(group), iconOf(group), keys.stream()
                    .sorted()
                    .map(key -> new Single(key, Names.of(key.substring(key.lastIndexOf(group) + group.length()))))
                    .toList()));
        });

        entries.sort(Comparator.comparing(Entry::name));

        return entries;
    }

    private static String iconOf(String group) {
        return Stream.of(group + "_spawn_egg", group, group + "_block", group + "_planks")
                .map(name -> Material.matchMaterial(name.toUpperCase(Locale.ROOT)))
                .filter(material -> material != null && material.isItem() && !material.isAir())
                .map(Material::name)
                .findFirst()
                .orElse(null);
    }

    /**
     * @param key the key of a sound
     * @return its name, without the category
     */
    public static String nameOf(String key) {

        String path = key.startsWith(NAMESPACE) ? key.substring(NAMESPACE.length()) : key;
        int dot = path.indexOf('.');

        return Names.of(path.startsWith("music_disc.") || path.contains(":") ? path : path.substring(dot + 1));
    }

    public List<Entry> in(Category category) {
        return byCategory.getOrDefault(category, List.of());
    }

    /**
     * @param text the words to look for
     * @return the sounds with all of them
     */
    public List<Entry> search(String text) {
        return all.stream()
                .filter(sound -> Names.matches(sound.key() + " " + sound.name(), text))
                .map(Entry.class::cast)
                .toList();
    }

    public int size() {
        return all.size();
    }

}
