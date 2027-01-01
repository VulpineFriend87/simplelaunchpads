package top.vulpine.simpleLaunchPads;

import com.tcoded.folialib.FoliaLib;
import com.tcoded.folialib.impl.PlatformScheduler;
import eu.okaeri.configs.ConfigManager;
import eu.okaeri.configs.OkaeriConfig;
import eu.okaeri.configs.yaml.bukkit.YamlBukkitConfigurer;
import eu.okaeri.configs.yaml.bukkit.serdes.SerdesBukkit;
import lombok.Getter;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.plugin.java.JavaPlugin;
import revxrsal.commands.Lamp;
import revxrsal.commands.bukkit.BukkitLamp;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;
import top.vulpine.actions.Actions;
import top.vulpine.actions.BuiltinActions;
import top.vulpine.actions.action.ActionRegistry;
import top.vulpine.actions.action.ActionSerdes;
import top.vulpine.actions.action.SequenceRegistry;
import top.vulpine.commons.log.LogAction;
import top.vulpine.commons.log.Logger;
import top.vulpine.commons.text.Colorize;
import top.vulpine.commons.text.Dialect;
import top.vulpine.menus.Menus;
import top.vulpine.menus.config.MenuSerdes;
import top.vulpine.simpleLaunchPads.command.MainCommand;
import top.vulpine.simpleLaunchPads.command.annotation.RequiresPermission;
import top.vulpine.simpleLaunchPads.command.exception.ExceptionHandler;
import top.vulpine.simpleLaunchPads.config.Config;
import top.vulpine.simpleLaunchPads.config.MenusFile;
import top.vulpine.simpleLaunchPads.config.StylesFile;
import top.vulpine.simpleLaunchPads.editor.Editor;
import top.vulpine.simpleLaunchPads.editor.Feedback;
import top.vulpine.simpleLaunchPads.editor.Wand;
import top.vulpine.simpleLaunchPads.effect.EffectPlayer;
import top.vulpine.simpleLaunchPads.launch.Launcher;
import top.vulpine.simpleLaunchPads.listener.LaunchListener;
import top.vulpine.simpleLaunchPads.listener.WandListener;
import top.vulpine.simpleLaunchPads.menu.ColorMenu;
import top.vulpine.simpleLaunchPads.menu.EffectMenu;
import top.vulpine.simpleLaunchPads.menu.EffectsMenu;
import top.vulpine.simpleLaunchPads.menu.PadMenu;
import top.vulpine.simpleLaunchPads.menu.PadsMenu;
import top.vulpine.simpleLaunchPads.menu.ParticleMenu;
import top.vulpine.simpleLaunchPads.menu.SoundListMenu;
import top.vulpine.simpleLaunchPads.menu.SoundMenu;
import top.vulpine.simpleLaunchPads.menu.StyleMenu;
import top.vulpine.simpleLaunchPads.pad.PadManager;
import top.vulpine.simpleLaunchPads.sound.LaunchSound;
import top.vulpine.simpleLaunchPads.sound.Sounds;
import top.vulpine.simpleLaunchPads.util.ActionRunner;
import top.vulpine.simpleLaunchPads.util.ChatPrompt;
import top.vulpine.simpleLaunchPads.util.PermissionChecker;

import java.io.File;

/**
 * Main class for the SimpleLaunchPads plugin.
 */
@Getter
public final class SimpleLaunchPads extends JavaPlugin {

    private Config configuration;
    private MenusFile menusFile;
    private StylesFile styles;

    private ActionRegistry registry;
    private ActionRunner actions;
    private SequenceRegistry sequences;
    private FoliaLib foliaLib;

    private PadManager pads;
    private Launcher launcher;
    private LaunchSound sound;
    private Sounds sounds;
    private EffectPlayer effects;
    private Wand wand;
    private Feedback feedback;
    private Editor editor;

    private Menus menus;
    private ChatPrompt prompt;
    private PadMenu padMenu;
    private SoundMenu soundMenu;
    private SoundListMenu soundListMenu;
    private EffectsMenu effectsMenu;
    private EffectMenu effectMenu;
    private ParticleMenu particleMenu;
    private ColorMenu colorMenu;
    private StyleMenu styleMenu;

    private static final String MODRINTH = "https://modrinth.com/plugin/simplelaunchpads";

    private static final String MINIMUM = "1.21";

    private boolean started;

    private enum Action implements LogAction {
        CONFIG, SETUP, ACTIONS
    }

