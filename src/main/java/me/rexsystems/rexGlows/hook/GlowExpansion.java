package me.rexsystems.rexGlows.hook;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import me.rexsystems.rexGlows.RexGlows;
import me.rexsystems.rexGlows.color.GlowChoice;
import me.rexsystems.rexGlows.color.GlowColor;
import me.rexsystems.rexGlows.util.TextParser;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.OfflinePlayer;

import java.util.Locale;

/**
 * PlaceholderAPI placeholders:
 * <ul>
 *     <li>{@code %rexglows_color%} - id of the color on screen, empty when not glowing</li>
 *     <li>{@code %rexglows_color_code%} - legacy code such as {@code &b}; put it last in a TAB tagprefix</li>
 *     <li>{@code %rexglows_color_name%} - configured name of the chosen color, in legacy format</li>
 *     <li>{@code %rexglows_choice%} - saved choice: a color id, {@code rainbow}, or {@code none}</li>
 *     <li>{@code %rexglows_glowing%} - {@code true} or {@code false}</li>
 * </ul>
 */
public final class GlowExpansion extends PlaceholderExpansion {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

    private final RexGlows plugin;

    public GlowExpansion(RexGlows plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getIdentifier() {
        return "rexglows";
    }

    @Override
    public String getAuthor() {
        return "RexSystems";
    }

    @Override
    @SuppressWarnings("deprecation")
    public String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        if (player == null) {
            return "";
        }
        GlowChoice choice = plugin.glows().choice(player.getUniqueId());
        GlowColor shown = plugin.glows().shownColor(player.getUniqueId());
        return switch (params.toLowerCase(Locale.ROOT)) {
            case "color" -> shown == null ? "" : shown.id();
            case "color_code" -> shown == null ? "" : shown.ampersandCode();
            case "color_name" -> choice == null ? ""
                    : LEGACY.serialize(TextParser.parse(plugin.actions().displayName(choice)));
            case "choice" -> choice == null ? "none" : choice.id();
            case "glowing" -> String.valueOf(choice != null);
            default -> null;
        };
    }
}
