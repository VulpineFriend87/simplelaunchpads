package top.vulpine.simpleLaunchPads.effect;

import org.bukkit.util.Vector;
import org.junit.jupiter.api.Test;
import top.vulpine.simpleLaunchPads.editor.Outline;
import top.vulpine.simpleLaunchPads.pad.Position;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShapesTest {

    private static final int MAX_AMOUNT = 10;

    @Test
    void everyShapeStaysCloseAndLight() {

        List<Vector> outline = Outline.of(List.of(new Position("world", 0, 0, 0)), position -> 0).stream()
                .map(point -> point.subtract(new Vector(0.5, 0, 0.5)))
                .toList();

        for (Shape shape : Shape.values()) {
            for (int tick = 0; tick < 200; tick++) {
                check(Shapes.block(shape, MAX_AMOUNT, outline, 0.5, tick), 2.5, 30);
                check(Shapes.flight(shape, MAX_AMOUNT, new Vector(1, 0, 0), tick), 1, 20);
            }
            for (int tick = 0; tick < Shapes.LAUNCH_TICKS; tick++) {
                check(Shapes.launch(shape, MAX_AMOUNT, tick), 4, 90);
            }
            assertFalse(Shapes.launch(shape, 1, 0).isEmpty());
        }
    }

    private static void check(List<Shapes.Dot> dots, double radius, int count) {
        assertTrue(dots.size() <= count, dots.size() + " dots");
        dots.forEach(dot -> assertTrue(dot.offset().length() <= radius, dot.toString()));
    }

    @Test
    void colorsAreReadFromChat() {
        assertEquals("#55FFFF", Colors.parse(" 55ffff "));
        assertEquals("#55FFFF", Colors.parse("#55FFFF"));
        assertNull(Colors.parse("aqua"));
    }

}
