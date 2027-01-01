package top.vulpine.simpleLaunchPads.menu;

import org.bukkit.entity.Player;
import top.vulpine.menus.MenuSession;
import top.vulpine.menus.MenuView;
import top.vulpine.menus.draw.Button;
import top.vulpine.menus.draw.Canvas;
import top.vulpine.menus.draw.MenuClick;
import top.vulpine.menus.item.Placeholders;
import top.vulpine.simpleLaunchPads.SimpleLaunchPads;
import top.vulpine.simpleLaunchPads.pad.Pad;
import top.vulpine.simpleLaunchPads.sound.Sounds;

import java.util.List;

/**
 * A list of sounds to listen to and choose from.
 */
public final class SoundListMenu extends MenuView<SoundListMenu.Listing> {

    private final SimpleLaunchPads plugin;

    /**
     * @param pad the pad to choose for
     * @param title the title of the menu
     * @param entries the sounds and the groups of sounds
     */
    public record Listing(Pad pad, String title, List<? extends Sounds.Entry> entries) {
    }

    public SoundListMenu(SimpleLaunchPads plugin) {
        super(() -> plugin.getMenusFile().soundList);
        this.plugin = plugin;
    }

    @Override
    protected void draw(Canvas canvas, MenuSession<Listing> session) {

        Listing listing = session.data();

        canvas.placeholders().set("title", listing.title());
        canvas.fill('s', List.<Sounds.Entry>copyOf(listing.entries()), entry -> switch (entry) {
            case Sounds.Group group -> group(canvas, group, listing.pad());
            case Sounds.Single sound -> sound(canvas, sound, listing.pad());
        });
    }

    private Button group(Canvas canvas, Sounds.Group group, Pad pad) {
        return canvas.button("group", Placeholders.create()
                        .set("name", group.name())
                        .set("icon", group.icon())
                        .set("sounds", group.sounds().size()))
                .onClick(click -> plugin.getMenus().open(click.player(), this,
                        new Listing(pad, group.name(), group.sounds())));
    }

    private Button sound(Canvas canvas, Sounds.Single sound, Pad pad) {
        return canvas.button(sound.key().equals(pad.sound) ? "chosen" : "sound", Placeholders.create()
                        .set("name", sound.name())
                        .set("icon", sound.icon()))
                .onClick(click -> click(click, sound, pad));
    }

    private void click(MenuClick click, Sounds.Single sound, Pad pad) {

        Player player = click.player();

        plugin.getSound().preview(player, sound.key(), pad);

        if (click.right()) {
            plugin.getFeedback().mute(player);
        } else {
            pad.sound = sound.key();
            plugin.getPads().update(pad);
            plugin.getMenus().refresh(player);
        }
    }

}
