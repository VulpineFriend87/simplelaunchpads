package top.vulpine.simpleLaunchPads.config;

import eu.okaeri.configs.OkaeriConfig;
import eu.okaeri.configs.annotation.Comment;
import eu.okaeri.configs.annotation.CustomKey;
import eu.okaeri.configs.annotation.Header;
import top.vulpine.menus.action.NavigationAction;
import top.vulpine.menus.config.MenuConfig;
import top.vulpine.menus.config.MenuItem;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * How the menus look.
 */
@Header("SimpleLaunchPads menus")
@Header("")
@Header("Each row is nine characters, and each character is an item of the menu or of 'shared'.")
@Header("A space is an empty slot. Names with more than one letter are items the plugin draws.")
@Header("")
@Header("An item can have: type (HEAD for a head), texture, owner, name, lore, amount, glow,")
@Header("custom_model_data, click (an action list) and instead (drawn when it leads nowhere).")
@Header("")
@Header("   https://github.com/VulpineFriend87/Menus")
@Header("")
public class MenusFile extends OkaeriConfig {

    @CustomKey("shared")
    public Map<String, MenuItem> shared = shared();

    @Comment("Placeholders: %page%, %pages%. Of 'pad': %pad%, %world%, %x%, %y%, %z%, %blocks%")
    @CustomKey("pads")
    public MenuConfig pads = MenuConfig.of("<dark_gray>Launch Pads (%page%/%pages%)",
                    "ppppppppp",
                    "ppppppppp",
                    "ppppppppp",
                    "<###B###>")
            .look("pad", MenuItem.of("LIGHT_WEIGHTED_PRESSURE_PLATE").name("<aqua>Pad #%pad%").lore(
                    "<gray>World: <white>%world%",
                    "<gray>Position: <white>%x%, %y%, %z%",
                    "<gray>Blocks: <white>%blocks%",
                    "",
                    "<gray>Click: <white>settings"))
            .look("empty", MenuItem.of("BARRIER").name("<red>No pads"));

    @Comment("Placeholders: %pad%, %world%, %x%, %y%, %z%, %blocks%, %direction%, %distance%, %height%, %sound%, %permission%")
    @Comment("'P' is drawn as 'public' or 'restricted'")
    @CustomKey("pad")
    public MenuConfig pad = MenuConfig.of("<dark_gray>Pad #%pad%",
                    "         ",
                    "  EKSPD  ",
                    "         ",
                    "####B####")
            .item('E', MenuItem.of("SPYGLASS").name("<aqua>Editor").lore(
                    "<gray>Direction: <white>%direction%",
                    "<gray>Distance: <white>%distance%",
                    "<gray>Height: <white>%height%",
                    "",
                    "<gray>Click: <white>open"))
            .item('K', MenuItem.of("SLIME_BLOCK").name("<aqua>Blocks").lore(
                    "<gray>Current: <white>%blocks%",
                    "",
                    "<gray>Click: <white>add or remove"))
            .item('S', MenuItem.of("NOTE_BLOCK").name("<aqua>Sound").lore(
                    "<gray>Current: <white>%sound%",
                    "",
                    "<gray>Left click: <white>next",
                    "<gray>Right click: <white>previous"))
            .look("public", MenuItem.of("LIME_DYE").name("<aqua>Permission").lore(
                    "<gray>Current: <green>not required",
                    "",
                    "<gray>Click: <white>require %permission%"))
            .look("restricted", MenuItem.of("RED_DYE").name("<aqua>Permission").lore(
                    "<gray>Current: <white>%permission%",
                    "",
                    "<gray>Click: <white>do not require"))
            .item('D', MenuItem.of("TNT").name("<red>Delete").lore(
                    "<gray>Shift + click: <white>delete"));

    private static Map<String, MenuItem> shared() {

        Map<String, MenuItem> items = new LinkedHashMap<>();

        items.put("#", MenuItem.of("BLACK_STAINED_GLASS_PANE").name(" ").build());
        items.put("X", MenuItem.of("BARRIER").name("<red>Close").click(NavigationAction.CLOSE).build());
        items.put("B", MenuItem.of("ARROW").name("<white>Back").instead('X').click(NavigationAction.BACK).build());
        items.put("<", MenuItem.of("ARROW").name("<white>Previous page").instead('#')
                .click(NavigationAction.PREVIOUS_PAGE).build());
        items.put(">", MenuItem.of("ARROW").name("<white>Next page").instead('#')
                .click(NavigationAction.NEXT_PAGE).build());

        return items;
    }

}
