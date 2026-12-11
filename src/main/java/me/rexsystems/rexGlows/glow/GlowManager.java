package me.rexsystems.rexGlows.glow;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import me.rexsystems.rexGlows.RexGlows;
import me.rexsystems.rexGlows.color.GlowChoice;
import me.rexsystems.rexGlows.color.GlowColor;
import me.rexsystems.rexGlows.color.RainbowCycle;
import me.rexsystems.rexGlows.config.Settings;
import me.rexsystems.rexGlows.util.SchedulerUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.permissions.Permissible;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps the glow choice of every online player and puts it on screen.
 */
public final class GlowManager {

    private final RexGlows plugin;
    private final GlowStore store;
    private final Map<UUID, GlowChoice> choices = new ConcurrentHashMap<>();
    private volatile ColorBackend backend;
    private volatile RainbowCycle rainbow;
    private ScheduledTask rainbowTask;
    private ScheduledTask syncTask;

    public GlowManager(RexGlows plugin, GlowStore store, ColorBackend backend) {
        this.plugin = plugin;
        this.store = store;
        this.backend = backend;
        this.rainbow = new RainbowCycle(plugin.settings().rainbowColors());
    }

    public void start() {
        Settings settings = plugin.settings();
        rainbow = new RainbowCycle(settings.rainbowColors());
        rainbowTask = SchedulerUtils.runSyncTimer(plugin, this::stepRainbow,
                settings.rainbowIntervalTicks(), settings.rainbowIntervalTicks());
        if (backend instanceof ScoreboardTeamBackend teams) {
            syncTask = SchedulerUtils.runSyncTimer(plugin, teams::syncAll, 100L, 100L);
        }
    }

    public void stop() {
        if (rainbowTask != null) {
            rainbowTask.cancel();
            rainbowTask = null;
        }
        if (syncTask != null) {
            syncTask.cancel();
            syncTask = null;
        }
    }

    public ColorBackend backend() {
        return backend;
    }

    /** Swaps the backend after a reload. Clears the old one first so nothing is left behind. */
    public void replaceBackend(ColorBackend next) {
        stop();
        ColorBackend old = this.backend;
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (choices.containsKey(player.getUniqueId())) {
                old.clear(player);
            }
        }
        old.shutdown();
        this.backend = next;
        start();
        reapplyAll();
    }

    public GlowChoice choice(UUID uuid) {
        return choices.get(uuid);
    }

    /** The color currently on screen, or null when the player is not glowing. */
    public GlowColor shownColor(UUID uuid) {
        GlowChoice choice = choices.get(uuid);
        if (choice == null) {
            return null;
        }
        return choice.rainbow() ? rainbow.current() : choice.color();
    }

    public boolean canUse(Permissible who, GlowChoice choice) {
        if (choice.rainbow()) {
            return who.hasPermission("rexglows.rainbow");
        }
        return who.hasPermission(choice.color().permission()) || who.hasPermission("rexglows.color.*");
    }

    public boolean available(GlowChoice choice) {
        Settings settings = plugin.settings();
        return choice.rainbow() ? settings.gui().rainbowEnabled() : settings.enabled(choice.color());
    }

    /** Sets or clears (null) a player's glow and saves it. */
    public void set(Player player, GlowChoice choice) {
        if (choice == null) {
            choices.remove(player.getUniqueId());
        } else {
            choices.put(player.getUniqueId(), choice);
        }
        SchedulerUtils.runForPlayer(plugin, player, () -> {
            store.save(player, choice);
            show(player);
        });
    }

    /** Loads the saved glow when a player joins. Runs on the player's thread. */
    public void load(Player player) {
        Settings settings = plugin.settings();
        backend.viewerJoined(player);
        if (!settings.restoreOnJoin()) {
            return;
        }
        GlowChoice saved = store.load(player).orElse(null);
        if (saved == null) {
            return;
        }
        if (!available(saved) || (settings.recheckPermissionOnJoin() && !canUse(player, saved))) {
            store.save(player, null);
            player.setGlowing(false);
            return;
        }
        choices.put(player.getUniqueId(), saved);
        // TAB loads players a moment after join; its load event also calls reapply.
        SchedulerUtils.runForPlayerLater(plugin, player, () -> show(player), 5L);
    }

    public void unload(Player player) {
        if (choices.remove(player.getUniqueId()) != null) {
            backend.clear(player);
        }
    }

    /** Puts the glow back after respawn, world change, or a TAB reload. */
    public void reapply(Player player) {
        if (choices.containsKey(player.getUniqueId())) {
            SchedulerUtils.runForPlayerLater(plugin, player, () -> show(player), 1L);
        }
    }

    public void reapplyAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            reapply(player);
        }
    }

    /** Removes every glow from the screen, used on shutdown. Saved choices stay. */
    public void hideAll() {
        stop();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (choices.containsKey(player.getUniqueId())) {
                try {
                    player.setGlowing(false);
                } catch (Throwable ignored) {
                    // Folia may refuse this off the player's thread during shutdown.
                }
                backend.clear(player);
            }
        }
        choices.clear();
        backend.shutdown();
    }

    /** Must run on the player's thread. */
    private void show(Player player) {
        if (!player.isOnline()) {
            return;
        }
        GlowChoice choice = choices.get(player.getUniqueId());
        boolean blocked = plugin.settings().worldDisabled(player.getWorld().getName());
        if (choice == null || blocked) {
            player.setGlowing(false);
            backend.clear(player);
            return;
        }
        GlowColor color = choice.rainbow() ? rainbow.current() : choice.color();
        backend.apply(player, color);
        player.setGlowing(true);
    }

    private void stepRainbow() {
        GlowColor color = rainbow.advance();
        for (Map.Entry<UUID, GlowChoice> entry : choices.entrySet()) {
            if (!entry.getValue().rainbow()) {
                continue;
            }
            Player player = Bukkit.getPlayer(entry.getKey());
            if (player == null || plugin.settings().worldDisabled(player.getWorld().getName())) {
                continue;
            }
            backend.apply(player, color);
        }
    }
}
