package de.lbegms.ashbornStaff.listeners;

import de.lbegms.ashbornStaff.AshbornStaff;
import de.lbegms.ashbornStaff.manager.PunishmentManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;

public class PlayerJoinListener implements Listener {

    private final AshbornStaff plugin;

    public PlayerJoinListener(AshbornStaff plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerLogin(PlayerLoginEvent event) {
        Player player = event.getPlayer();
        PunishmentManager pm = plugin.getPunishmentManager();

        if (pm.isBanned(player.getUniqueId())) {
            String type = pm.getBanType(player.getUniqueId());
            String reason = pm.getBanReason(player.getUniqueId());
            String bannedBy = pm.getBanStaff(player.getUniqueId());

            if (type.equals("TEMPORARY")) {
                long unbanTime = pm.getUnbanTime(player.getUniqueId());
                if (System.currentTimeMillis() >= unbanTime) {
                    pm.unbanPlayer(player.getUniqueId());
                    return;
                }

                String duration = pm.getBanDuration(player.getUniqueId());
                event.disallow(PlayerLoginEvent.Result.KICK_BANNED,
                        Component.text()
                                .color(NamedTextColor.RED)
                                .content("✘ You are temporarily banned!\n\nDuration: " + duration + "\nReason: " + reason + "\nBanned by: " + bannedBy)
                                .build());
                return;
            }

            event.disallow(PlayerLoginEvent.Result.KICK_BANNED,
                    Component.text()
                            .color(NamedTextColor.RED)
                            .content("✘ You are permanently banned!\n\nReason: " + reason + "\nBanned by: " + bannedBy)
                            .build());
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // Auto-enable staff mode
        if (plugin.getConfig().getBoolean("settings.auto-enable-on-join", false) &&
                player.hasPermission("ashbornstaff.staffmode")) {
            plugin.getStaffModeManager().enableStaffMode(player);
        }

        // Staff join notification
        if (!player.hasMetadata("vanished") && player.hasPermission("ashbornstaff.staffmode")) {
            for (Player onlinePlayer : plugin.getServer().getOnlinePlayers()) {
                if (onlinePlayer.hasPermission("ashbornstaff.staffmode") && !onlinePlayer.equals(player)) {
                    onlinePlayer.sendMessage(Component.text()
                            .content("[Staff] ")
                            .color(NamedTextColor.GOLD)
                            .append(Component.text(player.getName() + " joined the server", NamedTextColor.YELLOW))
                            .build());
                }
            }
        }
    }
}