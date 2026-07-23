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

public class TempBanCommand implements CommandExecutor, TabCompleter {

    private final AshbornStaff plugin;

    public TempBanCommand(AshbornStaff plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!plugin.getConfigManager().isBuiltInCommandEnabled("tempban")) {
            sender.sendMessage(Component.text("This command is disabled!", NamedTextColor.RED));
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(Component.text("Usage: /" + label + " <player> <duration> [reason]", NamedTextColor.RED));
            return true;
        }

        String targetName = args[0];
        String duration = args[1];
        String reason = args.length > 2 ? String.join(" ", java.util.Arrays.copyOfRange(args, 2, args.length)) : "No reason given";
        String staffName = sender.getName();
        UUID targetUUID;

        long durationMs = parseDuration(duration);
        long unbanTime = System.currentTimeMillis() + durationMs;

        Player target = Bukkit.getPlayer(targetName);
        if (target != null) {
            targetUUID = target.getUniqueId();
            target.kick(Component.text()
                    .color(NamedTextColor.RED)
                    .content("✘ You have been temporarily banned!\n\nDuration: " + duration + "\nReason: " + reason + "\nBanned by: " + staffName)
                    .build());
        } else {
            targetUUID = Bukkit.getOfflinePlayer(targetName).getUniqueId();
        }

        plugin.getPunishmentManager().tempBanPlayer(targetUUID, targetName, reason, staffName, duration, unbanTime);

        if (plugin.getConfigManager().isBroadcastEnabled("tempban")) {
            Bukkit.broadcast(Component.text()
                    .color(NamedTextColor.RED)
                    .content("✘ " + targetName + " was temp-banned by " + staffName + " for " + duration + " - Reason: " + reason)
                    .build());
        }

        sender.sendMessage(Component.text()
                .color(NamedTextColor.GREEN)
                .content("✓ Temp-banned " + targetName + " for " + duration + ": " + reason)
                .build());

        return true;
    }

    private long parseDuration(String duration) {
        try {
            duration = duration.toLowerCase();
            if (duration.endsWith("s")) return Long.parseLong(duration.replace("s", "")) * 1000L;
            if (duration.endsWith("m")) return Long.parseLong(duration.replace("m", "")) * 60000L;
            if (duration.endsWith("h")) return Long.parseLong(duration.replace("h", "")) * 3600000L;
            if (duration.endsWith("d")) return Long.parseLong(duration.replace("d", "")) * 86400000L;
            if (duration.endsWith("w")) return Long.parseLong(duration.replace("w", "")) * 604800000L;
            return Long.parseLong(duration) * 1000L;
        } catch (NumberFormatException e) {
            return 86400000L;
        }
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        } else if (args.length == 2) {
            return List.of("1h", "6h", "12h", "1d", "3d", "7d", "14d", "30d");
        }
        return new ArrayList<>();
    }
}