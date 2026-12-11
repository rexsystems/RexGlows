package me.rexsystems.rexGlows.config;

import me.rexsystems.rexGlows.color.GlowColor;

import java.util.List;
import java.util.Map;
import java.util.Set;

public record Settings(
        boolean restoreOnJoin,
        boolean recheckPermissionOnJoin,
        Set<String> disabledWorlds,
        long rainbowIntervalTicks,
        List<GlowColor> rainbowColors,
        TabMode tabMode,
        boolean colorTablistName,
        GuiSpec gui,
        Map<GlowColor, ColorSpec> colors,
        Map<String, String> messages,
        List<String> help
) {

    public ColorSpec color(GlowColor color) {
        return colors.get(color);
    }

    public boolean enabled(GlowColor color) {
        ColorSpec spec = colors.get(color);
        return spec != null && spec.enabled();
    }

    public String colorName(GlowColor color) {
        ColorSpec spec = colors.get(color);
        return spec == null ? "<" + color.id() + ">" + color.id() : spec.name();
    }

    public String message(String key) {
        String raw = messages.getOrDefault(key, "");
        return raw.replace("<prefix>", messages.getOrDefault("prefix", ""));
    }

    public boolean worldDisabled(String world) {
        return world != null && disabledWorlds.contains(world.toLowerCase(java.util.Locale.ROOT));
    }
}
