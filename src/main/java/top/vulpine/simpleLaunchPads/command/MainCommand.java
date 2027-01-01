package top.vulpine.simpleLaunchPads.command;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.Description;
import revxrsal.commands.annotation.Subcommand;
import top.vulpine.commons.text.Colorize;
import top.vulpine.simpleLaunchPads.SimpleLaunchPads;
import top.vulpine.simpleLaunchPads.command.annotation.RequiresPermission;
import top.vulpine.simpleLaunchPads.config.Config;
import top.vulpine.simpleLaunchPads.editor.Wand;

@Command({"simplelaunchpads", "slp"})
public class MainCommand {

    private final SimpleLaunchPads plugin;

    public MainCommand(SimpleLaunchPads plugin) {
        this.plugin = plugin;
    }

    @Description("Main SimpleLaunchPads command")
    public void info(CommandSender sender) {

        sender.sendMessage(Colorize.color(
                "<reset>\n<gray> This server is running\n<reset>\n<white> Simple<aqua>LaunchPads <gray>[v" + plugin.getDescription().getVersion() + "] " +
                        "\n<gray> By " + String.join(", ", plugin.getDescription().getAuthors()) +
                        "\n<reset>"
        ));

    }

    @Subcommand("wand")
    @RequiresPermission(Wand.PERMISSION)
    @Description("Gives the wand to create and edit pads")
    public void wand(Player player) {

        Config.Messages messages = plugin.getConfiguration().messages;
        PlayerInventory inventory = player.getInventory();
        ItemStack wand = plugin.getWand().create();

        if (inventory.getItemInMainHand().getType().isAir()) {
            inventory.setItemInMainHand(wand);
        } else if (!inventory.addItem(wand).isEmpty()) {
            player.sendMessage(Colorize.color(messages.inventoryFull));
            return;
        }

        player.sendMessage(Colorize.color(messages.wandGiven));

    }

    @Subcommand("list")
    @RequiresPermission(Wand.PERMISSION)
    @Description("Opens the list of the pads")
    public void list(Player player) {
        plugin.getMenus().open(player, "pads");
    }

    @Subcommand("reload")
    @RequiresPermission("command.reload")
    @Description("Reloads the configuration and the pads")
    public void reload(CommandSender sender) {

        long startTime = System.currentTimeMillis();

        plugin.getMenus().closeAll();

        if (!plugin.loadConfiguration() || !plugin.getPads().load()) {
            sender.sendMessage(Colorize.color(plugin.getConfiguration().messages.reloadFailed));
            return;
        }

        long duration = System.currentTimeMillis() - startTime;

        sender.sendMessage(Colorize.color(
                plugin.getConfiguration().messages.reloaded.replace("%time%", String.valueOf(duration))
        ));

    }

}
