package me.rexsystems.rexGlows.color;

/**
 * Builds the TAB nametag prefix that carries the glow color.
 * TAB takes the team color from the last color in the prefix, and the
 * team color is the glow color, so the glow code goes at the very end.
 */
public final class PrefixComposer {

    private PrefixComposer() {
    }

    public static String withGlow(String original, GlowColor color) {
        String base = original == null ? "" : original;
        if (color == null) {
            return base;
        }
        return base + color.ampersandCode();
    }
}
