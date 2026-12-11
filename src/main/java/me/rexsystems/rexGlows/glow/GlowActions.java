package me.rexsystems.rexGlows.glow;

import me.rexsystems.rexGlows.RexGlows;
import me.rexsystems.rexGlows.color.GlowChoice;
import me.rexsystems.rexGlows.config.Settings;
import me.rexsystems.rexGlows.util.Messages;
import org.bukkit.entity.Player;

import java.util.Map;

/** The player-facing steps shared by the menu and the commands, with their messages. */
public final class GlowActions {

    private final RexGlows plugin;

    public GlowActions(RexGlows plugin) {
        this.plugin = plugin;
    }

    public String displayName(GlowChoice choice) {
        Settings settings = plugin.settings();
        return choice.rainbow() ? settings.messages().getOrDefault("rainbow-name", "rainbow")
                : settings.colorName(choice.color());
    }

    /** Returns true when the glow changed. */
    public boolean select(Player player, GlowChoice choice) {
        Settings settings = plugin.settings();
        GlowManager glows = plugin.glows();
        Map<String, String> color = Map.of("color", displayName(choice));
        if (!glows.available(choice)) {
            Messages.send(player, settings, "color-disabled", color, null);
            return false;
        }
        if (!glows.canUse(player, choice)) {
            Messages.send(player, settings, "color-locked", color, null);
            return false;
        }
        glows.set(player, choice);
        Messages.send(player, settings, "enabled", color, null);
        if (settings.worldDisabled(player.getWorld().getName())) {
            Messages.send(player, settings, "disabled-world");
        }
        return true;
    }

    public boolean turnOff(Player player) {
        GlowManager glows = plugin.glows();
        if (glows.choice(player.getUniqueId()) == null) {
            Messages.send(player, plugin.settings(), "already-off");
            return false;
        }
        glows.set(player, null);
        Messages.send(player, plugin.settings(), "disabled");
        return true;
    }
}
