package me.rexsystems.rexGlows.config;

import me.rexsystems.rexGlows.color.GlowColor;
import org.bukkit.Material;

public record ColorSpec(GlowColor color, boolean enabled, String name, Material material, int slot) {
}
