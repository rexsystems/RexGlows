package me.rexsystems.rexGlows.config;

import org.bukkit.Material;

import java.util.List;

public record GuiSpec(
        int size,
        String title,
        Material filler,
        List<String> selectedLore,
        List<String> availableLore,
        List<String> lockedLore,
        boolean rainbowEnabled,
        int rainbowSlot,
        Material rainbowMaterial,
        String rainbowName,
        int offSlot,
        Material offMaterial,
        String offName,
        List<String> offLore
) {
}
