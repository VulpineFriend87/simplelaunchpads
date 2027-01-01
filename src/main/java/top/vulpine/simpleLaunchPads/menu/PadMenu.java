package top.vulpine.simpleLaunchPads.menu;

import org.bukkit.entity.Player;
import top.vulpine.commons.text.Colorize;
import top.vulpine.menus.MenuSession;
import top.vulpine.menus.MenuView;
import top.vulpine.menus.draw.Canvas;
import top.vulpine.menus.draw.MenuClick;
import top.vulpine.simpleLaunchPads.SimpleLaunchPads;
import top.vulpine.simpleLaunchPads.config.Config;
import top.vulpine.simpleLaunchPads.launch.Launcher;
import top.vulpine.simpleLaunchPads.pad.Direction;
import top.vulpine.simpleLaunchPads.pad.Pad;
import top.vulpine.simpleLaunchPads.pad.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * The settings of a pad.
 */
public final class PadMenu extends MenuView<Pad> {

    private final SimpleLaunchPads plugin;

    public PadMenu(SimpleLaunchPads plugin) {
        super(() -> plugin.getMenusFile().pad);
        this.plugin = plugin;
    }

    @Override
    protected void draw(Canvas canvas, MenuSession<Pad> session) {

        Pad pad = session.data();
        Position position = pad.getPositions().get(0);
        Config.Messages messages = plugin.getConfiguration().messages;

        canvas.placeholders()
                .set("pad", pad.id)
                .set("world", pad.world)
                .set("x", position.x())
                .set("y", position.y())
                .set("z", position.z())
                .set("blocks", pad.getPositions().size())
                .set("direction", pad.direction == Direction.TARGET ? messages.directionTarget : messages.directionFree)
                .set("distance", String.format(Locale.ROOT, "%.1f", pad.distance))
                .set("height", String.format(Locale.ROOT, "%.0f", pad.height))
                .set("sound", pad.sound)
                .set("permission", "simplelaunchpads.pad." + pad.id);

        draw(canvas, 'E', "E", click -> {
            plugin.getMenus().close(click.player());
            plugin.getEditor().edit(click.player(), pad);
        });
        draw(canvas, 'K', "K", click -> {
            plugin.getMenus().close(click.player());
            plugin.getEditor().changeBlocks(click.player(), pad);
        });
        draw(canvas, 'S', "S", click -> changeSound(click, pad));
        draw(canvas, 'P', pad.permission ? "restricted" : "public", click -> togglePermission(click.player(), pad));
        draw(canvas, 'D', "D", click -> delete(click, pad));
    }

    private static void draw(Canvas canvas, char character, String item, Consumer<MenuClick> handler) {
        if (canvas.has(item)) {
            canvas.draw(character, canvas.button(item).onClick(handler));
        }
    }

    private void changeSound(MenuClick click, Pad pad) {

        List<String> sounds = new ArrayList<>(plugin.getConfiguration().launch.sounds);
        sounds.add(0, Launcher.DEFAULT_SOUND);
        sounds.add(Launcher.NO_SOUND);

        int next = sounds.indexOf(pad.sound) + (click.right() ? -1 : 1);

        pad.sound = sounds.get(Math.floorMod(next, sounds.size()));
        plugin.getPads().save(pad);

        plugin.getLauncher().playSound(click.player(), plugin.getLauncher().soundOf(pad));
        plugin.getMenus().refresh(click.player());
    }

    private void togglePermission(Player player, Pad pad) {
        pad.permission = !pad.permission;
        plugin.getPads().save(pad);
        plugin.getMenus().refresh(player);
    }

    private void delete(MenuClick click, Pad pad) {

        if (!click.shift()) {
            return;
        }

        plugin.getPads().delete(pad);
        plugin.getFeedback().delete(click.player());
        click.player().sendMessage(Colorize.color(plugin.getConfiguration().messages.padDeleted
                .replace("%pad%", String.valueOf(pad.id))));
        plugin.getMenus().back(click.player());
    }

}
