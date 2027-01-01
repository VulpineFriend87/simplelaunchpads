package top.vulpine.simpleLaunchPads.effect;

import org.bukkit.util.Vector;
import org.junit.jupiter.api.Test;
import top.vulpine.simpleLaunchPads.pad.Position;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShapesTest {

    private static final int MAX_AMOUNT = 10;

    private static final List<Position> ROW = List.of(new Position("world", 0, 0, 0), new Position("world", 1, 0, 0),
            new Position("world", 2, 0, 0));

    @Test
    void particlesStayOnTheBlocks() {
        for (Shape shape : Shape.in(Place.BLOCK)) {
            for (Around around : Around.values()) {

                Area area = Area.of(ROW, position -> 1, around);
                Effect effect = Effect.of("flame", "#FFFFFF", shape, MAX_AMOUNT).around(around, 2);

                for (int time = 0; time < 400; time += Shapes.BLOCK_TICKS) {
                    for (Shapes.Dot dot : Shapes.block(effect, area, time)) {
                        assertTrue(dot.offset().getX() >= -1e-6 && dot.offset().getX() <= 3 + 1e-6
                                && dot.offset().getZ() >= -1e-6 && dot.offset().getZ() <= 1 + 1e-6, shape + " " + dot);
                    }
                }
            }
        }
    }

    @Test
    void largePadsHaveALimit() {

        List<Position> large = IntStream.range(0, 256).mapToObj(i -> new Position("world", i % 16, 0, i / 16)).toList();

        for (Shape shape : Shape.values()) {
            for (Around around : Around.values()) {

                Area area = Area.of(large, position -> 1, around);
                Effect effect = Effect.of("flame", "#FFFFFF", shape, MAX_AMOUNT).around(around, 2);

                assertTrue(Shapes.block(effect, area, 40).size() <= 600, shape + " " + around);
                assertTrue(Shapes.launch(effect, area, 1).size() <= 1600, shape + " " + around);
                assertFalse(Shapes.launch(effect, area, 1).isEmpty());
            }
        }
    }

    @Test
    void contourPointsAwayFromTheBlocks() {

        Contour contour = Area.of(ROW, position -> 1, Around.PAD).contours().get(0);

        assertEquals(8, contour.length(), 1e-9);

        for (double distance = 0.05; distance < 8; distance += 0.1) {

            Vector out = contour.at(distance).add(contour.outward(distance).multiply(0.1));

            assertTrue(out.getX() < 0 || out.getX() > 3 || out.getZ() < 0 || out.getZ() > 1, out.toString());
        }
    }

    @Test
    void colorsAreReadFromChat() {
        assertEquals("#55FFFF", Colors.parse(" 55ffff "));
        assertEquals("#55FFFF", Colors.parse("#55FFFF"));
        assertNull(Colors.parse("aqua"));
    }

}
