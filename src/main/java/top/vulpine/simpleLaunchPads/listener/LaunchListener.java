package top.vulpine.simpleLaunchPads.listener;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import top.vulpine.simpleLaunchPads.SimpleLaunchPads;
import top.vulpine.simpleLaunchPads.pad.Pad;
import top.vulpine.simpleLaunchPads.pad.Surface;

/**
 * Launches players who step on a pad and cancels their fall damage.
 */
public class LaunchListener implements Listener {

    private final SimpleLaunchPads plugin;

    public LaunchListener(SimpleLaunchPads plugin) {
        this.plugin = plugin;
    }

    /**
     * Covers the edges of pressure plates, even where another plugin cancels them.
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlate(PlayerInteractEvent event) {

        if (event.getAction() != Action.PHYSICAL || event.getClickedBlock() == null) {
            return;
        }

        Pad pad = plugin.getPads().at(event.getClickedBlock());

        if (pad != null) {
            plugin.getLauncher().step(event.getPlayer(), pad);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {

        Location from = event.getFrom();
        Location to = event.getTo();

        if (from.getX() == to.getX() && from.getY() == to.getY() && from.getZ() == to.getZ()) {
            return;
        }

        Player player = event.getPlayer();

        if (plugin.getLauncher().isLaunched(player) && hasLanded(player)) {
            plugin.getLauncher().land(player);
        }

        if (plugin.getPads().isEmpty()) {
            return;
        }

        plugin.getLauncher().move(player, from, to);

        Block feet = to.getBlock();

        if (!stepOn(player, feet, to.getY())) {
            stepOn(player, to.clone().subtract(0, 0.2, 0).getBlock(), to.getY());
        }
    }

    private boolean stepOn(Player player, Block block, double y) {

        Pad pad = plugin.getPads().at(block);

        if (pad == null || !Surface.isOn(block, y)) {
            return false;
        }

        plugin.getLauncher().step(player, pad);

        return true;
    }

    @SuppressWarnings("deprecation")
    private boolean hasLanded(Player player) {
        return player.isOnGround() || player.isFlying() || player.isGliding() || player.isInWater();
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onFall(EntityDamageEvent event) {

        if (event.getCause() != EntityDamageEvent.DamageCause.FALL || !(event.getEntity() instanceof Player player)) {
            return;
        }

        if (plugin.getConfiguration().launch.preventFallDamage && plugin.getLauncher().isLaunched(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        plugin.getLauncher().stop(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getLauncher().forget(event.getPlayer());
        plugin.getActions().cancel(event.getPlayer());
    }

}
