package de.lbegms.ashbornStaff.commands;

import de.lbegms.ashbornStaff.AshbornStaff;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class StaffChatCommand implements CommandExecutor {

    private final AshbornStaff plugin;

    public StaffChatCommand(AshbornStaff plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Component.text("This command can only be executed by a player!", NamedTextColor.RED));
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("ashbornstaff.staffmode")) {
            player.sendMessage(Component.text("You don't have permission to use staff chat!", NamedTextColor.RED));
            return true;
        }

        if (args.length == 0) {
            plugin.getStaffChatManager().toggleStaffChat(player);
            return true;
        }

        // Send message to staff chat
        String message = String.join(" ", args);
        plugin.getStaffChatManager().sendStaffChatMessage(player, message);
        return true;
    }
}