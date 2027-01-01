package top.vulpine.simpleLaunchPads.pad;

import eu.okaeri.configs.OkaeriConfig;
import eu.okaeri.configs.annotation.CustomKey;
import eu.okaeri.configs.annotation.Header;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The pads on disk, by id.
 */
@Header("SimpleLaunchPads pads - Edited in-game with '/slp wand'")
@Header("")
public class PadsFile extends OkaeriConfig {

    @CustomKey("pads")
    public Map<String, Pad> pads = new LinkedHashMap<>();

}
