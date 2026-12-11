package me.rexsystems.rexGlows.color;

import java.util.List;

/**
 * Steps through a fixed list of colors. One shared cycle keeps every
 * rainbow player in sync, which looks better in a crowd.
 */
public final class RainbowCycle {

    private static final List<GlowColor> DEFAULT = List.of(
            GlowColor.RED, GlowColor.GOLD, GlowColor.YELLOW, GlowColor.GREEN,
            GlowColor.AQUA, GlowColor.BLUE, GlowColor.LIGHT_PURPLE);

    private final List<GlowColor> colors;
    private int index;

    public RainbowCycle(List<GlowColor> colors) {
        this.colors = colors == null || colors.isEmpty() ? DEFAULT : List.copyOf(colors);
    }

    public static List<GlowColor> defaults() {
        return DEFAULT;
    }

    public synchronized GlowColor current() {
        return colors.get(index);
    }

    public synchronized GlowColor advance() {
        index = (index + 1) % colors.size();
        return colors.get(index);
    }

    public List<GlowColor> colors() {
        return colors;
    }
}
