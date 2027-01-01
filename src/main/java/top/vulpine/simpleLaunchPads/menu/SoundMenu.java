package top.vulpine.simpleLaunchPads.menu;

import org.bukkit.entity.Player;
import top.vulpine.menus.MenuSession;
import top.vulpine.menus.MenuView;
import top.vulpine.menus.draw.Button;
import top.vulpine.menus.draw.Canvas;
import top.vulpine.menus.draw.MenuClick;
import top.vulpine.simpleLaunchPads.SimpleLaunchPads;
import top.vulpine.simpleLaunchPads.pad.Pad;
import top.vulpine.simpleLaunchPads.sound.LaunchSound;
import top.vulpine.simpleLaunchPads.sound.Sounds;
import top.vulpine.simpleLaunchPads.util.Names;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The sound of a pad: the categories to choose from, the volume and the pitch.
 */
public final class SoundMenu extends MenuView<Pad> {

    private static final String SUGGESTED = "suggested";

    private static final float MIN_VOLUME = 0.1f;

    private static final float MAX_VOLUME = 1;

    private static final float MIN_PITCH = 0.5f;

    private static final float MAX_PITCH = 2;

    private final SimpleLaunchPads plugin;

    public SoundMenu(SimpleLaunchPads plugin) {
        super(() -> plugin.getMenusFile().sound);
        this.plugin = plugin;
    }

    @Override
    protected void draw(Canvas canvas, MenuSession<Pad> session) {

        Pad pad = session.data();
        List<String> categories = new ArrayList<>(List.of(SUGGESTED));

        for (Sounds.Category category : Sounds.Category.values()) {
            categories.add(category.name().toLowerCase(Locale.ROOT));
        }

        PadPlaceholders.sound(plugin, canvas.placeholders(), pad);

        canvas.fill('c', categories, category -> category(canvas, category, pad));

        PadMenu.draw(canvas, 'C', "C", click -> {
            plugin.getSound().preview(click.player(), plugin.getSound().of(pad), pad);
            plugin.getFeedback().mute(click.player());
        });
        PadMenu.draw(canvas, 'D', "D", click -> set(click.player(), pad, LaunchSound.DEFAULT));
        PadMenu.draw(canvas, 'N', "N", click -> set(click.player(), pad, LaunchSound.NONE));
        PadMenu.draw(canvas, 'F', "F", click -> search(click.player(), pad));
        PadMenu.draw(canvas, 'V', "V", click -> {
            pad.volume = step(pad.volume, click, MIN_VOLUME, MAX_VOLUME);
            plugin.getFeedback().value(click.player(), pad.volume, MIN_VOLUME, MAX_VOLUME, click.right());
            save(click.player(), pad);
        });
        PadMenu.draw(canvas, 'P', "P", click -> {
            pad.pitch = step(pad.pitch, click, MIN_PITCH, MAX_PITCH);
            plugin.getFeedback().value(click.player(), pad.pitch, MIN_PITCH, MAX_PITCH, click.right());
            save(click.player(), pad);
        });
    }

    private Button category(Canvas canvas, String category, Pad pad) {

        Button button = canvas.button(category);
        String title = Names.of(category);

        return button.onClick(click -> plugin.getMenus().open(click.player(), plugin.getSoundListMenu(),
                new SoundListMenu.Listing(pad, title, category.equals(SUGGESTED)
                        ? suggested()
                        : plugin.getSounds().in(Sounds.Category.valueOf(category.toUpperCase(Locale.ROOT))))));
    }

    private List<Sounds.Entry> suggested() {
        return plugin.getConfiguration().launch.sounds.stream()
                .<Sounds.Entry>map(Sounds.Single::of)
                .toList();
    }

    private void search(Player player, Pad pad) {
        plugin.getPrompt().ask(player, plugin.getConfiguration().messages.typeSearch, (text, menu) ->
                plugin.getMenus().open(player, plugin.getSoundListMenu(),
                        new SoundListMenu.Listing(pad, text, plugin.getSounds().search(text)), menu));
    }

    private void set(Player player, Pad pad, String sound) {
        pad.sound = sound;
        save(player, pad);
    }

    private void save(Player player, Pad pad) {
        plugin.getPads().update(pad);
        plugin.getSound().preview(player, plugin.getSound().of(pad), pad);
        plugin.getMenus().refresh(player);
    }

    private static float step(float value, MenuClick click, float min, float max) {

        float next = Math.round(value * 10 + (click.right() ? -1 : 1)) / 10f;

        return Math.max(min, Math.min(next, max));
    }

}
