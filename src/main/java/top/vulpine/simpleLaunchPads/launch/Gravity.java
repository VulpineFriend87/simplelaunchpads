package top.vulpine.simpleLaunchPads.launch;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlotGroup;

/**
 * Changes how fast a launched player falls. The change is never saved with the player.
 */
final class Gravity {

    private static final NamespacedKey KEY = new NamespacedKey("simplelaunchpads", "launch");

    /** Minecraft 1.21.2 renamed the attribute. */
    private static final Attribute ATTRIBUTE = find("gravity", "generic.gravity");

    private Gravity() {
    }

    private static Attribute find(String... names) {

        for (String name : names) {

            Attribute attribute = Registry.ATTRIBUTE.get(NamespacedKey.minecraft(name));

            if (attribute != null) {
                return attribute;
            }
        }

        throw new IllegalStateException("No gravity attribute");
    }

    static void set(Player player, double gravity) {

        reset(player);

        AttributeInstance instance = player.getAttribute(ATTRIBUTE);

        if (instance != null && gravity < Trajectory.GRAVITY) {
            instance.addTransientModifier(new AttributeModifier(KEY, gravity / Trajectory.GRAVITY - 1,
                    AttributeModifier.Operation.MULTIPLY_SCALAR_1, EquipmentSlotGroup.ANY));
        }
    }

    static void reset(Player player) {

        AttributeInstance instance = player.getAttribute(ATTRIBUTE);

        if (instance != null) {
            instance.removeModifier(KEY);
        }
    }

}
