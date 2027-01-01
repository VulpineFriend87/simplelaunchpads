package top.vulpine.simpleLaunchPads.menu;

import top.vulpine.menus.MenuSession;
import top.vulpine.menus.MenuView;
import top.vulpine.menus.draw.Canvas;
import top.vulpine.menus.item.Placeholders;
import top.vulpine.simpleLaunchPads.SimpleLaunchPads;

/**
 * The list of the pads.
 */
public final class PadsMenu extends MenuView<Void> {

    private final SimpleLaunchPads plugin;

    public PadsMenu(SimpleLaunchPads plugin) {
        super(() -> plugin.getMenusFile().pads);
        this.plugin = plugin;
    }

    @Override
    protected void draw(Canvas canvas, MenuSession<Void> session) {
        canvas.fill('p', plugin.getPads().all(), pad -> canvas
                .button("pad", Placeholders.create()
                        .set("pad", pad.id)
                        .set("world", pad.world)
                        .set("x", pad.getPositions().get(0).x())
                        .set("y", pad.getPositions().get(0).y())
                        .set("z", pad.getPositions().get(0).z())
                        .set("blocks", pad.getPositions().size()))
                .onClick(click -> plugin.getMenus().open(click.player(), plugin.getPadMenu(), pad)));
    }

}
