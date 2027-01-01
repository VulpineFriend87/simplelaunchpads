package top.vulpine.simpleLaunchPads.command.exception;

import revxrsal.commands.bukkit.actor.BukkitCommandActor;
import revxrsal.commands.bukkit.exception.BukkitExceptionHandler;
import revxrsal.commands.bukkit.exception.SenderNotPlayerException;
import top.vulpine.commons.text.Colorize;
import top.vulpine.simpleLaunchPads.SimpleLaunchPads;

/**
 * Replaces Lamp's default messages with the ones in the config.
 */
public class ExceptionHandler extends BukkitExceptionHandler {

    private final SimpleLaunchPads plugin;

    public ExceptionHandler(SimpleLaunchPads plugin) {
        this.plugin = plugin;
    }

    @Override
    public void onSenderNotPlayer(SenderNotPlayerException e, BukkitCommandActor actor) {
        send(actor, plugin.getConfiguration().messages.onlyPlayers);
    }

    private void send(BukkitCommandActor actor, String message) {
        actor.sender().sendMessage(Colorize.color(message));
    }

}
