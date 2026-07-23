package de.lbegms.ashbornStaff.commands;

import de.lbegms.ashbornStaff.AshbornStaff;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class VanishCommand implements CommandExecutor {

    private final AshbornStaff plugin;

    public VanishCommand(AshbornStaff plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!plugin.getConfigManager().isBuiltInCommandEnabled("vanish")) {
            sender.sendMessage(Component.text("This command is disabled!", NamedTextColor.RED));
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Only players can use this command!", NamedTextColor.RED));
            return true;
        }

        if (player.hasMetadata("vanished")) {
            // Unvanish
            player.removeMetadata("vanished", plugin);
            for (Player p : Bukkit.getOnlinePlayers()) {
                p.showPlayer(plugin, player);
            }
            player.sendMessage(Component.text()
                    .color(NamedTextColor.RED)
                    .content("➤ You are now visible")
                    .build());
        } else {
            // Vanish
            player.setMetadata("vanished", new org.bukkit.metadata.FixedMetadataValue(plugin, true));
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (!p.hasPermission("ashbornstaff.staffmode.bypass")) {
                    p.hidePlayer(plugin, player);
                }
            }
            player.sendMessage(Component.text()
                    .color(NamedTextColor.GREEN)
                    .content("➤ You are now invisible")
                    .build());
        }

        return true;
    }
}