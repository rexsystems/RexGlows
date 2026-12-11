package me.rexsystems.rexGlows.color;

import java.util.Locale;
import java.util.Optional;

/**
 * The sixteen team colors Minecraft can show as a glow outline.
 * Glow color comes from the color of the scoreboard team a player is in,
 * so only these values are possible.
 */
public enum GlowColor {

    BLACK('0', "black"),
    DARK_BLUE('1', "dark_blue"),
    DARK_GREEN('2', "dark_green"),
    DARK_AQUA('3', "dark_aqua"),
    DARK_RED('4', "dark_red"),
    DARK_PURPLE('5', "dark_purple"),
    GOLD('6', "gold"),
    GRAY('7', "gray"),
    DARK_GRAY('8', "dark_gray"),
    BLUE('9', "blue"),
    GREEN('a', "green"),
    AQUA('b', "aqua"),
    RED('c', "red"),
    LIGHT_PURPLE('d', "light_purple"),
    YELLOW('e', "yellow"),
    WHITE('f', "white");

    private final char code;
    private final String id;

    GlowColor(char code, String id) {
        this.code = code;
        this.id = id;
    }

    /** Lower case id used in config, commands, permissions and storage. */
    public String id() {
        return id;
    }

    /** Legacy color character, for example {@code b} for aqua. */
    public char code() {
        return code;
    }

    /** Legacy color code with an ampersand, for example {@code &b}. */
    public String ampersandCode() {
        return "&" + code;
    }

    /** Legacy color code with a section sign, for example {@code §b}. */
    public String sectionCode() {
        return "§" + code;
    }

    public String permission() {
        return "rexglows.color." + id;
    }

    /**
     * Reads a color from user input. Accepts the id ({@code dark_red}),
     * the id without underscores or with dashes or spaces ({@code darkred}, {@code dark-red}),
     * the legacy code ({@code 4}, {@code &4}) and a few common aliases.
     */
    public static Optional<GlowColor> parse(String input) {
        if (input == null) {
            return Optional.empty();
        }
        String value = input.trim().toLowerCase(Locale.ROOT);
        if (value.isEmpty()) {
            return Optional.empty();
        }
        if ((value.length() == 2 && (value.charAt(0) == '&' || value.charAt(0) == '§'))) {
            value = value.substring(1);
        }
        if (value.length() == 1) {
            char c = value.charAt(0);
            for (GlowColor color : values()) {
                if (color.code == c) {
                    return Optional.of(color);
                }
            }
            return Optional.empty();
        }
        String compact = value.replace("_", "").replace("-", "").replace(" ", "");
        for (GlowColor color : values()) {
            if (color.id.replace("_", "").equals(compact)) {
                return Optional.of(color);
            }
        }
        return Optional.ofNullable(switch (compact) {
            case "purple", "pink", "magenta" -> LIGHT_PURPLE;
            case "orange" -> GOLD;
            case "lime" -> GREEN;
            case "cyan" -> DARK_AQUA;
            case "lightblue" -> AQUA;
            case "grey" -> GRAY;
            case "darkgrey" -> DARK_GRAY;
            default -> null;
        });
    }
}
