package top.vulpine.simpleLaunchPads.util;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Turns keys into names.
 */
public final class Names {

    private Names() {
    }

    /**
     * @param key a key, such as {@code ender_dragon.flap}
     * @return its words, such as {@code Ender Dragon Flap}
     */
    public static String of(String key) {
        return Arrays.stream(key.split("[._/:\\s]+"))
                .filter(word -> !word.isEmpty())
                .map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1))
                .collect(Collectors.joining(" "));
    }

    /**
     * @param text the text
     * @param search the words to look for
     * @return true if the text has all of them
     */
    public static boolean matches(String text, String search) {

        String lower = text.toLowerCase();

        return Arrays.stream(search.toLowerCase().trim().split("[._/:\\s]+")).allMatch(lower::contains);
    }

}
