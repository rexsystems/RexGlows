package me.rexsystems.rexGlows.glow;

import me.rexsystems.rexGlows.RexGlows;
import me.rexsystems.rexGlows.color.GlowChoice;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.Optional;

/**
 * Saves the chosen glow in the player's own data file, so it survives
 * restarts and needs no database. Call from the player's own thread.
 */
public final class GlowStore {

    private final NamespacedKey key;

    public GlowStore(RexGlows plugin) {
        this.key = new NamespacedKey(plugin, "glow");
    }

    public Optional<GlowChoice> load(Player player) {
        String raw = player.getPersistentDataContainer().get(key, PersistentDataType.STRING);
        return GlowChoice.parse(raw);
    }

    public void save(Player player, GlowChoice choice) {
        PersistentDataContainer data = player.getPersistentDataContainer();
        if (choice == null) {
            data.remove(key);
        } else {
            data.set(key, PersistentDataType.STRING, choice.id());
        }
    }

    public boolean has(Player player) {
        return player.getPersistentDataContainer().has(key, PersistentDataType.STRING);
    }
}
