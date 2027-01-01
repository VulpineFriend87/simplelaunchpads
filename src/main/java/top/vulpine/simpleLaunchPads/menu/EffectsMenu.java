package top.vulpine.simpleLaunchPads.menu;

import top.vulpine.menus.MenuSession;
import top.vulpine.menus.MenuView;
import top.vulpine.menus.draw.Canvas;
import top.vulpine.simpleLaunchPads.SimpleLaunchPads;
import top.vulpine.simpleLaunchPads.effect.Place;
import top.vulpine.simpleLaunchPads.pad.Pad;

/**
 * The particles of a pad: on its blocks, at the launch and in flight.
 */
public final class EffectsMenu extends MenuView<Pad> {

    private final SimpleLaunchPads plugin;

    public EffectsMenu(SimpleLaunchPads plugin) {
        super(() -> plugin.getMenusFile().particles);
        this.plugin = plugin;
    }

    @Override
    protected void draw(Canvas canvas, MenuSession<Pad> session) {

        Pad pad = session.data();

        canvas.placeholders().set("pad", pad.id);

        draw(canvas, 'O', pad, Place.BLOCK);
        draw(canvas, 'L', pad, Place.LAUNCH);
        draw(canvas, 'T', pad, Place.FLIGHT);

        PadMenu.draw(canvas, 'Y', "Y", click -> plugin.getMenus().open(click.player(), plugin.getStyleMenu(), pad));
        PadMenu.draw(canvas, 'W', "W", click -> plugin.getEffects().preview(click.player(), pad, null));
    }

    private void draw(Canvas canvas, char character, Pad pad, Place place) {

        String item = String.valueOf(character);

        if (canvas.has(item)) {
            canvas.draw(character, canvas.button(item, PadPlaceholders.effect(pad.effects.at(place)))
                    .onClick(click -> plugin.getMenus().open(click.player(), plugin.getEffectMenu(),
                            new EffectMenu.Target(pad, place))));
        }
    }

}
