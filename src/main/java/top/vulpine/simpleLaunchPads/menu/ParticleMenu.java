package top.vulpine.simpleLaunchPads.menu;

import org.bukkit.entity.Player;
import top.vulpine.menus.MenuSession;
import top.vulpine.menus.MenuView;
import top.vulpine.menus.draw.Canvas;
import top.vulpine.menus.item.Placeholders;
import top.vulpine.simpleLaunchPads.SimpleLaunchPads;
import top.vulpine.simpleLaunchPads.effect.Effect;
import top.vulpine.simpleLaunchPads.effect.Particles;

/**
 * The particles to choose from.
 */
public final class ParticleMenu extends MenuView<ParticleMenu.Listing> {

    static final String DEFAULT_ICON = "FIREWORK_STAR";

    private final SimpleLaunchPads plugin;

    /**
     * @param target what to choose for
     * @param search the words to look for, or null for every particle
     */
    public record Listing(EffectMenu.Target target, String search) {
    }

    public ParticleMenu(SimpleLaunchPads plugin) {
        super(() -> plugin.getMenusFile().particleList);
        this.plugin = plugin;
    }

    @Override
    protected void draw(Canvas canvas, MenuSession<Listing> session) {

        EffectMenu.Target target = session.data().target();
        String search = session.data().search();
        Effect effect = target.effect();

        canvas.placeholders().set("title", search == null ? PadPlaceholders.nameOf(plugin, target.place()) : search);

        canvas.fill('p', search == null ? Particles.all() : Particles.search(search), entry -> canvas
                .button(entry.key().equals(effect.particle) ? "chosen" : "particle", Placeholders.create()
                        .set("name", entry.name())
                        .set("icon", entry.icon() == null ? DEFAULT_ICON : entry.icon()))
                .onClick(click -> {
                    effect.particle = entry.key();
                    plugin.getEffectMenu().save(click.player(), target);
                }));

        PadMenu.draw(canvas, 'F', "F", click -> search(click.player(), target));
    }

    private void search(Player player, EffectMenu.Target target) {
        plugin.getPrompt().ask(player, plugin.getConfiguration().messages.typeSearch, (text, menu) ->
                plugin.getMenus().open(player, this, new Listing(target, text), menu));
    }

}
