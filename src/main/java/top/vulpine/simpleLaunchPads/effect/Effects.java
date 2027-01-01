package top.vulpine.simpleLaunchPads.effect;

import eu.okaeri.configs.OkaeriConfig;
import eu.okaeri.configs.annotation.CustomKey;

/**
 * The particles of a pad.
 */
public class Effects extends OkaeriConfig {

    @CustomKey("block")
    public Effect block = new Effect();

    @CustomKey("launch")
    public Effect launch = new Effect();

    @CustomKey("flight")
    public Effect flight = new Effect();

    public static Effects of(Effect block, Effect launch, Effect flight) {

        Effects effects = new Effects();
        effects.block = block;
        effects.launch = launch;
        effects.flight = flight;

        return effects;
    }

    public Effects copy() {
        return of(block.copy(), launch.copy(), flight.copy());
    }

    public Effect at(Place place) {
        return switch (place) {
            case BLOCK -> block;
            case LAUNCH -> launch;
            case FLIGHT -> flight;
        };
    }

}
