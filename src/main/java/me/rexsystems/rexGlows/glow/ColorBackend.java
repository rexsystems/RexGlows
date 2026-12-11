package me.rexsystems.rexGlows.glow;

import me.rexsystems.rexGlows.color.GlowColor;
import org.bukkit.entity.Player;

/**
 * Puts a player's glow color on screen. The glow outline itself is the
 * vanilla glowing flag; its color is the color of the player's scoreboard team.
 * A backend decides who owns that team.
 */
public interface ColorBackend {

    String name();

    void apply(Player player, GlowColor color);

    void clear(Player player);

    /** Called after a player joins, so their own view can be fixed up. */
    default void viewerJoined(Player viewer) {
    }

    void shutdown();
}
