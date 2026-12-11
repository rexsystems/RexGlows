package me.rexsystems.rexGlows.hook;

import me.neznamy.tab.api.TabAPI;
import me.neznamy.tab.api.TabPlayer;
import me.neznamy.tab.api.event.EventBus;
import me.neznamy.tab.api.event.EventHandler;
import me.neznamy.tab.api.event.player.PlayerLoadEvent;
import me.neznamy.tab.api.event.plugin.TabLoadEvent;
import me.neznamy.tab.api.nametag.NameTagManager;
import me.neznamy.tab.api.placeholder.PlaceholderManager;
import me.neznamy.tab.api.tablist.TabListFormatManager;
import me.rexsystems.rexGlows.RexGlows;
import me.rexsystems.rexGlows.color.GlowColor;
import me.rexsystems.rexGlows.color.PrefixComposer;
import me.rexsystems.rexGlows.glow.ColorBackend;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

/**
 * Glow colors through TAB.
 *
 * <p>TAB owns every scoreboard team while its nametag feature is on and blocks
 * other plugins from adding players to teams. The team color is the glow color,
 * and TAB takes the team color from the last color in the player's nametag prefix.
 * So in API mode RexGlows asks TAB to show the player's normal prefix with the glow
 * color code added at the end. TAB keeps its sorting, prefixes and placeholders.</p>
 *
 * <p>In placeholder mode RexGlows does not touch the prefix. The server owner puts
 * {@code %rexglows_color_code%} at the end of tagprefix in TAB's groups.yml instead.</p>
 *
 * <p>TAB forgets API changes when it reloads or a player reconnects, so the color
 * is put back on {@link PlayerLoadEvent} and {@link TabLoadEvent}.</p>
 */
public final class TabBridge implements ColorBackend {

    private static final String CODE_PLACEHOLDER = "%rexglows_color_code%";
    private static final String COLOR_PLACEHOLDER = "%rexglows_color%";

    private final RexGlows plugin;
    private final ColorBackend fallback;
    private final boolean placeholderMode;
    private final boolean colorTablistName;
    private final EventHandler<PlayerLoadEvent> playerLoad;
    private final EventHandler<TabLoadEvent> tabLoad;

    public TabBridge(RexGlows plugin, ColorBackend fallback, boolean placeholderMode, boolean colorTablistName) {
        this.plugin = plugin;
        this.fallback = fallback;
        this.placeholderMode = placeholderMode;
        this.colorTablistName = colorTablistName;
        this.playerLoad = event -> reapply(event.getPlayer().getUniqueId());
        this.tabLoad = event -> {
            registerPlaceholders();
            plugin.glows().reapplyAll();
        };
        EventBus bus = TabAPI.getInstance().getEventBus();
        if (bus != null) {
            bus.register(PlayerLoadEvent.class, playerLoad);
            bus.register(TabLoadEvent.class, tabLoad);
        }
        registerPlaceholders();
        if (TabAPI.getInstance().getNameTagManager() == null) {
            plugin.getLogger().warning("TAB is installed but its nametag (scoreboard-teams) feature is off. "
                    + "Using RexGlows' own teams.");
        }
    }

    @Override
    public String name() {
        return placeholderMode ? "TAB (placeholder)" : "TAB (API)";
    }

    @Override
    public void apply(Player player, GlowColor color) {
        NameTagManager nameTags = TabAPI.getInstance().getNameTagManager();
        if (nameTags == null) {
            fallback.apply(player, color);
            return;
        }
        TabPlayer tabPlayer = TabAPI.getInstance().getPlayer(player.getUniqueId());
        if (tabPlayer == null || !tabPlayer.isLoaded()) {
            // PlayerLoadEvent puts the color on once TAB has loaded the player.
            return;
        }
        if (placeholderMode) {
            refreshPlaceholders(tabPlayer);
            return;
        }
        nameTags.setPrefix(tabPlayer, PrefixComposer.withGlow(nameTags.getOriginalRawPrefix(tabPlayer), color));
        TabListFormatManager tabList = TabAPI.getInstance().getTabListFormatManager();
        if (colorTablistName && tabList != null) {
            tabList.setPrefix(tabPlayer, PrefixComposer.withGlow(tabList.getOriginalRawPrefix(tabPlayer), color));
        }
    }

    @Override
    public void clear(Player player) {
        NameTagManager nameTags = TabAPI.getInstance().getNameTagManager();
        if (nameTags == null) {
            fallback.clear(player);
            return;
        }
        TabPlayer tabPlayer = TabAPI.getInstance().getPlayer(player.getUniqueId());
        if (tabPlayer == null || !tabPlayer.isLoaded()) {
            return;
        }
        if (placeholderMode) {
            refreshPlaceholders(tabPlayer);
            return;
        }
        nameTags.setPrefix(tabPlayer, null);
        TabListFormatManager tabList = TabAPI.getInstance().getTabListFormatManager();
        if (tabList != null) {
            tabList.setPrefix(tabPlayer, null);
        }
    }

    @Override
    public void viewerJoined(Player viewer) {
        fallback.viewerJoined(viewer);
    }

    @Override
    public void shutdown() {
        try {
            EventBus bus = TabAPI.getInstance().getEventBus();
            if (bus != null) {
                bus.unregister(playerLoad);
                bus.unregister(tabLoad);
            }
            PlaceholderManager placeholders = TabAPI.getInstance().getPlaceholderManager();
            placeholders.unregisterPlaceholder(CODE_PLACEHOLDER);
            placeholders.unregisterPlaceholder(COLOR_PLACEHOLDER);
        } catch (Throwable ignored) {
        }
        fallback.shutdown();
    }

    private void reapply(UUID uuid) {
        Player player = Bukkit.getPlayer(uuid);
        if (player != null) {
            plugin.glows().reapply(player);
        }
    }

    /**
     * TAB's own copy of the placeholders, so {@code %rexglows_color_code%} works in
     * TAB's groups.yml even without PlaceholderAPI.
     */
    private void registerPlaceholders() {
        try {
            PlaceholderManager placeholders = TabAPI.getInstance().getPlaceholderManager();
            int refresh = (int) Math.max(50L, Math.min(1000L, plugin.settings().rainbowIntervalTicks() * 50L));
            placeholders.registerPlayerPlaceholder(CODE_PLACEHOLDER, refresh, tabPlayer -> {
                GlowColor color = plugin.glows().shownColor(tabPlayer.getUniqueId());
                return color == null ? "" : color.ampersandCode();
            });
            placeholders.registerPlayerPlaceholder(COLOR_PLACEHOLDER, refresh, tabPlayer -> {
                GlowColor color = plugin.glows().shownColor(tabPlayer.getUniqueId());
                return color == null ? "" : color.id();
            });
        } catch (Throwable failure) {
            plugin.getLogger().warning("Could not register TAB placeholders: " + failure.getMessage());
        }
    }

    private void refreshPlaceholders(TabPlayer tabPlayer) {
        try {
            PlaceholderManager placeholders = TabAPI.getInstance().getPlaceholderManager();
            if (placeholders.getPlaceholder(CODE_PLACEHOLDER) instanceof me.neznamy.tab.api.placeholder.PlayerPlaceholder code) {
                code.update(tabPlayer);
            }
            if (placeholders.getPlaceholder(COLOR_PLACEHOLDER) instanceof me.neznamy.tab.api.placeholder.PlayerPlaceholder id) {
                id.update(tabPlayer);
            }
        } catch (Throwable ignored) {
        }
    }
}
