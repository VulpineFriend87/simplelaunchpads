package top.vulpine.simpleLaunchPads.util;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import top.vulpine.commons.text.Colorize;
import top.vulpine.menus.MenuSession;
import top.vulpine.simpleLaunchPads.SimpleLaunchPads;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;

/**
 * Asks players in a menu to type something in chat.
 */
public class ChatPrompt implements Listener {

    /** How long an answer is waited for, in nanoseconds. */
    private static final long TIMEOUT = TimeUnit.SECONDS.toNanos(60);

    private static final String CANCEL = "cancel";

    private final SimpleLaunchPads plugin;

    private final Map<UUID, Question> questions = new ConcurrentHashMap<>();

    private record Question(MenuSession<?> menu, BiConsumer<String, MenuSession<?>> answer, long time) {
    }

    public ChatPrompt(SimpleLaunchPads plugin) {
        this.plugin = plugin;
    }

    /**
     * Closes the menu of a player and waits for an answer.
     *
     * @param player the player
     * @param question the question
     * @param answer receives the answer and the menu the player was in, which opens again on a cancel
     */
    public void ask(Player player, String question, BiConsumer<String, MenuSession<?>> answer) {
        plugin.getMenus().current(player).ifPresent(menu -> {
            questions.put(player.getUniqueId(), new Question(menu, answer, System.nanoTime()));
            plugin.getMenus().close(player);
            player.sendMessage(Colorize.color(question));
        });
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncChatEvent event) {

        Player player = event.getPlayer();
        Question question = questions.remove(player.getUniqueId());

        if (question == null || System.nanoTime() - question.time() > TIMEOUT) {
            return;
        }

        event.setCancelled(true);

        String text = PlainTextComponentSerializer.plainText().serialize(event.message()).trim();

        plugin.getScheduler().runAtEntity(player, task -> {
            if (text.equalsIgnoreCase(CANCEL)) {
                plugin.getMenus().reopen(question.menu());
            } else {
                question.answer().accept(text, question.menu());
            }
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        questions.remove(event.getPlayer().getUniqueId());
    }

}
