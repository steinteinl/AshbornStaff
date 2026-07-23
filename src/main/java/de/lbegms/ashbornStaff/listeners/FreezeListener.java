package de.lbegms.ashbornStaff.listeners;

import de.lbegms.ashbornStaff.AshbornStaff;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class FreezeListener implements Listener {

    private final AshbornStaff plugin;

    public FreezeListener(AshbornStaff plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        if (plugin.getFreezeManager().isFrozen(player)) {
            Location frozenLoc = plugin.getFreezeManager().getFrozenLocation(player);
            if (frozenLoc != null) {
                // Allow looking around but not moving
                if (event.getFrom().getX() != event.getTo().getX() ||
                        event.getFrom().getY() != event.getTo().getY() ||
                        event.getFrom().getZ() != event.getTo().getZ()) {
                    player.teleport(frozenLoc);
                }
            }
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (plugin.getFreezeManager().isFrozen(player)) {
            // Player left while frozen - notify staff
            for (Player onlinePlayer : plugin.getServer().getOnlinePlayers()) {
                if (onlinePlayer.hasPermission("ashbornstaff.staffmode")) {
                    onlinePlayer.sendMessage(net.kyori.adventure.text.Component.text()
                            .content("[Staff] ")
                            .color(net.kyori.adventure.text.format.NamedTextColor.RED)
                            .append(net.kyori.adventure.text.Component.text(player.getName() + " left while frozen!", net.kyori.adventure.text.format.NamedTextColor.DARK_RED))
                            .build());
                }
            }
        }
    }
}