    @Override
    public void onEnable() {

        if (isOlderThan(running(), MINIMUM)) {
            getLogger().severe("SimpleLaunchPads needs Minecraft " + MINIMUM + " or newer, this server runs "
                    + running() + ".");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        if (!isPaper()) {
            getLogger().severe("SimpleLaunchPads needs Paper or a fork of it, such as Purpur or Folia.");
            getLogger().severe("Latest version: " + MODRINTH);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        Colorize.init(Dialect.LEGACY);
        Logger.builder().logger(getComponentLogger()).build();
        this.started = true;

        Actions.logger(message -> Logger.warn(Action.ACTIONS, message));

        this.foliaLib = new FoliaLib(this);
        this.registry = BuiltinActions.registry();

        // Adds the menu actions to the registry, so it comes before the config is read.
        this.menus = new Menus(this, getScheduler(), registry);
        this.pads = new PadManager(new File(getDataFolder(), "pads.yml"));

        if (!loadConfiguration() || !pads.load()) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            Actions.placeholders(PlaceholderAPI::setPlaceholders);
            Logger.debug(Action.SETUP, "PlaceholderAPI found, placeholders in actions will be expanded.");
        }

        Logger.debug(Action.SETUP, "Scheduling through FoliaLib, detected platform: " + foliaLib.getImplType() + ".");

        String[] message = {
                "",
                "<white>     _____ <aqua>__     _____ ",
                "<white>    |   __<aqua>|  |   |  _  |",
                "<white>    |__   <aqua>|  |__ |   __|",
                "<white>    |_____<aqua>|_____||__|   ",
                "",
                "<white>    By <aqua>" + String.join(", ", getDescription().getAuthors()),
                "<white>    Version: <aqua>" + getDescription().getVersion(),
                ""
        };

        for (String line : message) {
            Logger.system(line);
        }

        Logger.debug(Action.SETUP, "Preparing the launcher and the editor...");
        actions = new ActionRunner(this);
        launcher = new Launcher(this);
        sound = new LaunchSound(this);
        sounds = new Sounds();
        effects = new EffectPlayer(this);
        wand = new Wand(this);
        feedback = new Feedback(this);
        editor = new Editor(this);

        prompt = new ChatPrompt(this);
        padMenu = new PadMenu(this);
        soundMenu = new SoundMenu(this);
        soundListMenu = new SoundListMenu(this);
        effectsMenu = new EffectsMenu(this);
        effectMenu = new EffectMenu(this);
        particleMenu = new ParticleMenu(this);
        colorMenu = new ColorMenu(this);
        styleMenu = new StyleMenu(this);
        menus.shared(() -> menusFile.shared)
                .sequences(() -> sequences)
                .onFailure(player -> player.sendMessage(Colorize.color(configuration.messages.menuFailed)))
                .menu("pads", new PadsMenu(this))
                .menu("pad", padMenu)
                .start();

        Logger.debug(Action.SETUP, "Registering commands and listeners...");

        Lamp<BukkitCommandActor> lamp = BukkitLamp.builder(this)
                .exceptionHandler(new ExceptionHandler(this))
                .permissionForAnnotation(RequiresPermission.class, annotation ->
                        actor -> PermissionChecker.hasPermission(actor.sender(), annotation.value()))
                .build();

        lamp.register(new MainCommand(this));

        getServer().getPluginManager().registerEvents(new LaunchListener(this), this);
        getServer().getPluginManager().registerEvents(new WandListener(this), this);
        getServer().getPluginManager().registerEvents(prompt, this);
        getServer().getPluginManager().registerEvents(sound, this);
        getServer().getPluginManager().registerEvents(feedback, this);

        new UpdateNotifier(this, "simplelaunchpads",
                "<gray>[<b><white>S<aqua>LP<gray></b>] <white>A new version of SimpleLaunchPads is available! <gray>(<st>%current%</st> <aqua>%new%<gray>)");

        Logger.system("SimpleLaunchPads has been enabled successfully.");
    }

    @Override
    public void onDisable() {

        if (!started) {
            return;
        }

        if (editor != null) {
            editor.finishAll();
        }

        if (actions != null) {
            actions.cancelAll();
        }

        if (foliaLib != null) {
            foliaLib.getScheduler().cancelAllTasks();
        }

        Logger.close();

    }

    /**
     * Reads the config and the menus, and rebuilds the named sequences.
     *
     * @return false if a file could not be read
     */
    public boolean loadConfiguration() {

        Config config = read(Config.class, "config.yml");
        MenusFile menusConfig = read(MenusFile.class, "menus.yml");

        StylesFile stylesFile = read(StylesFile.class, "styles.yml");

        if (config == null || menusConfig == null || stylesFile == null) {
            return false;
        }

        this.configuration = config;
        this.menusFile = menusConfig;
        this.styles = stylesFile;

        Logger.setLevel(configuration.logLevel);

        SequenceRegistry loaded = new SequenceRegistry();
        loaded.putAll(configuration.sequences);
        this.sequences = loaded;

        return true;
    }

    private <T extends OkaeriConfig> T read(Class<T> type, String name) {
        try {
            return ConfigManager.create(type, (it) -> {
                it.withConfigurer(new YamlBukkitConfigurer(), new SerdesBukkit(), new MenuSerdes(),
                        new ActionSerdes(registry));
                it.withBindFile(new File(getDataFolder(), name));
                it.saveDefaults();
                it.load(true);
            });
        } catch (Exception e) {
            Logger.error(Action.CONFIG, "Failed to load " + name + ": " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public PlatformScheduler getScheduler() {
        return foliaLib.getScheduler();
    }

    private static boolean isPaper() {

        try {
            Class.forName("com.destroystokyo.paper.PaperConfig");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    /**
     * @return the Minecraft version this server runs
     */
    private String running() {
        return getServer().getBukkitVersion().split("-")[0];
    }

    /**
     * Compares two Minecraft versions number by number.
     *
     * @param version what the server reports
     * @param minimum the oldest supported version
     * @return true if the server is older, false for anything unreadable
     */
    static boolean isOlderThan(String version, String minimum) {

        String[] here = version.split("\\.");
        String[] least = minimum.split("\\.");

        for (int i = 0; i < least.length; i++) {

            int mine;

            try {
                mine = i < here.length ? Integer.parseInt(here[i].trim()) : 0;
            } catch (NumberFormatException e) {
                return false;
            }

            if (mine != Integer.parseInt(least[i])) {
                return mine < Integer.parseInt(least[i]);
            }
        }

        return false;
    }

}
