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
import java.util.stream.Collectors;

public class StaffModeCommand implements CommandExecutor, TabCompleter {

    private final AshbornStaff plugin;

    public StaffModeCommand(AshbornStaff plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player)) {
                sender.sendMessage(Component.text("This command can only be executed by a player!", NamedTextColor.RED));
                return true;
            }

            Player player = (Player) sender;

            if (!player.hasPermission("ashbornstaff.staffmode")) {
                player.sendMessage(Component.text("You don't have permission to use this command!", NamedTextColor.RED));
                return true;
            }

            plugin.getStaffModeManager().toggleStaffMode(player);
            return true;
        }

        // Toggle for other player
        if (args.length == 1) {
            if (!sender.hasPermission("ashbornstaff.staffmode.others")) {
                sender.sendMessage(Component.text("You don't have permission to toggle staff mode for others!", NamedTextColor.RED));
                return true;
            }

            Player target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                sender.sendMessage(Component.text("Player not found!", NamedTextColor.RED));
                return true;
            }

            plugin.getStaffModeManager().toggleStaffMode(target);
            sender.sendMessage(Component.text()
                    .content("Toggled staff mode for ")
                    .color(NamedTextColor.GREEN)
                    .append(Component.text(target.getName(), NamedTextColor.YELLOW))
                    .build());
            return true;
        }

        return false;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1 && sender.hasPermission("ashbornstaff.staffmode.others")) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
}