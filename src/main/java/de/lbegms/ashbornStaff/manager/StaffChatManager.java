package de.lbegms.ashbornStaff.manager;

import de.lbegms.ashbornStaff.AshbornStaff;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;

public class StaffChatManager {

    private final AshbornStaff plugin;
    private final Set<UUID> staffChatEnabled;

    public StaffChatManager(AshbornStaff plugin) {
        this.plugin = plugin;
        this.staffChatEnabled = new HashSet<>();
    }

    public void sendStaffChatMessage(Player sender, String message) {
        Component formatted = Component.text()
                .content("[SC] ")
                .color(NamedTextColor.GOLD)
                .decoration(TextDecoration.BOLD, true)
                .append(Component.text(sender.getName(), NamedTextColor.RED))
                .append(Component.text(" » ", NamedTextColor.DARK_GRAY))
                .append(Component.text(message, NamedTextColor.YELLOW))
                .build();

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (onlinePlayer.hasPermission("ashbornstaff.staffmode")) {
                onlinePlayer.sendMessage(formatted);
            }
        }

        Bukkit.getConsoleSender().sendMessage(formatted);
    }

    public void toggleStaffChat(Player player) {
        if (staffChatEnabled.contains(player.getUniqueId())) {
            staffChatEnabled.remove(player.getUniqueId());
            player.sendMessage(Component.text()
                    .content("➤ ")
                    .color(NamedTextColor.DARK_GRAY)
                    .append(Component.text("Staff Chat", NamedTextColor.GOLD, TextDecoration.BOLD))
                    .append(Component.text(" » ", NamedTextColor.DARK_GRAY))
                    .append(Component.text("Disabled", NamedTextColor.RED))
                    .build());
        } else {
            staffChatEnabled.add(player.getUniqueId());
            player.sendMessage(Component.text()
                    .content("➤ ")
                    .color(NamedTextColor.DARK_GRAY)
                    .append(Component.text("Staff Chat", NamedTextColor.GOLD, TextDecoration.BOLD))
                    .append(Component.text(" » ", NamedTextColor.DARK_GRAY))
                    .append(Component.text("Enabled", NamedTextColor.GREEN))
                    .build());
        }
    }

    public boolean isStaffChatEnabled(Player player) {
        return staffChatEnabled.contains(player.getUniqueId());
    }
}