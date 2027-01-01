package top.vulpine.simpleLaunchPads.pad;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PositionTest {

    @ParameterizedTest
    @CsvSource({"0,0", "1,0", "0,-4", "3,3", "-5,2", "2,-7"})
    @DisplayName("a line goes side by side and ends on the other block")
    void lineTo(int x, int z) {

        Position start = new Position("world", 0, 0, 0);
        Position end = new Position("world", x, 0, z);
        Position previous = start;

        for (Position position : start.lineTo(end)) {
            assertTrue(previous.sides().contains(position));
            previous = position;
        }

        assertEquals(end, previous);
        assertEquals(Math.abs(x) + Math.abs(z), start.lineTo(end).size());
    }

}
