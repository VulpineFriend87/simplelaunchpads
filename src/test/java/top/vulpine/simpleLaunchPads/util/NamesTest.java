package top.vulpine.simpleLaunchPads.util;

import org.junit.jupiter.api.Test;
import top.vulpine.simpleLaunchPads.sound.Sounds;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NamesTest {

    @Test
    void soundsAreNamedWithoutTheirCategory() {
        assertEquals("Ender Dragon Flap", Sounds.nameOf("entity.ender_dragon.flap"));
        assertEquals("Ender Dragon Flap", Sounds.nameOf("minecraft:entity.ender_dragon.flap"));
        assertEquals("Music Disc 13", Sounds.nameOf("music_disc.13"));
        assertEquals("Trident Riptide 1", Sounds.nameOf("item.trident.riptide_1"));
        assertEquals("My Pack Launch", Sounds.nameOf("my_pack:launch"));
    }

    @Test
    void searchNeedsEveryWord() {
        assertTrue(Names.matches("entity.ender_dragon.flap Ender Dragon Flap", "flap dragon"));
        assertTrue(Names.matches("entity.ender_dragon.flap Ender Dragon Flap", "ENDER_DRAGON"));
        assertFalse(Names.matches("entity.ender_dragon.flap Ender Dragon Flap", "dragon growl"));
    }

}
