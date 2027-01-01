package top.vulpine.simpleLaunchPads.menu;

import org.bukkit.entity.Player;
import top.vulpine.menus.MenuSession;
import top.vulpine.menus.MenuView;
import top.vulpine.menus.draw.Canvas;
import top.vulpine.menus.item.Placeholders;
import top.vulpine.simpleLaunchPads.SimpleLaunchPads;
import top.vulpine.simpleLaunchPads.effect.Effects;
import top.vulpine.simpleLaunchPads.pad.Pad;

import java.util.List;

/**
 * The ready-made particles to choose from.
 */
public final class StyleMenu extends MenuView<Pad> {

    private final SimpleLaunchPads plugin;

    public StyleMenu(SimpleLaunchPads plugin) {
        super(() -> plugin.getMenusFile().styles);
        this.plugin = plugin;
    }

    @Override
    protected void draw(Canvas canvas, MenuSession<Pad> session) {

        Pad pad = session.data();

        canvas.placeholders().set("pad", pad.id);

        canvas.fill('s', List.copyOf(plugin.getStyles().styles.values()), style -> canvas
                .button("style", Placeholders.create().set("name", style.name).set("icon", style.icon))
                .onClick(click -> set(click.player(), pad, style.effects.copy())));

        PadMenu.draw(canvas, 'N', "N", click -> set(click.player(), pad, new Effects()));
    }

    private void set(Player player, Pad pad, Effects effects) {
        pad.effects = effects;
        plugin.getPads().update(pad);
        plugin.getEffects().preview(player, pad, null);
    }

}
