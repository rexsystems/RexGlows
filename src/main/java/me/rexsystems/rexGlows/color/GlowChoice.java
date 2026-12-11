package me.rexsystems.rexGlows.color;

import java.util.Locale;
import java.util.Optional;

/**
 * What a player picked: one fixed color, or the rainbow cycle.
 * {@code color} is null only for the rainbow.
 */
public record GlowChoice(GlowColor color) {

    public static final String RAINBOW_ID = "rainbow";
    public static final GlowChoice RAINBOW = new GlowChoice(null);

    public static GlowChoice of(GlowColor color) {
        return new GlowChoice(color);
    }

    public boolean rainbow() {
        return color == null;
    }

    /** Value written to storage and used in commands. */
    public String id() {
        return rainbow() ? RAINBOW_ID : color.id();
    }

    public static Optional<GlowChoice> parse(String input) {
        if (input == null) {
            return Optional.empty();
        }
        String value = input.trim().toLowerCase(Locale.ROOT);
        if (value.equals(RAINBOW_ID) || value.equals("rgb") || value.equals("cycle")) {
            return Optional.of(RAINBOW);
        }
        return GlowColor.parse(value).map(GlowChoice::of);
    }
}
