package de.lbegms.ashbornStaff.commands;

import de.lbegms.ashbornStaff.AshbornStaff;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class UnbanCommand implements CommandExecutor, TabCompleter {

    private final AshbornStaff plugin;

    public UnbanCommand(AshbornStaff plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length < 1) {
            sender.sendMessage(Component.text("Usage: /" + label + " <player>", NamedTextColor.RED));
            return true;
        }

        String targetName = args[0];
        OfflinePlayer target = Bukkit.getOfflinePlayer(targetName);

        if (!plugin.getPunishmentManager().isBanned(target.getUniqueId())) {
            sender.sendMessage(Component.text("Player is not banned!", NamedTextColor.RED));
            return true;
        }

        plugin.getPunishmentManager().unbanPlayer(target.getUniqueId());

        Bukkit.broadcast(Component.text()
                .color(NamedTextColor.GREEN)
                .content("✓ " + targetName + " was unbanned by " + sender.getName())
                .build());

        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        // TODO: Banned players auflisten
        return new ArrayList<>();
    }
}