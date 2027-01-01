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

    @Comment("Placeholders: %pad%, %world%, %x%, %y%, %z%, %blocks%, %direction%, %distance%, %height%, %sound%, %volume%, %pitch%, %permission%")
    @Comment("'P' is drawn as 'public' or 'restricted'")
    @CustomKey("pad")
    public MenuConfig pad = MenuConfig.of("<dark_gray>Pad #%pad%",
                    "         ",
                    " EKS TPD ",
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
                    "<gray>Volume: <white>%volume%",
                    "<gray>Pitch: <white>%pitch%",
                    "",
                    "<gray>Click: <white>change"))
            .item('T', MenuItem.of("BLAZE_POWDER").name("<aqua>Particles").lore(
                    "<gray>On the blocks, at the launch and in flight",
                    "",
                    "<gray>Click: <white>change"))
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

    @Comment("Placeholders: %pad%, %sound%, %volume%, %pitch%")
    @CustomKey("sound")
    public MenuConfig sound = MenuConfig.of("<dark_gray>Pad #%pad%: Sound",
                    "    C    ",
                    "ccccccccc",
                    "D N F V P",
                    "####B####")
            .item('C', MenuItem.of("JUKEBOX").name("<aqua>%sound%").lore(
                    "<gray>Click: <white>listen"))
            .look("suggested", category("FIREWORK_ROCKET", "Suggested"))
            .look("blocks", category("GRASS_BLOCK", "Blocks"))
            .look("entities", category("CREEPER_HEAD", "Entities"))
            .look("items", category("IRON_SWORD", "Items"))
            .look("ambient", category("SCULK", "Ambient"))
            .look("music", category("MUSIC_DISC_CAT", "Music"))
            .look("interface", category("OAK_BUTTON", "Interface"))
            .look("weather", category("WATER_BUCKET", "Weather"))
            .look("other", category("CHEST", "Other"))
            .item('D', MenuItem.of("LIME_DYE").name("<aqua>Default").lore(
                    "<gray>Click: <white>choose"))
            .item('N', MenuItem.of("GRAY_DYE").name("<aqua>None").lore(
                    "<gray>Click: <white>choose"))
            .item('F', MenuItem.of("OAK_SIGN").name("<aqua>Search").lore(
                    "<gray>Click: <white>type in chat"))
            .item('V', MenuItem.of("BELL").name("<aqua>Volume").lore(
                    "<gray>Current: <white>%volume%",
                    "",
                    "<gray>Left click: <white>+0.1",
                    "<gray>Right click: <white>-0.1"))
            .item('P', MenuItem.of("NOTE_BLOCK").name("<aqua>Pitch").lore(
                    "<gray>Current: <white>%pitch%",
                    "",
                    "<gray>Left click: <white>+0.1",
                    "<gray>Right click: <white>-0.1"));

    @Comment("Placeholders: %title%, %page%, %pages%. Of 'group': %name%, %icon%, %sounds%. Of 'sound' and 'chosen': %name%, %icon%")
    @CustomKey("sound_list")
    public MenuConfig soundList = MenuConfig.of("<dark_gray>%title% (%page%/%pages%)",
                    "sssssssss",
                    "sssssssss",
                    "sssssssss",
                    "sssssssss",
                    "sssssssss",
                    "<###B###>")
            .look("group", MenuItem.of("%icon%").name("<aqua>%name%").lore(
                    "<gray>Sounds: <white>%sounds%",
                    "",
                    "<gray>Click: <white>open"))
            .look("sound", MenuItem.of("%icon%").name("<aqua>%name%").lore(
                    "<gray>Left click: <white>choose",
                    "<gray>Right click: <white>listen"))
            .look("chosen", MenuItem.of("%icon%").name("<green>%name%").glow().lore(
                    "<gray>Right click: <white>listen"))
            .look("empty", MenuItem.of("BARRIER").name("<red>No sounds"));

    @Comment("Placeholders: %pad%. Of 'O', 'L' and 'T': %particle%, %color%, %shape%, %amount%, %icon%")
    @CustomKey("particles")
    public MenuConfig particles = MenuConfig.of("<dark_gray>Pad #%pad%: Particles",
                    "         ",
                    " O L T Y ",
                    "         ",
                    "###WB####")
            .item('O', effect("LIGHT_WEIGHTED_PRESSURE_PLATE", "Blocks"))
            .item('L', effect("FIREWORK_ROCKET", "Launch"))
            .item('T', effect("FEATHER", "Flight"))
            .item('Y', MenuItem.of("PAINTING").name("<aqua>Styles").lore(
                    "<gray>Ready-made particles",
                    "",
                    "<gray>Click: <white>open"))
            .item('W', MenuItem.of("ENDER_EYE").name("<aqua>Preview").lore(
                    "<gray>Click: <white>show the launch"));

    @Comment("Placeholders: %pad%, %place%, %particle%, %color%, %shape%, %amount%, %icon%, %around%, %lines%")
    @Comment("'C' is drawn as 'no_color' for particles without a color. 'M' and 'I' are drawn only for some shapes")
    @CustomKey("effect")
    public MenuConfig effect = MenuConfig.of("<dark_gray>Pad #%pad%: %place%",
                    "         ",
                    "  PCSAN  ",
                    "   M I   ",
                    "####B####")
            .item('P', MenuItem.of("%icon%").name("<aqua>Particle").lore(
                    "<gray>Current: <white>%particle%",
                    "",
                    "<gray>Click: <white>change"))
            .item('C', MenuItem.of("CYAN_DYE").name("<aqua>Color").lore(
                    "<gray>Current: <white>%color%",
                    "",
                    "<gray>Click: <white>change"))
            .look("no_color", MenuItem.of("GRAY_DYE").name("<gray>Color").lore(
                    "<gray>Not available for this particle"))
            .item('S', MenuItem.of("ENDER_EYE").name("<aqua>Shape").lore(
                    "<gray>Current: <white>%shape%",
                    "",
                    "<gray>Left click: <white>next",
                    "<gray>Right click: <white>previous"))
            .item('A', MenuItem.of("GLOWSTONE_DUST").name("<aqua>Amount").lore(
                    "<gray>Current: <white>%amount%",
                    "",
                    "<gray>Left click: <white>+1",
                    "<gray>Right click: <white>-1"))
            .item('M', MenuItem.of("SMOOTH_STONE").name("<aqua>Around").lore(
                    "<gray>Current: <white>%around%",
                    "",
                    "<gray>Click: <white>change"))
            .item('I', MenuItem.of("STRING").name("<aqua>Lines").lore(
                    "<gray>Current: <white>%lines%",
                    "",
                    "<gray>Click: <white>change"))
            .item('N', MenuItem.of("BARRIER").name("<red>No particle").lore(
                    "<gray>Click: <white>remove"));

    @Comment("Placeholders: %title%, %page%, %pages%. Of 'particle' and 'chosen': %name%, %icon%")
    @CustomKey("particle_list")
    public MenuConfig particleList = MenuConfig.of("<dark_gray>%title% (%page%/%pages%)",
                    "ppppppppp",
                    "ppppppppp",
                    "ppppppppp",
                    "ppppppppp",
                    "ppppppppp",
                    "<##FB###>")
            .item('F', MenuItem.of("OAK_SIGN").name("<aqua>Search").lore(
                    "<gray>Click: <white>type in chat"))
            .look("particle", MenuItem.of("%icon%").name("<aqua>%name%").lore(
                    "<gray>Click: <white>choose"))
            .look("chosen", MenuItem.of("%icon%").name("<green>%name%").glow())
            .look("empty", MenuItem.of("BARRIER").name("<red>No particles"));

    @Comment("Placeholders: %place%, %color%. Of 'color' and 'chosen': %name%, %icon%, %tag%")
    @CustomKey("colors")
    public MenuConfig colors = MenuConfig.of("<dark_gray>%place%: Color",
                    "ccccccccc",
                    "cccccccRH",
                    "####B####")
            .look("color", MenuItem.of("%icon%").name("%tag%%name%").lore(
                    "<gray>Click: <white>choose"))
            .look("chosen", MenuItem.of("%icon%").name("%tag%%name%").glow())
            .item('R', MenuItem.of("NETHER_STAR").name("<aqua>Rainbow").lore(
                    "<gray>Click: <white>choose"))
            .item('H', MenuItem.of("OAK_SIGN").name("<aqua>Custom").lore(
                    "<gray>Current: <white>%color%",
                    "",
                    "<gray>Click: <white>type in chat"));

    @Comment("Placeholders: %pad%, %page%, %pages%. Of 'style': %name%, %icon%")
    @CustomKey("styles")
    public MenuConfig styles = MenuConfig.of("<dark_gray>Pad #%pad%: Styles",
                    "         ",
                    "sssssssss",
                    "         ",
                    "<##NB###>")
            .look("style", MenuItem.of("%icon%").name("<aqua>%name%").lore(
                    "<gray>Click: <white>use"))
            .item('N', MenuItem.of("GRAY_DYE").name("<aqua>None").lore(
                    "<gray>Click: <white>remove the particles"));

    private static MenuItem.Builder category(String type, String name) {
        return MenuItem.of(type).name("<aqua>" + name).lore("<gray>Click: <white>open");
    }

    private static MenuItem.Builder effect(String type, String name) {
        return MenuItem.of(type).name("<aqua>" + name).lore(
                "<gray>Particle: <white>%particle%",
                "<gray>Shape: <white>%shape%",
                "<gray>Amount: <white>%amount%",
                "",
                "<gray>Click: <white>change");
    }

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
