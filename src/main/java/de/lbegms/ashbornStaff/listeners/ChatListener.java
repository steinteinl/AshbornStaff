package de.lbegms.ashbornStaff.listeners;

import de.lbegms.ashbornStaff.AshbornStaff;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class ChatListener implements Listener {

    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();

        if (AshbornStaff.getInstance().getPunishmentManager().isMuted(player.getUniqueId())) {
            event.setCancelled(true);
            String reason = AshbornStaff.getInstance().getPunishmentManager().getMuteReason(player.getUniqueId());
            player.sendMessage(Component.text()
                    .color(NamedTextColor.RED)
                    .content("🔇 You are muted! Reason: " + reason)
                    .build());
        }
    }
}