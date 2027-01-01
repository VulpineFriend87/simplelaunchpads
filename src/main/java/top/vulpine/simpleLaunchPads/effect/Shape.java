package top.vulpine.simpleLaunchPads.effect;

import java.util.Arrays;
import java.util.List;

/**
 * How the particles of an effect are arranged.
 */
public enum Shape {

    SQUARE(true), CHASE(true), SPIRAL(true), WAVE(true), CIRCLE(false), FOUNTAIN(false), SCATTER(false);

    private final boolean contour;

    Shape(boolean contour) {
        this.contour = contour;
    }

    /**
     * @param place where the particles are
     * @return the shapes it can have
     */
    public static List<Shape> in(Place place) {
        return Arrays.stream(values()).filter(shape -> place != Place.FLIGHT || shape != CHASE).toList();
    }

    /**
     * @return true if it is drawn on the line around the blocks
     */
    public boolean hasContour() {
        return contour;
    }

    /**
     * @return true if it is made of lines that run around the blocks
     */
    public boolean hasLines() {
        return this == CHASE || this == SPIRAL;
    }

}
