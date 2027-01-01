package top.vulpine.simpleLaunchPads.effect;

import eu.okaeri.configs.OkaeriConfig;
import eu.okaeri.configs.annotation.CustomKey;

/**
 * Particles in a shape.
 */
public class Effect extends OkaeriConfig {

    @CustomKey("particle")
    public String particle = Particles.NONE;

    @CustomKey("color")
    public String color = "#FFFFFF";

    @CustomKey("shape")
    public Shape shape = Shape.SQUARE;

    @CustomKey("amount")
    public int amount = 3;

    /** Only for the shapes drawn on the line around the blocks. */
    @CustomKey("around")
    public Around around = Around.PAD;

    /** Only for the shapes made of lines. */
    @CustomKey("lines")
    public int lines = 1;

    public static Effect of(String particle, String color, Shape shape, int amount) {

        Effect effect = new Effect();
        effect.particle = particle;
        effect.color = color;
        effect.shape = shape;
        effect.amount = amount;

        return effect;
    }

    public Effect copy() {
        return of(particle, color, shape, amount).around(around, lines);
    }

    public Effect around(Around around, int lines) {
        this.around = around;
        this.lines = lines;
        return this;
    }

    public boolean isNone() {
        return particle.equals(Particles.NONE);
    }

}
