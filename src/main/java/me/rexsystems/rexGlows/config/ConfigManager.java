package me.rexsystems.rexGlows.config;

import me.rexsystems.rexGlows.RexGlows;
import me.rexsystems.rexGlows.color.GlowColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class ConfigManager {

    private final RexGlows plugin;
    private Settings settings;

    public ConfigManager(RexGlows plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        new ConfigAutoUpdater(plugin).update();
        plugin.reloadConfig();
        this.settings = read(plugin.getConfig());
    }

    public void reload() {
        load();
    }

    public Settings settings() {
        return settings;
    }

    private Settings read(FileConfiguration config) {
        Set<String> disabledWorlds = new HashSet<>();
        for (String world : config.getStringList("settings.disabled-worlds")) {
            if (world != null && !world.isBlank()) {
                disabledWorlds.add(world.toLowerCase(Locale.ROOT));
            }
        }

        List<GlowColor> rainbow = new ArrayList<>();
        for (String raw : config.getStringList("settings.rainbow-colors")) {
            GlowColor.parse(raw).ifPresentOrElse(rainbow::add,
                    () -> plugin.getLogger().warning("Unknown rainbow color '" + raw + "' in config.yml."));
        }

        Map<String, String> messages = new HashMap<>();
        ConfigurationSection messageSection = config.getConfigurationSection("messages");
        if (messageSection != null) {
            for (String key : messageSection.getKeys(false)) {
                if (messageSection.isString(key)) {
                    messages.put(key, messageSection.getString(key, ""));
                }
            }
        }
        messages.putIfAbsent("prefix", "<gray>[<aqua>Glow</aqua>]</gray> ");

        GuiSpec gui = readGui(config);
        return new Settings(
                config.getBoolean("settings.restore-on-join", true),
                config.getBoolean("settings.recheck-permission-on-join", true),
                Set.copyOf(disabledWorlds),
                Math.max(1L, config.getLong("settings.rainbow-interval-ticks", 10L)),
                List.copyOf(rainbow),
                TabMode.parse(config.getString("tab.mode", "auto")),
                config.getBoolean("tab.color-tablist-name", true),
                gui,
                readColors(config, gui.size()),
                Map.copyOf(messages),
                List.copyOf(config.getStringList("messages.help"))
        );
    }

    private GuiSpec readGui(FileConfiguration config) {
        int rows = Math.max(1, Math.min(6, config.getInt("gui.rows", 4)));
        int size = rows * 9;
        return new GuiSpec(
                size,
                config.getString("gui.title", "<dark_gray>Glow colors"),
                material(config.getString("gui.filler"), Material.BLACK_STAINED_GLASS_PANE, true),
                config.getStringList("gui.selected-lore"),
                config.getStringList("gui.available-lore"),
                config.getStringList("gui.locked-lore"),
                config.getBoolean("gui.rainbow.enabled", true),
                slot(config.getInt("gui.rainbow.slot", size - 6), size),
                material(config.getString("gui.rainbow.material"), Material.NETHER_STAR, false),
                config.getString("gui.rainbow.name", "<light_purple>Rainbow"),
                slot(config.getInt("gui.off.slot", size - 4), size),
                material(config.getString("gui.off.material"), Material.BARRIER, false),
                config.getString("gui.off.name", "<red>Turn glow off"),
                config.getStringList("gui.off.lore")
        );
    }

    private Map<GlowColor, ColorSpec> readColors(FileConfiguration config, int size) {
        Map<GlowColor, ColorSpec> colors = new EnumMap<>(GlowColor.class);
        ConfigurationSection section = config.getConfigurationSection("colors");
        int nextFree = 0;
        for (GlowColor color : GlowColor.values()) {
            ConfigurationSection entry = section == null ? null : section.getConfigurationSection(color.id());
            String name = "<" + color.id() + ">" + pretty(color.id());
            if (entry == null) {
                colors.put(color, new ColorSpec(color, true, name, Material.WHITE_WOOL, slot(nextFree++, size)));
                continue;
            }
            colors.put(color, new ColorSpec(
                    color,
                    entry.getBoolean("enabled", true),
                    entry.getString("name", name),
                    material(entry.getString("material"), Material.WHITE_WOOL, false),
                    slot(entry.getInt("slot", nextFree++), size)
            ));
        }
        if (section != null) {
            for (String key : section.getKeys(false)) {
                if (GlowColor.parse(key).filter(c -> c.id().equals(key.toLowerCase(Locale.ROOT))).isEmpty()) {
                    plugin.getLogger().warning("Ignoring colors." + key + ": Minecraft glow only has the 16 team colors.");
                }
            }
        }
        return new LinkedHashMap<>(colors);
    }

    private Material material(String name, Material fallback, boolean allowAir) {
        if (name == null || name.isBlank()) {
            return fallback;
        }
        Material material = Material.matchMaterial(name.trim());
        if (material == null || (!allowAir && material.isAir()) || !material.isItem()) {
            plugin.getLogger().warning("Unknown item material '" + name + "' in config.yml, using " + fallback + ".");
            return fallback;
        }
        return material;
    }

    private int slot(int slot, int size) {
        if (slot < 0 || slot >= size) {
            return -1;
        }
        return slot;
    }

    private static String pretty(String id) {
        StringBuilder out = new StringBuilder();
        for (String part : id.split("_")) {
            if (part.isEmpty()) {
                continue;
            }
            if (!out.isEmpty()) {
                out.append(' ');
            }
            out.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return out.toString();
    }
}
