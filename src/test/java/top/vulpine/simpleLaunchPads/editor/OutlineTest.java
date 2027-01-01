package top.vulpine.simpleLaunchPads.editor;

import org.bukkit.util.Vector;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import top.vulpine.simpleLaunchPads.pad.Blocks;
import top.vulpine.simpleLaunchPads.pad.Position;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OutlineTest {

    private static List<Position> shape(String rows) {

        List<Position> positions = new ArrayList<>();
        String[] lines = rows.split("/");

        for (int z = 0; z < lines.length; z++) {
            for (int x = 0; x < lines[z].length(); x++) {
                if (lines[z].charAt(x) == '#') {
                    positions.add(new Position("world", x, 0, z));
                }
            }
        }

        return positions;
    }

    @ParameterizedTest
    @CsvSource({"#,4,1", "###/###/###,12,1", "#./##,8,1", "###/#.#/###,16,2", "#.#,8,2", "#./.#,8,1"})
    @DisplayName("the outline goes around the blocks and not between them")
    void sides(String rows, int sides, int lines) {

        List<Vector> points = Outline.of(shape(rows), position -> 1);
        int jumps = 0;

        for (int i = 1; i < points.size(); i++) {
            if (points.get(i).distance(points.get(i - 1)) > 0.21) {
                jumps++;
            }
        }

        assertEquals(sides * Outline.SIDE_POINTS, points.size());
        assertEquals(lines - 1, jumps);
    }

    @ParameterizedTest
    @CsvSource({"###/###,6", "#.#,1", "##./..#,2", "#./##/.#,4"})
    @DisplayName("a group has only the blocks that touch each other")
    void group(String rows, int size) {

        List<Position> positions = shape(rows);

        assertEquals(size, Blocks.group(positions.get(0), positions).size());
    }

}
