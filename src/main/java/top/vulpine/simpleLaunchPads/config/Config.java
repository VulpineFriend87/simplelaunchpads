package top.vulpine.simpleLaunchPads.config;

import eu.okaeri.configs.OkaeriConfig;
import eu.okaeri.configs.annotation.Comment;
import eu.okaeri.configs.annotation.CustomKey;
import eu.okaeri.configs.annotation.Header;
import top.vulpine.actions.action.Action;
import top.vulpine.commons.log.LogLevel;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Header("SimpleLaunchPads Configuration - By Vulpine (https://vulpine.top)")
@Header("")
@Header("Pads are created in-game with '/slp wand'. The menus are in menus.yml.")
@Header("")
@Header("Action lists can send messages and titles, play sounds, run commands, wait,")
@Header("and branch on conditions. Every action, target and placeholder is documented at:")
@Header("")
@Header("   https://github.com/VulpineFriend87/Actions")
@Header("")
public class Config extends OkaeriConfig {

    @CustomKey("launch")
    public Launch launch = new Launch();

    public static class Launch extends OkaeriConfig {

        @Comment("If true, players take no fall damage when they land after a launch")
        @CustomKey("prevent_fall_damage")
        public boolean preventFallDamage = true;

        @Comment("Particles of new pads, from styles.yml. Leave empty for none")
        @CustomKey("style")
        public String style = "cloud";

        @Comment("Sounds in the 'Suggested' category. The first one is the default of every pad")
        @CustomKey("sounds")
        public List<String> sounds = new ArrayList<>(List.of(
                "entity.firework_rocket.launch",
                "entity.ender_dragon.flap",
                "entity.bat.takeoff",
                "entity.slime.jump",
                "entity.ghast.shoot",
                "block.piston.extend",
                "item.trident.riptide_1"
        ));

        @Comment("Runs on every launch")
        @Comment("Placeholders: %player%, %pad%, any PlaceholderAPI placeholder (if installed)")
        @CustomKey("actions")
        public List<Action> actions = new ArrayList<>();

    }

    @CustomKey("wand")
    public Wand wand = new Wand();

    public static class Wand extends OkaeriConfig {

        @CustomKey("type")
        public String type = "BLAZE_ROD";

        @Comment("If true, the wand plays sounds while editing")
        @CustomKey("sounds")
        public boolean sounds = true;

        @CustomKey("name")
        public String name = "<aqua><bold>Launch Pad Wand";

        @CustomKey("lore")
        public List<String> lore = new ArrayList<>(List.of(
                "<gray>Right click a block: <white>new pad",
                "<gray>Hold right click: <white>select more blocks",
                "<gray>Right click a pad: <white>settings",
                "",
                "<gray>In the editor:",
                "<gray>Right click: <white>move or place the landing",
                "<gray>Scroll: <white>height",
                "<gray>F: <white>free direction or fixed target",
                "<gray>Left click: <white>save",
                "<gray>Shift + left click: <white>cancel"
        ));

    }

    @CustomKey("messages")
    public Messages messages = new Messages();

    public static class Messages extends OkaeriConfig {

        @CustomKey("only_players")
        public String onlyPlayers = "<gray>[<bold><white>S<aqua>LP</bold><gray>] <red>This command can only be executed by players.";

        @Comment("Placeholders: %time%")
        @CustomKey("reloaded")
        public String reloaded = "<gray>[<bold><white>S<aqua>LP</bold><gray>] <green>Configuration reloaded in <white>%time%ms<green>.";

        @CustomKey("reload_failed")
        public String reloadFailed = "<gray>[<bold><white>S<aqua>LP</bold><gray>] <red>Reload failed. Check the console.";

        @CustomKey("wand_given")
        public String wandGiven = "<gray>[<bold><white>S<aqua>LP</bold><gray>] <green>Wand added to your inventory.";

        @CustomKey("inventory_full")
        public String inventoryFull = "<gray>[<bold><white>S<aqua>LP</bold><gray>] <red>Your inventory is full.";

        @Comment("Placeholders: %pad%")
        @CustomKey("pad_created")
        public String padCreated = "<gray>[<bold><white>S<aqua>LP</bold><gray>] <green>Pad <white>#%pad%<green> created.";

        @Comment("Placeholders: %pad%")
        @CustomKey("pad_updated")
        public String padUpdated = "<gray>[<bold><white>S<aqua>LP</bold><gray>] <green>Pad <white>#%pad%<green> updated.";

        @Comment("Placeholders: %pad%")
        @CustomKey("pad_deleted")
        public String padDeleted = "<gray>[<bold><white>S<aqua>LP</bold><gray>] <green>Pad <white>#%pad%<green> deleted.";

        @CustomKey("type_search")
        public String typeSearch = "<gray>[<bold><white>S<aqua>LP</bold><gray>] <white>Type a name in chat to search. <gray>Type <white>cancel<gray> to go back.";

        @CustomKey("type_color")
        public String typeColor = "<gray>[<bold><white>S<aqua>LP</bold><gray>] <white>Type a color in chat, such as #55FFFF. <gray>Type <white>cancel<gray> to go back.";

        @CustomKey("invalid_color")
        public String invalidColor = "<gray>[<bold><white>S<aqua>LP</bold><gray>] <red>Invalid color.";

        @CustomKey("menu_failed")
        public String menuFailed = "<gray>[<bold><white>S<aqua>LP</bold><gray>] <red>The menu could not be opened. Check the console.";

