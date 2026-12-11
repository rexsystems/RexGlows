package me.rexsystems.rexGlows.color;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlowColorTest {

    @Test
    void parsesIdsCodesAndAliases() {
        assertEquals(GlowColor.DARK_RED, GlowColor.parse("dark_red").orElseThrow());
        assertEquals(GlowColor.DARK_RED, GlowColor.parse("DarkRed").orElseThrow());
        assertEquals(GlowColor.DARK_RED, GlowColor.parse("dark-red").orElseThrow());
        assertEquals(GlowColor.DARK_RED, GlowColor.parse("&4").orElseThrow());
        assertEquals(GlowColor.AQUA, GlowColor.parse("b").orElseThrow());
        assertEquals(GlowColor.LIGHT_PURPLE, GlowColor.parse("pink").orElseThrow());
        assertEquals(GlowColor.GOLD, GlowColor.parse("orange").orElseThrow());
        assertEquals(GlowColor.GRAY, GlowColor.parse("grey").orElseThrow());
    }

    @Test
    void rejectsUnknownInput() {
        assertTrue(GlowColor.parse("").isEmpty());
        assertTrue(GlowColor.parse(null).isEmpty());
        assertTrue(GlowColor.parse("k").isEmpty());
        assertTrue(GlowColor.parse("rainbowish").isEmpty());
    }

    @Test
    void codesAreUnique() {
        Set<Character> codes = new HashSet<>();
        for (GlowColor color : GlowColor.values()) {
            assertTrue(codes.add(color.code()), "duplicate code " + color.code());
            assertEquals("rexglows.color." + color.id(), color.permission());
        }
        assertEquals(16, codes.size());
    }

    @Test
    void choiceParsesRainbow() {
        assertTrue(GlowChoice.parse("rainbow").orElseThrow().rainbow());
        assertEquals("green", GlowChoice.parse("green").orElseThrow().id());
        assertTrue(GlowChoice.parse("nope").isEmpty());
    }
}
