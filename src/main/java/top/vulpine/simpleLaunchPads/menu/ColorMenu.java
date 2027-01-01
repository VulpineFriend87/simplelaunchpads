package top.vulpine.simpleLaunchPads.menu;

import org.bukkit.DyeColor;
import org.bukkit.entity.Player;
import top.vulpine.commons.text.Colorize;
import top.vulpine.menus.MenuSession;
import top.vulpine.menus.MenuView;
import top.vulpine.menus.draw.Canvas;
import top.vulpine.menus.item.Placeholders;
import top.vulpine.simpleLaunchPads.SimpleLaunchPads;
import top.vulpine.simpleLaunchPads.config.Config;
import top.vulpine.simpleLaunchPads.effect.Colors;

import java.util.List;

/**
 * The colors of the particles to choose from.
 */
public final class ColorMenu extends MenuView<EffectMenu.Target> {

    private final SimpleLaunchPads plugin;

    public ColorMenu(SimpleLaunchPads plugin) {
        super(() -> plugin.getMenusFile().colors);
        this.plugin = plugin;
    }

    @Override
    protected void draw(Canvas canvas, MenuSession<EffectMenu.Target> session) {

        EffectMenu.Target target = session.data();
        String current = target.effect().color;

        canvas.placeholders()
                .set("place", PadPlaceholders.nameOf(plugin, target.place()))
                .set("color", Colors.nameOf(current));

        canvas.fill('c', List.of(DyeColor.values()), dye -> canvas
                .button(Colors.of(dye).equals(current) ? "chosen" : "color", Placeholders.create()
                        .set("name", Colors.nameOf(Colors.of(dye)))
                        .set("icon", dye.name() + "_DYE")
                        .markup("tag", "<" + Colors.of(dye) + ">"))
                .onClick(click -> set(click.player(), target, Colors.of(dye))));

        PadMenu.draw(canvas, 'R', "R", click -> set(click.player(), target, Colors.RAINBOW));
        PadMenu.draw(canvas, 'H', "H", click -> ask(click.player(), target));
    }

    private void set(Player player, EffectMenu.Target target, String color) {
        target.effect().color = color;
        plugin.getEffectMenu().save(player, target);
    }

    private void ask(Player player, EffectMenu.Target target) {

        Config.Messages messages = plugin.getConfiguration().messages;

        plugin.getPrompt().ask(player, messages.typeColor, (text, menu) -> {

            String color = Colors.parse(text);

            if (color == null) {
                player.sendMessage(Colorize.color(messages.invalidColor));
            } else {
                set(player, target, color);
            }

            plugin.getMenus().reopen(menu);
        });
    }

}