        @Comment("Shown above the hotbar while holding right click on a new pad")
        @Comment("Placeholders: %blocks%")
        @CustomKey("selecting")
        public String selecting = "<green>Blocks %blocks% <dark_gray>| <gray>Hold: <white>add blocks <dark_gray>| <gray>Release: <white>editor <dark_gray>| <gray>Shift: <white>cancel";

        @Comment("Shown above the hotbar while editing a free direction")
        @Comment("Placeholders: %status%, %distance%, %height%, %action%")
        @CustomKey("editing_free")
        public String editingFree = "%status% <dark_gray>| <gray>Right click: <white>%action% <dark_gray>| <gray>Scroll: <white>height %height% <dark_gray>| <gray>F: <white>fixed target <dark_gray>| <gray>Left click: <white>save <dark_gray>| <gray>Shift + left click: <white>cancel";

        @Comment("Shown above the hotbar while editing a fixed target")
        @Comment("Placeholders: %status%, %distance%, %height%, %action%")
        @CustomKey("editing_target")
        public String editingTarget = "%status% <dark_gray>| <gray>Right click: <white>%action% <dark_gray>| <gray>Scroll: <white>height %height% <dark_gray>| <gray>F: <white>free <dark_gray>| <gray>Left click: <white>save <dark_gray>| <gray>Shift + left click: <white>cancel";

        @Comment("%action% while the landing stays where it is")
        @CustomKey("action_move")
        public String actionMove = "move";

        @Comment("%action% while the landing follows the crosshair")
        @CustomKey("action_place")
        public String actionPlace = "place";

        @Comment("%status% without problems")
        @CustomKey("status_distance")
        public String statusDistance = "<gray>Distance <white>%distance%";

        @CustomKey("status_blocked")
        public String statusBlocked = "<yellow>Blocks in the way";

        @Comment("Placeholders: %distance%, %max%")
        @CustomKey("status_out_of_reach")
        public String statusOutOfReach = "<red>Out of reach: <white>%distance%/%max% <red>blocks";

        @Comment("%status% for a landing that a higher path can reach")
        @CustomKey("status_too_low")
        public String statusTooLow = "<red>Height too low for <white>%distance% <red>blocks";

        @Comment("%status% for a landing above the highest path")
        @CustomKey("status_too_high")
        public String statusTooHigh = "<red>Landing too high";

        @Comment("%status% at the lowest height that reaches the landing")
        @CustomKey("lowest_height")
        public String lowestHeight = "<yellow>Lowest height for this distance";

        @CustomKey("highest_height")
        public String highestHeight = "<yellow>Highest height";

        @CustomKey("direction_free")
        public String directionFree = "free";

        @CustomKey("direction_target")
        public String directionTarget = "fixed target";

        @CustomKey("place_block")
        public String placeBlock = "Blocks";

        @CustomKey("place_launch")
        public String placeLaunch = "Launch";

        @CustomKey("place_flight")
        public String placeFlight = "Flight";

        @CustomKey("aim_cancelled")
        public String aimCancelled = "<red>Cancelled";

        @Comment("Shown above the hotbar while looking at a block with the wand")
        @CustomKey("looking_at_block")
        public String lookingAtBlock = "<gray>Right click: <white>new pad";

        @Comment("Placeholders: %pad%, %color%")
        @CustomKey("looking_at_pad")
        public String lookingAtPad = "%color%Pad #%pad% <dark_gray>| <gray>Right click: <white>settings";

        @Comment("Shown above the hotbar while changing the blocks of a pad")
        @Comment("Placeholders: %pad%, %blocks%, %status%, %color%")
        @CustomKey("changing_blocks")
        public String changingBlocks = "%color%Pad #%pad% <dark_gray>| %status% <dark_gray>| <gray>Right click: <white>add or remove <dark_gray>| <gray>Left click: <white>save <dark_gray>| <gray>Shift + left click: <white>cancel";

        @Comment("%status% of 'changing_blocks' without problems")
        @CustomKey("status_blocks")
        public String statusBlocks = "<gray>Blocks <white>%blocks%";

        @Comment("Shown above the hotbar while holding right click to add blocks to a pad")
        @Comment("Placeholders: %blocks%")
        @CustomKey("adding_blocks")
        public String addingBlocks = "<green>Blocks %blocks% <dark_gray>| <gray>Hold: <white>add blocks <dark_gray>| <gray>Release: <white>save <dark_gray>| <gray>Shift: <white>cancel";

        @CustomKey("blocks_done")
        public String blocksDone = "<green>Blocks saved";

        @CustomKey("not_adjacent")
        public String notAdjacent = "<red>Not next to the pad";

        @CustomKey("other_pad")
        public String otherPad = "<red>Block of another pad";

        @CustomKey("split_blocks")
        public String splitBlocks = "<red>Blocks not connected without this one";

        @CustomKey("last_block")
        public String lastBlock = "<red>Last block of the pad";

        @Comment("Placeholders: %pad%")
        @CustomKey("block_removed")
        public String blockRemoved = "<gray>[<bold><white>S<aqua>LP</bold><gray>] <green>Block removed from pad <white>#%pad%<green>.";

        @CustomKey("wand_needed")
        public String wandNeeded = "<red>Hold the wand";

        @CustomKey("pad_too_far")
        public String padTooFar = "<red>Too far from the pad";

    }

    @Comment("Action lists with a name, for the 'run' action")
    @CustomKey("sequences")
    public Map<String, List<Action>> sequences = new LinkedHashMap<>();

    @Comment("Log level for the plugin. Can be: DEBUG, INFO, WARN, ERROR.")
    @Comment("Leave as it is if you don't know what to choose.")
    @CustomKey("log_level")
    public LogLevel logLevel = LogLevel.INFO;

}
