package de.lbegms.ashbornStaff.commands;

import de.lbegms.ashbornStaff.AshbornStaff;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class BanCommand implements CommandExecutor, TabCompleter {

    private final AshbornStaff plugin;

    public BanCommand(AshbornStaff plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!plugin.getConfigManager().isBuiltInCommandEnabled("ban")) {
            sender.sendMessage(Component.text("This command is disabled!", NamedTextColor.RED));
            return true;
        }

        if (args.length < 1) {
            sender.sendMessage(Component.text("Usage: /" + label + " <player> [reason]", NamedTextColor.RED));
            return true;
        }

        String targetName = args[0];
        String reason = args.length > 1 ? String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length)) : "No reason given";
        String staffName = sender.getName();
        UUID targetUUID;

        Player target = Bukkit.getPlayer(targetName);
        if (target != null) {
            targetUUID = target.getUniqueId();
            // Direkt kicken mit schöner Nachricht
            target.kick(Component.text()
                    .color(NamedTextColor.RED)
                    .content("✘ You have been permanently banned!\n\nReason: " + reason + "\nBanned by: " + staffName)
                    .build());
        } else {
            targetUUID = Bukkit.getOfflinePlayer(targetName).getUniqueId();
        }

        plugin.getPunishmentManager().banPlayer(targetUUID, targetName, reason, staffName);

        if (plugin.getConfigManager().isBroadcastEnabled("ban")) {
            Bukkit.broadcast(Component.text()
                    .color(NamedTextColor.RED)
                    .content("✘ " + targetName + " was permanently banned by " + staffName + " - Reason: " + reason)
                    .build());
        }

        sender.sendMessage(Component.text()
                .color(NamedTextColor.GREEN)
                .content("✓ Banned " + targetName + " for: " + reason)
                .build());

        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
}