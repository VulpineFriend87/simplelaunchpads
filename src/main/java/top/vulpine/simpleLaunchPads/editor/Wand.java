package top.vulpine.simpleLaunchPads.editor;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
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

import java.util.List;
import java.util.Set;

/**
 * The item pads are edited with.
 */
public class Wand {

    public static final String PERMISSION = "edit";

    /** Items that do nothing on a right click, so the server can let players use them. */
    private static final Set<String> HOLDABLE = Set.of("BLAZE_ROD", "BREEZE_ROD", "STICK", "BONE", "FEATHER");

    /** Makes an item usable for hours without effects. Each version takes the first one it knows. */
    private static final List<String> USES = List.of(
            "consumable={consume_seconds:1000000f,animation:\"none\",has_consume_particles:false},"
                    + "use_effects={can_sprint:true,speed_multiplier:1f}",
            "consumable={consume_seconds:1000000f,animation:\"none\",has_consume_particles:false}",
            "food={nutrition:0,saturation:0f,can_always_eat:true,eat_seconds:1000000f}"
    );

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

        ItemStack item = HOLDABLE.contains(type.name()) ? usable(type) : new ItemStack(type);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(line(config.name));
        meta.lore(config.lore.stream().map(Wand::line).toList());
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        item.setItemMeta(meta);

        return item;
    }

    /** An item in use tells the server when the click is released. */
    private static ItemStack usable(Material type) {

        for (String use : USES) {
            try {
                return Bukkit.getItemFactory().createItemStack(type.getKey() + "[" + use + "]");
            } catch (IllegalArgumentException ignored) {
                // Not in this version.
            }
        }

        return new ItemStack(type);
    }

    /**
     * @param item the item
     * @return true if it does nothing but be used
     */
    public static boolean isHoldable(ItemStack item) {
        return item != null && HOLDABLE.contains(item.getType().name());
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
