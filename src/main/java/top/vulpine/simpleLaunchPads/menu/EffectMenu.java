package top.vulpine.simpleLaunchPads.menu;

import org.bukkit.entity.Player;
import top.vulpine.menus.MenuSession;
import top.vulpine.menus.MenuView;
import top.vulpine.menus.draw.Canvas;
import top.vulpine.simpleLaunchPads.SimpleLaunchPads;
import top.vulpine.simpleLaunchPads.effect.Effect;
import top.vulpine.simpleLaunchPads.effect.Particles;
import top.vulpine.simpleLaunchPads.effect.Place;
import top.vulpine.simpleLaunchPads.effect.Shape;
import top.vulpine.simpleLaunchPads.pad.Pad;

/**
 * The particle, the color, the shape and the amount of one effect of a pad.
 */
public final class EffectMenu extends MenuView<EffectMenu.Target> {

    private static final int MAX_AMOUNT = 10;

    private final SimpleLaunchPads plugin;

    /**
     * @param pad the pad
     * @param place which of its particles
     */
    public record Target(Pad pad, Place place) {

        Effect effect() {
            return pad.effects.at(place);
        }

    }

    public EffectMenu(SimpleLaunchPads plugin) {
        super(() -> plugin.getMenusFile().effect);
        this.plugin = plugin;
    }

    @Override
    protected void draw(Canvas canvas, MenuSession<Target> session) {

        Target target = session.data();
        Effect effect = target.effect();
        Particles.Entry entry = Particles.find(effect.particle);

        canvas.placeholders()
                .and(PadPlaceholders.effect(effect))
                .set("pad", target.pad().id)
                .set("place", PadPlaceholders.nameOf(plugin, target.place()));

        PadMenu.draw(canvas, 'P', "P", click ->
                plugin.getMenus().open(click.player(), plugin.getParticleMenu(), new ParticleMenu.Listing(target, null)));

        if (entry != null && entry.isColored()) {
            PadMenu.draw(canvas, 'C', "C", click ->
                    plugin.getMenus().open(click.player(), plugin.getColorMenu(), target));
        } else {
            PadMenu.draw(canvas, 'C', "no_color", click -> {
            });
        }

        PadMenu.draw(canvas, 'S', "S", click -> {
            Shape[] shapes = Shape.values();
            effect.shape = shapes[Math.floorMod(effect.shape.ordinal() + (click.right() ? -1 : 1), shapes.length)];
            save(click.player(), target);
        });
        PadMenu.draw(canvas, 'A', "A", click -> {
            effect.amount = Math.max(1, Math.min(effect.amount + (click.right() ? -1 : 1), MAX_AMOUNT));
            save(click.player(), target);
        });
        PadMenu.draw(canvas, 'N', "N", click -> {
            effect.particle = Particles.NONE;
            save(click.player(), target);
        });
    }

    /** Saves the pad, draws the menu again and shows the particles. */
    void save(Player player, Target target) {
        plugin.getPads().update(target.pad());
        plugin.getMenus().refresh(player);
        plugin.getEffects().preview(player, target.pad(), target.place());
    }

}
