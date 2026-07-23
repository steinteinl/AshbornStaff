package de.lbegms.ashbornStaff.commands;

import de.lbegms.ashbornStaff.AshbornStaff;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class AshbornStaffCommand implements CommandExecutor, TabCompleter {

    private final AshbornStaff plugin;

    public AshbornStaffCommand(AshbornStaff plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("ashbornstaff.admin")) {
            sender.sendMessage(Component.text("No permission!", NamedTextColor.RED));
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        // /as toggle <command>
        if (args[0].equalsIgnoreCase("toggle")) {
            if (args.length < 2) {
                sender.sendMessage(Component.text("Usage: /as toggle <ban|mute|kick|warn|tempban|tempmute|randomtp|vanish>", NamedTextColor.RED));
                return true;
            }

            String cmd = args[1].toLowerCase();
            List<String> validCommands = List.of("ban", "mute", "kick", "warn", "tempban", "tempmute", "randomtp", "vanish");

            if (!validCommands.contains(cmd)) {
                sender.sendMessage(Component.text("Invalid command! Use: " + String.join(", ", validCommands), NamedTextColor.RED));
                return true;
            }

            String path = "settings.built-in-commands." + cmd + ".enabled";
            boolean current = plugin.getConfig().getBoolean(path, false);
            plugin.getConfig().set(path, !current);
            plugin.saveConfig();

            sender.sendMessage(Component.text()
                    .color(NamedTextColor.GREEN)
                    .content("✓ " + cmd + " is now " + (!current ? "ENABLED" : "DISABLED"))
                    .build());
            return true;
        }

        // /as broadcast <command>
        if (args[0].equalsIgnoreCase("broadcast")) {
            if (args.length < 2) {
                sender.sendMessage(Component.text("Usage: /as broadcast <ban|mute|kick|warn|tempban|tempmute>", NamedTextColor.RED));
                return true;
            }

            String cmd = args[1].toLowerCase();
            List<String> validCommands = List.of("ban", "mute", "kick", "warn", "tempban", "tempmute");

            if (!validCommands.contains(cmd)) {
                sender.sendMessage(Component.text("Invalid command!", NamedTextColor.RED));
                return true;
            }

            String path = "settings.built-in-commands." + cmd + ".broadcast";
            boolean current = plugin.getConfig().getBoolean(path, true);
            plugin.getConfig().set(path, !current);
            plugin.saveConfig();

            sender.sendMessage(Component.text()
                    .color(NamedTextColor.GREEN)
                    .content("✓ Broadcast for " + cmd + " is now " + (!current ? "ENABLED" : "DISABLED"))
                    .build());
            return true;
        }

        // /as item <key> <setting> <value>
        if (args[0].equalsIgnoreCase("item")) {
            if (args.length < 3) {
                sender.sendMessage(Component.text("Usage: /as item <key> <slot|material|name|command> [value]", NamedTextColor.RED));
                sender.sendMessage(Component.text("Keys: teleporter, inspector, freeze, invsee, punish, leave, vanish, randomtp, stafflist", NamedTextColor.GRAY));
                return true;
            }

            String key = args[1].toLowerCase();
            String setting = args[2].toLowerCase();
            String value = args.length >= 4 ? args[3] : "";

            String configKey = switch (key) {
                case "teleporter" -> "teleporter";
                case "inspector" -> "inspector";
                case "freeze" -> "freeze";
                case "invsee" -> "invsee";
                case "punish" -> "punish";
                case "leave" -> "leave-staffmode";
                case "vanish" -> "vanish";
                case "randomtp" -> "randomtp";
                case "stafflist" -> "stafflist";
                default -> null;
            };

            if (configKey == null) {
                sender.sendMessage(Component.text("Unknown item key!", NamedTextColor.RED));
                return true;
            }

            String path = "items." + configKey + "." + setting;

            switch (setting) {
                case "slot" -> {
                    try {
                        int slot = Integer.parseInt(value);
                        if (slot < -1 || slot > 8) {
                            sender.sendMessage(Component.text("Slot must be -1 to 8!", NamedTextColor.RED));
                            return true;
                        }
                        plugin.getConfig().set(path, slot);
                        plugin.saveConfig();
                        sender.sendMessage(Component.text("✓ Set " + configKey + " slot to " + slot, NamedTextColor.GREEN));
                    } catch (NumberFormatException e) {
                        sender.sendMessage(Component.text("Slot must be a number!", NamedTextColor.RED));
                    }
                }
                case "material" -> {
                    plugin.getConfig().set(path, value.toUpperCase());
                    plugin.saveConfig();
                    sender.sendMessage(Component.text("✓ Set " + configKey + " material to " + value.toUpperCase(), NamedTextColor.GREEN));
                }
                case "name" -> {
                    plugin.getConfig().set(path, value);
                    plugin.saveConfig();
                    sender.sendMessage(Component.text("✓ Set " + configKey + " name to " + value, NamedTextColor.GREEN));
                }
                case "command" -> {
                    plugin.getConfig().set(path, value);
                    plugin.saveConfig();
                    sender.sendMessage(Component.text("✓ Set " + configKey + " command to " + value, NamedTextColor.GREEN));
                }
                default -> {
                    sender.sendMessage(Component.text("Unknown setting! Use: slot, material, name, command", NamedTextColor.RED));
                }
            }
            return true;
        }

        // /as command <key> <value>
        if (args[0].equalsIgnoreCase("command")) {
            if (args.length < 3) {
                sender.sendMessage(Component.text("Usage: /as command <key> <value>", NamedTextColor.RED));
                sender.sendMessage(Component.text("Keys: warn, mute, temp-mute, kick, ban, temp-ban, unban, unmute, history, vanish-on, vanish-off", NamedTextColor.GRAY));
                return true;
            }

            String key = args[1].toLowerCase();
            String value = String.join(" ", java.util.Arrays.copyOfRange(args, 2, args.length));

            String path = "commands." + key;
            plugin.getConfig().set(path, value);
            plugin.saveConfig();
            sender.sendMessage(Component.text("✓ Set " + key + " to: " + value, NamedTextColor.GREEN));
            return true;
        }

        // /as reload
        if (args[0].equalsIgnoreCase("reload")) {
            plugin.reloadConfig();
            sender.sendMessage(Component.text("✓ Config reloaded!", NamedTextColor.GREEN));
            return true;
        }

        // /as show
        if (args[0].equalsIgnoreCase("show")) {
            showConfig(sender);
            return true;
        }

        sendHelp(sender);
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(Component.text("━━━ AshbornStaff Admin ━━━", NamedTextColor.GOLD));
        sender.sendMessage(Component.text("/as toggle <command>", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text("  Toggle built-in commands on/off", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/as broadcast <command>", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text("  Toggle broadcast for commands", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/as item <key> <setting> <value>", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text("  Settings: slot, material, name, command", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/as command <key> <value>", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text("/as reload", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text("/as show", NamedTextColor.YELLOW));
    }

    private void showConfig(CommandSender sender) {
        sender.sendMessage(Component.text("━━━ Built-in Commands ━━━", NamedTextColor.GOLD));
        String[] cmds = {"ban", "mute", "kick", "warn", "tempban", "tempmute", "randomtp", "vanish"};
        for (String cmd : cmds) {
            boolean enabled = plugin.getConfig().getBoolean("settings.built-in-commands." + cmd + ".enabled", false);
            boolean broadcast = plugin.getConfig().getBoolean("settings.built-in-commands." + cmd + ".broadcast", true);
            String status = enabled ? "§aENABLED" : "§cDISABLED";
            String bc = broadcast ? "§aBC" : "§cNO-BC";
            sender.sendMessage(Component.text("  " + cmd + ": " + status + " | " + bc, NamedTextColor.GRAY));
        }

        sender.sendMessage(Component.text("━━━ Items ━━━", NamedTextColor.GOLD));
        String[] itemKeys = {"teleporter", "inspector", "freeze", "invsee", "punish", "leave-staffmode", "vanish", "randomtp", "stafflist"};
        for (String key : itemKeys) {
            int slot = plugin.getConfig().getInt("items." + key + ".slot", -1);
            String material = plugin.getConfig().getString("items." + key + ".material", "AIR");
            String cmd = plugin.getConfig().getString("items." + key + ".command", "");
            sender.sendMessage(Component.text("  " + key + ": slot=" + slot + " mat=" + material + (cmd.isEmpty() ? "" : " cmd=" + cmd), NamedTextColor.GRAY));
        }

        sender.sendMessage(Component.text("━━━ Commands ━━━", NamedTextColor.GOLD));
        String[] cmdKeys = {"warn", "mute", "temp-mute", "kick", "ban", "temp-ban", "unban", "unmute", "history", "vanish-on", "vanish-off"};
        for (String key : cmdKeys) {
            String value = plugin.getConfig().getString("commands." + key, "");
            sender.sendMessage(Component.text("  " + key + ": " + value, NamedTextColor.GRAY));
        }
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.addAll(List.of("toggle", "broadcast", "item", "command", "reload", "show"));
        } else if (args.length == 2 && args[0].equalsIgnoreCase("toggle")) {
            completions.addAll(List.of("ban", "mute", "kick", "warn", "tempban", "tempmute", "randomtp", "vanish"));
        } else if (args.length == 2 && args[0].equalsIgnoreCase("broadcast")) {
            completions.addAll(List.of("ban", "mute", "kick", "warn", "tempban", "tempmute"));
        } else if (args.length == 2 && args[0].equalsIgnoreCase("item")) {
            completions.addAll(List.of("teleporter", "inspector", "freeze", "invsee", "punish", "leave", "vanish", "randomtp", "stafflist"));
        } else if (args.length == 3 && args[0].equalsIgnoreCase("item")) {
            completions.addAll(List.of("slot", "material", "name", "command"));
        } else if (args.length == 2 && args[0].equalsIgnoreCase("command")) {
            completions.addAll(List.of("warn", "mute", "temp-mute", "kick", "ban", "temp-ban", "unban", "unmute", "history", "vanish-on", "vanish-off"));
        }

        return completions.stream()
                .filter(s -> s.toLowerCase().startsWith(args[args.length - 1].toLowerCase()))
                .toList();
    }
}