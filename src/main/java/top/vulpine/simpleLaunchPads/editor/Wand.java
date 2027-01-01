package top.vulpine.simpleLaunchPads.editor;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import top.vulpine.commons.log.Logger;
import top.vulpine.commons.text.Colorize;
import top.vulpine.simpleLaunchPads.SimpleLaunchPads;
import top.vulpine.simpleLaunchPads.config.Config;
import top.vulpine.simpleLaunchPads.util.PermissionChecker;

/**
 * The item pads are edited with.
 */
public class Wand {

    public static final String PERMISSION = "edit";

    private final SimpleLaunchPads plugin;

    private final NamespacedKey key;

    public Wand(SimpleLaunchPads plugin) {
        this.plugin = plugin;
        this.key = new NamespacedKey(plugin, "wand");
    }

    public ItemStack create() {

        Config.Wand config = plugin.getConfiguration().wand;
        Material type = Material.matchMaterial(config.type);

        if (type == null || !type.isItem() || type.isAir()) {
            Logger.warn("Invalid wand type: " + config.type + ".");
            type = Material.BLAZE_ROD;
        }

        ItemStack item = new ItemStack(type);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(line(config.name));
        meta.lore(config.lore.stream().map(Wand::line).toList());
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        item.setItemMeta(meta);

        return item;
    }

    /**
     * @param player the player
     * @return true if the player has a wand in the main hand and can use it
     */
    public boolean isHeldBy(Player player) {

        ItemStack item = player.getInventory().getItemInMainHand();

        return !item.getType().isAir()
                && item.hasItemMeta()
                && item.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.BYTE)
                && PermissionChecker.hasPermission(player, PERMISSION);
    }

    private static Component line(String text) {
        return Component.empty().decoration(TextDecoration.ITALIC, false).append(Colorize.color(text));
    }

}
