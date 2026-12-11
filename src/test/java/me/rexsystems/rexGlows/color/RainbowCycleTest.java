package me.rexsystems.rexGlows.color;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RainbowCycleTest {

    @Test
    void wrapsAround() {
        RainbowCycle cycle = new RainbowCycle(List.of(GlowColor.RED, GlowColor.BLUE));
        assertEquals(GlowColor.RED, cycle.current());
        assertEquals(GlowColor.BLUE, cycle.advance());
        assertEquals(GlowColor.RED, cycle.advance());
    }

    @Test
    void emptyListUsesDefaults() {
        RainbowCycle cycle = new RainbowCycle(List.of());
        assertEquals(RainbowCycle.defaults(), cycle.colors());
    }

    @Test
    void prefixEndsWithGlowCode() {
        assertEquals("&7[VIP] &b", PrefixComposer.withGlow("&7[VIP] ", GlowColor.AQUA));
        assertEquals("&c", PrefixComposer.withGlow(null, GlowColor.RED));
        assertEquals("&7", PrefixComposer.withGlow("&7", null));
    }
}
