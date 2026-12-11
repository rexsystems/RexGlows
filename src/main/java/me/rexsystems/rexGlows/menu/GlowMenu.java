package me.rexsystems.rexGlows.menu;

import me.rexsystems.rexGlows.RexGlows;
import me.rexsystems.rexGlows.color.GlowChoice;
import me.rexsystems.rexGlows.color.GlowColor;
import me.rexsystems.rexGlows.config.ColorSpec;
import me.rexsystems.rexGlows.config.GuiSpec;
import me.rexsystems.rexGlows.config.Settings;
import me.rexsystems.rexGlows.util.TextParser;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The color picker. Each slot knows which choice it stands for;
 * a null choice in {@link #actions} means "turn glow off".
 */
public final class GlowMenu implements InventoryHolder {

    private static final GlowChoice OFF = new GlowChoice(GlowColor.WHITE);

    private final RexGlows plugin;
    private final Player viewer;
    private final Map<Integer, GlowChoice> actions = new HashMap<>();
    private final Inventory inventory;

    public GlowMenu(RexGlows plugin, Player viewer) {
        this.plugin = plugin;
        this.viewer = viewer;
        Settings settings = plugin.settings();
        GuiSpec gui = settings.gui();
        this.inventory = Bukkit.createInventory(this, gui.size(), TextParser.parse(gui.title()));
        render();
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public void open() {
        viewer.openInventory(inventory);
    }

    /** Returns the choice behind a slot, {@link #isOff(GlowChoice)} for the off button, or null for nothing. */
    public GlowChoice action(int slot) {
        return actions.get(slot);
    }

    public static boolean isOff(GlowChoice choice) {
        return choice == OFF;
    }

    public void render() {
        Settings settings = plugin.settings();
        GuiSpec gui = settings.gui();
        inventory.clear();
        actions.clear();
        if (gui.filler() != null && !gui.filler().isAir()) {
            ItemStack filler = item(gui.filler(), " ", List.of(), false);
            for (int slot = 0; slot < inventory.getSize(); slot++) {
                inventory.setItem(slot, filler);
            }
        }
        GlowChoice current = plugin.glows().choice(viewer.getUniqueId());
        for (ColorSpec spec : settings.colors().values()) {
            if (!spec.enabled() || spec.slot() < 0) {
                continue;
            }
            GlowChoice choice = GlowChoice.of(spec.color());
            boolean selected = current != null && !current.rainbow() && current.color() == spec.color();
            place(spec.slot(), choice, spec.material(), spec.name(), selected);
        }
        if (gui.rainbowEnabled() && gui.rainbowSlot() >= 0) {
            boolean selected = current != null && current.rainbow();
            place(gui.rainbowSlot(), GlowChoice.RAINBOW, gui.rainbowMaterial(), gui.rainbowName(), selected);
        }
        if (gui.offSlot() >= 0) {
            inventory.setItem(gui.offSlot(), item(gui.offMaterial(), gui.offName(), gui.offLore(), false));
            actions.put(gui.offSlot(), OFF);
        }
    }

    private void place(int slot, GlowChoice choice, Material material, String name, boolean selected) {
        GuiSpec gui = plugin.settings().gui();
        List<String> lore;
        if (selected) {
            lore = gui.selectedLore();
        } else if (plugin.glows().canUse(viewer, choice)) {
            lore = gui.availableLore();
        } else {
            lore = gui.lockedLore();
        }
        List<String> filled = new ArrayList<>(lore.size());
        for (String line : lore) {
            filled.add(line.replace("{color}", name));
        }
        inventory.setItem(slot, item(material, name, filled, selected));
        actions.put(slot, choice);
    }

    private static ItemStack item(Material material, String name, List<String> lore, boolean shine) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return stack;
        }
        meta.displayName(noItalic(TextParser.parse(name)));
        if (!lore.isEmpty()) {
            List<Component> lines = new ArrayList<>(lore.size());
            for (String line : lore) {
                lines.add(noItalic(TextParser.parse(line)));
            }
            meta.lore(lines);
        }
        if (shine) {
            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        }
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ADDITIONAL_TOOLTIP);
        stack.setItemMeta(meta);
        return stack;
    }

    private static Component noItalic(Component component) {
        return component.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }
}
