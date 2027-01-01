package top.vulpine.simpleLaunchPads.listener;

import io.papermc.paper.event.player.PlayerStopUsingItemEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.EquipmentSlot;
import top.vulpine.commons.text.Colorize;
import top.vulpine.simpleLaunchPads.SimpleLaunchPads;
import top.vulpine.simpleLaunchPads.config.Config;
import top.vulpine.simpleLaunchPads.editor.Wand;
import top.vulpine.simpleLaunchPads.pad.Pad;
import top.vulpine.simpleLaunchPads.pad.Position;
import top.vulpine.simpleLaunchPads.util.PermissionChecker;

/**
 * Passes the clicks, the scrolling and the swap key of players with a wand to the editor.
 */
public class WandListener implements Listener {

    private static final int HOTBAR_SIZE = 9;

    private final SimpleLaunchPads plugin;

    public WandListener(SimpleLaunchPads plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteract(PlayerInteractEvent event) {

        Player player = event.getPlayer();

        if (event.getAction() == Action.PHYSICAL || !plugin.getWand().isHeldBy(player)) {
            return;
        }

        event.setCancelled(true);

        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            plugin.getEditor().use(player, event.getClickedBlock());

            if (plugin.getEditor().isSelecting(player) && Wand.isHoldable(event.getItem())) {
                event.setUseItemInHand(Event.Result.ALLOW);
            }
        } else {
            plugin.getEditor().leftClick(player);
        }
    }

    @EventHandler
    public void onRelease(PlayerStopUsingItemEvent event) {
        plugin.getEditor().release(event.getPlayer());
    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        if (event.isSneaking()) {
            plugin.getEditor().sneak(event.getPlayer());
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteractEntity(PlayerInteractEntityEvent event) {

        if (!plugin.getWand().isHeldBy(event.getPlayer())) {
            return;
        }

        event.setCancelled(true);

        if (event.getHand() == EquipmentSlot.HAND) {
            plugin.getEditor().use(event.getPlayer(), null);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onScroll(PlayerItemHeldEvent event) {

        int slots = event.getNewSlot() - event.getPreviousSlot();

        if (slots == 0) {
            return;
        }

        // The hotbar wraps around, so the shortest way tells the direction.
        boolean down = Math.floorMod(slots, HOTBAR_SIZE) <= HOTBAR_SIZE / 2;

        if (plugin.getEditor().scroll(event.getPlayer(), down ? -1 : 1)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onSwap(PlayerSwapHandItemsEvent event) {
        if (plugin.getEditor().switchDirection(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onBreak(BlockBreakEvent event) {
        if (plugin.getWand().isHeldBy(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    /**
     * Removes a block broken by someone who can edit pads from its pad, and deletes the pad without blocks.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBroken(BlockBreakEvent event) {

        Player player = event.getPlayer();
        Pad pad = plugin.getPads().at(event.getBlock());

        if (pad == null || !PermissionChecker.hasPermission(player, Wand.PERMISSION)) {
            return;
        }

        Config.Messages messages = plugin.getConfiguration().messages;
        boolean removed = plugin.getPads().removeBlock(pad, Position.of(event.getBlock()));

        if (!removed) {
            plugin.getPads().delete(pad);
        }

        plugin.getFeedback().delete(player);
        player.sendMessage(Colorize.color((removed ? messages.blockRemoved : messages.padDeleted)
                .replace("%pad%", String.valueOf(pad.id))));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getEditor().stop(event.getPlayer());
    }

}
