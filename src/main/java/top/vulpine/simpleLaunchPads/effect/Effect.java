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
    public Shape shape = Shape.CIRCLE;

    @CustomKey("amount")
    public int amount = 3;

    public static Effect of(String particle, String color, Shape shape, int amount) {

        Effect effect = new Effect();
        effect.particle = particle;
        effect.color = color;
        effect.shape = shape;
        effect.amount = amount;

        return effect;
    }

    public Effect copy() {
        return of(particle, color, shape, amount);
    }

    public boolean isNone() {
        return particle.equals(Particles.NONE);
    }

}
