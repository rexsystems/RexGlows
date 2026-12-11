package me.rexsystems.rexGlows.command;

import me.rexsystems.rexGlows.RexGlows;
import me.rexsystems.rexGlows.color.GlowChoice;
import me.rexsystems.rexGlows.config.ColorSpec;
import me.rexsystems.rexGlows.config.Settings;
import me.rexsystems.rexGlows.menu.GlowMenu;
import me.rexsystems.rexGlows.util.Messages;
import me.rexsystems.rexGlows.util.SchedulerUtils;
import me.rexsystems.rexGlows.util.TextParser;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class GlowCommand implements TabExecutor {

    private static final List<String> SUBCOMMANDS = List.of("help", "off", "rainbow", "list", "set", "reload");

    private final RexGlows plugin;

    public GlowCommand(RexGlows plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Settings settings = plugin.settings();
        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                help(sender);
                return true;
            }
            if (!player.hasPermission("rexglows.use")) {
                Messages.send(sender, settings, "no-permission");
                return true;
            }
            SchedulerUtils.runForPlayer(plugin, player, () -> new GlowMenu(plugin, player).open());
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "help" -> help(sender);
            case "reload" -> {
                if (!sender.hasPermission("rexglows.reload")) {
                    Messages.send(sender, settings, "no-permission");
                    return true;
                }
                plugin.reloadPlugin();
                Messages.send(sender, plugin.settings(), "reload");
            }
            case "set" -> set(sender, args);
            case "list" -> list(sender);
            case "off" -> {
                Player player = self(sender);
                if (player != null) {
                    plugin.actions().turnOff(player);
                }
            }
            default -> {
                Player player = self(sender);
                if (player == null) {
                    return true;
                }
                GlowChoice choice = GlowChoice.parse(sub).orElse(null);
                if (choice == null) {
                    Messages.send(sender, settings, "unknown-color", null, Map.of("input", args[0]));
                    return true;
                }
                plugin.actions().select(player, choice);
            }
        }
        return true;
    }

    private Player self(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            Messages.send(sender, plugin.settings(), "players-only");
            return null;
        }
        if (!player.hasPermission("rexglows.use")) {
            Messages.send(sender, plugin.settings(), "no-permission");
            return null;
        }
        return player;
    }

    private void help(CommandSender sender) {
        Settings settings = plugin.settings();
        Messages.send(sender, settings, "help-header");
        for (String line : settings.help()) {
            sender.sendMessage(TextParser.parse(line.replace("<prefix>", settings.messages().getOrDefault("prefix", ""))));
        }
    }

    private void list(CommandSender sender) {
        Player player = self(sender);
        if (player == null) {
            return;
        }
        Settings settings = plugin.settings();
        List<String> names = new ArrayList<>();
        for (ColorSpec spec : settings.colors().values()) {
            GlowChoice choice = GlowChoice.of(spec.color());
            if (spec.enabled() && plugin.glows().canUse(player, choice)) {
                names.add(spec.name());
            }
        }
        if (plugin.glows().available(GlowChoice.RAINBOW) && plugin.glows().canUse(player, GlowChoice.RAINBOW)) {
            names.add(plugin.actions().displayName(GlowChoice.RAINBOW));
        }
        if (names.isEmpty()) {
            Messages.send(sender, settings, "list-none");
            return;
        }
        String separator = settings.messages().getOrDefault("list-separator", ", ");
        Messages.send(sender, settings, "list", Map.of("colors", String.join(separator, names)), null);
    }

    private void set(CommandSender sender, String[] args) {
        Settings settings = plugin.settings();
        if (!sender.hasPermission("rexglows.admin")) {
            Messages.send(sender, settings, "no-permission");
            return;
        }
        if (args.length < 3) {
            Messages.send(sender, settings, "set-usage");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            Messages.send(sender, settings, "player-not-found", null, Map.of("input", args[1]));
            return;
        }
        Map<String, String> name = Map.of("player", target.getName());
        if (args[2].equalsIgnoreCase("off")) {
            plugin.glows().set(target, null);
            Messages.send(sender, settings, "set-other-off", null, name);
            if (target != sender) {
                Messages.send(target, settings, "set-off-by-admin");
            }
            return;
        }
        GlowChoice choice = GlowChoice.parse(args[2]).orElse(null);
        if (choice == null) {
            Messages.send(sender, settings, "unknown-color", null, Map.of("input", args[2]));
            return;
        }
        if (!plugin.glows().available(choice)) {
            Messages.send(sender, settings, "color-disabled");
            return;
        }
        // Admins may give any color; the target's own permissions are not checked here.
        plugin.glows().set(target, choice);
        String colorName = plugin.actions().displayName(choice);
        Messages.send(sender, settings, "set-other", Map.of("color", colorName), name);
        if (target != sender) {
            Messages.send(target, settings, "set-by-admin", Map.of("color", colorName), null);
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> options = new ArrayList<>();
            for (String sub : SUBCOMMANDS) {
                if (sub.equals("set") && !sender.hasPermission("rexglows.admin")) {
                    continue;
                }
                if (sub.equals("reload") && !sender.hasPermission("rexglows.reload")) {
                    continue;
                }
                options.add(sub);
            }
            for (ColorSpec spec : plugin.settings().colors().values()) {
                if (spec.enabled() && plugin.glows().canUse(sender, GlowChoice.of(spec.color()))) {
                    options.add(spec.color().id());
                }
            }
            return filter(options, args[0]);
        }
        if (args[0].equalsIgnoreCase("set") && sender.hasPermission("rexglows.admin")) {
            if (args.length == 2) {
                List<String> names = new ArrayList<>();
                for (Player online : Bukkit.getOnlinePlayers()) {
                    names.add(online.getName());
                }
                return filter(names, args[1]);
            }
            if (args.length == 3) {
                List<String> options = new ArrayList<>(List.of("off", GlowChoice.RAINBOW_ID));
                for (ColorSpec spec : plugin.settings().colors().values()) {
                    if (spec.enabled()) {
                        options.add(spec.color().id());
                    }
                }
                return filter(options, args[2]);
            }
        }
        return List.of();
    }

    private static List<String> filter(List<String> options, String typed) {
        String prefix = typed.toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        for (String option : options) {
            if (option.toLowerCase(Locale.ROOT).startsWith(prefix)) {
                out.add(option);
            }
        }
        return out;
    }
}
