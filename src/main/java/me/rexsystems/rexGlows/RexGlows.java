package me.rexsystems.rexGlows;

import me.rexsystems.rexGlows.command.GlowCommand;
import me.rexsystems.rexGlows.config.ConfigManager;
import me.rexsystems.rexGlows.config.Settings;
import me.rexsystems.rexGlows.config.TabMode;
import me.rexsystems.rexGlows.glow.ColorBackend;
import me.rexsystems.rexGlows.glow.GlowActions;
import me.rexsystems.rexGlows.glow.GlowListener;
import me.rexsystems.rexGlows.glow.GlowManager;
import me.rexsystems.rexGlows.glow.GlowStore;
import me.rexsystems.rexGlows.glow.ScoreboardTeamBackend;
import me.rexsystems.rexGlows.hook.GlowExpansion;
import me.rexsystems.rexGlows.hook.TabBridge;
import me.rexsystems.rexGlows.menu.MenuListener;
import me.rexsystems.rexGlows.util.SchedulerUtils;
import org.bukkit.command.PluginCommand;
import org.bstats.bukkit.Metrics;
import org.bukkit.plugin.java.JavaPlugin;

public final class RexGlows extends JavaPlugin {

    private static final int BSTATS_PLUGIN_ID = 36005;

    private ConfigManager configManager;
    private GlowManager glows;
    private GlowActions actions;
    private GlowExpansion expansion;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        this.configManager.load();
        this.actions = new GlowActions(this);
        this.glows = new GlowManager(this, new GlowStore(this), new ScoreboardTeamBackend(this));
        ColorBackend backend = createBackend();
        this.glows.replaceBackend(backend);
        getLogger().info("Glow colors are shown with " + backend.name() + ".");

        getServer().getPluginManager().registerEvents(new GlowListener(this), this);
        getServer().getPluginManager().registerEvents(new MenuListener(this), this);

        GlowCommand command = new GlowCommand(this);
        PluginCommand pluginCommand = getCommand("glow");
        if (pluginCommand != null) {
            pluginCommand.setExecutor(command);
            pluginCommand.setTabCompleter(command);
        }

        if (getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            this.expansion = new GlowExpansion(this);
            this.expansion.register();
        }

        // Players already online after a reload.
        getServer().getOnlinePlayers().forEach(player ->
                SchedulerUtils.runForPlayer(this, player, () -> glows.load(player)));
        new Metrics(this, BSTATS_PLUGIN_ID);
        getLogger().info("RexGlows enabled.");
    }

    @Override
    public void onDisable() {
        if (glows != null) {
            glows.hideAll();
        }
        if (expansion != null) {
            expansion.unregister();
        }
        getLogger().info("RexGlows disabled.");
    }

    public void reloadPlugin() {
        configManager.reload();
        glows.replaceBackend(createBackend());
    }

    private ColorBackend createBackend() {
        Settings settings = settings();
        ScoreboardTeamBackend teams = new ScoreboardTeamBackend(this);
        TabMode mode = settings.tabMode();
        if (mode == TabMode.OFF || !getServer().getPluginManager().isPluginEnabled("TAB")) {
            return teams;
        }
        try {
            // TabBridge is only loaded here, so servers without TAB never touch TAB's classes.
            return new TabBridge(this, teams, mode == TabMode.PLACEHOLDER, settings.colorTablistName());
        } catch (Throwable failure) {
            getLogger().warning("Could not hook into TAB (" + failure + "). Using RexGlows' own teams.");
            return teams;
        }
    }

    public Settings settings() {
        return configManager.settings();
    }

    public GlowManager glows() {
        return glows;
    }

    public GlowActions actions() {
        return actions;
    }
}
