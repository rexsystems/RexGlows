package me.rexsystems.rexGlows.menu;

import me.rexsystems.rexGlows.RexGlows;
import me.rexsystems.rexGlows.color.GlowChoice;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public final class MenuListener implements Listener {

    private final RexGlows plugin;

    public MenuListener(RexGlows plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof GlowMenu menu)) {
            return;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }
        GlowChoice choice = menu.action(event.getRawSlot());
        if (choice == null) {
            return;
        }
        boolean changed = GlowMenu.isOff(choice)
                ? plugin.actions().turnOff(player)
                : plugin.actions().select(player, choice);
        if (changed) {
            menu.render();
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof GlowMenu) {
            event.setCancelled(true);
        }
    }
}
