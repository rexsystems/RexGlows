package me.rexsystems.rexGlows.glow;

import me.rexsystems.rexGlows.RexGlows;
import me.rexsystems.rexGlows.color.GlowColor;
import me.rexsystems.rexGlows.util.SchedulerUtils;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Used when TAB is not installed, or its nametag feature is off.
 * Keeps one team per color on the main scoreboard and on every custom
 * scoreboard a player is looking at, so the color shows for every viewer.
 */
public final class ScoreboardTeamBackend implements ColorBackend {

    private static final String TEAM_PREFIX = "rexglow_";

    private final RexGlows plugin;
    private final Map<UUID, Entry> entries = new ConcurrentHashMap<>();
    private volatile boolean broken;

    private record Entry(String name, GlowColor color) {
    }

    public ScoreboardTeamBackend(RexGlows plugin) {
        this.plugin = plugin;
    }

    @Override
    public String name() {
        return "scoreboard teams";
    }

    @Override
    public void apply(Player player, GlowColor color) {
        String name = player.getName();
        entries.put(player.getUniqueId(), new Entry(name, color));
        SchedulerUtils.runSync(plugin, () -> guarded(() -> {
            for (Scoreboard board : boards()) {
                put(board, name, color);
            }
        }));
    }

    @Override
    public void clear(Player player) {
        Entry entry = entries.remove(player.getUniqueId());
        String name = entry == null ? player.getName() : entry.name();
        SchedulerUtils.runSync(plugin, () -> guarded(() -> {
            for (Scoreboard board : boards()) {
                remove(board, name);
            }
        }));
    }

    @Override
    public void viewerJoined(Player viewer) {
        SchedulerUtils.runSyncLater(plugin, () -> guarded(this::syncAll), 20L);
    }

    /** Custom scoreboards from other plugins may appear at any time, so this runs now and then. */
    public void syncAll() {
        guarded(() -> {
            for (Scoreboard board : boards()) {
                for (Entry entry : entries.values()) {
                    put(board, entry.name(), entry.color());
                }
            }
        });
    }

    @Override
    public void shutdown() {
        entries.clear();
        if (broken) {
            return;
        }
        try {
            for (Scoreboard board : boards()) {
                for (GlowColor color : GlowColor.values()) {
                    Team team = board.getTeam(TEAM_PREFIX + color.code());
                    if (team != null) {
                        team.unregister();
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private void put(Scoreboard board, String name, GlowColor color) {
        Team target = team(board, color);
        if (target.hasEntry(name)) {
            return;
        }
        remove(board, name);
        target.addEntry(name);
    }

    private void remove(Scoreboard board, String name) {
        Team current = board.getEntryTeam(name);
        if (current != null && current.getName().startsWith(TEAM_PREFIX)) {
            current.removeEntry(name);
        }
    }

    private Team team(Scoreboard board, GlowColor color) {
        String teamName = TEAM_PREFIX + color.code();
        Team team = board.getTeam(teamName);
        if (team == null) {
            team = board.registerNewTeam(teamName);
        }
        NamedTextColor named = NamedTextColor.NAMES.value(color.id());
        if (named != null && !named.equals(safeColor(team))) {
            team.color(named);
        }
        return team;
    }

    private static NamedTextColor safeColor(Team team) {
        try {
            return team.hasColor() ? (NamedTextColor) team.color() : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private Set<Scoreboard> boards() {
        Set<Scoreboard> boards = new LinkedHashSet<>();
        boards.add(Bukkit.getScoreboardManager().getMainScoreboard());
        for (Player online : Bukkit.getOnlinePlayers()) {
            boards.add(online.getScoreboard());
        }
        return boards;
    }

    private void guarded(Runnable action) {
        if (broken) {
            return;
        }
        try {
            action.run();
        } catch (UnsupportedOperationException failure) {
            broken = true;
            plugin.getLogger().warning("This server does not allow scoreboard teams from plugins"
                    + (SchedulerUtils.isFolia() ? " (Folia)" : "")
                    + ". Players will glow white. Install TAB to get glow colors.");
        }
    }
}
