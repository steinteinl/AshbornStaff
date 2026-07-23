package de.lbegms.ashbornStaff.commands;

import de.lbegms.ashbornStaff.AshbornStaff;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class WarnCommand implements CommandExecutor, TabCompleter {

    private final AshbornStaff plugin;

    public WarnCommand(AshbornStaff plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!plugin.getConfigManager().isBuiltInCommandEnabled("warn")) {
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

        Player target = Bukkit.getPlayer(targetName);
        if (target == null) {
            sender.sendMessage(Component.text("Player not found!", NamedTextColor.RED));
            return true;
        }

        plugin.getPunishmentManager().warnPlayer(target.getUniqueId(), targetName, reason, staffName);

        target.sendMessage(Component.text()
                .color(NamedTextColor.YELLOW)
                .content("⚠ You have been warned!\nReason: " + reason + "\nWarned by: " + staffName)
                .build());

        Title title = Title.title(
                Component.text("⚠ WARNING ⚠", NamedTextColor.YELLOW),
                Component.text(reason, NamedTextColor.GRAY),
                Title.Times.times(Duration.ofMillis(500), Duration.ofMillis(2000), Duration.ofMillis(500))
        );
        target.showTitle(title);

        if (plugin.getConfigManager().isBroadcastEnabled("warn")) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.hasPermission("ashbornstaff.staffmode")) {
                    p.sendMessage(Component.text()
                            .color(NamedTextColor.YELLOW)
                            .content("⚠ " + targetName + " was warned by " + staffName + " - Reason: " + reason)
                            .build());
                }
            }
        }

        sender.sendMessage(Component.text()
                .color(NamedTextColor.GREEN)
                .content("✓ Warned " + targetName + " for: " + reason)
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