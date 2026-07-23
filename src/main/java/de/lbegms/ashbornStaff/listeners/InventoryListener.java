package de.lbegms.ashbornStaff.listeners;

import de.lbegms.ashbornStaff.AshbornStaff;
import de.lbegms.ashbornStaff.gui.DurationGUI;
import de.lbegms.ashbornStaff.gui.PunishGUI;
import de.lbegms.ashbornStaff.gui.TeleportGUI;
import de.lbegms.ashbornStaff.gui.TpHereGUI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;

public class InventoryListener implements Listener {

    private final AshbornStaff plugin;

    public InventoryListener(AshbornStaff plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        Component title = event.getView().title();
        String titleStr = PlainTextComponentSerializer.plainText().serialize(title);

        // Teleport GUI (zu Spieler)
        if (titleStr.contains("Teleport to Player")) {
            event.setCancelled(true);
            if (event.getCurrentItem() != null && event.getCurrentItem().getType() == Material.PLAYER_HEAD) {
                TeleportGUI teleportGUI = new TeleportGUI(plugin);
                teleportGUI.handleClick(event.getSlot(), player);
            }
            return;
        }

        // TpHere GUI (Spieler zu dir)
        if (titleStr.contains("Teleport to you")) {
            event.setCancelled(true);
            if (event.getCurrentItem() != null && event.getCurrentItem().getType() == Material.PLAYER_HEAD) {
                TpHereGUI tpHereGUI = new TpHereGUI(plugin);
                tpHereGUI.handleClick(event.getSlot(), player);
            }
            return;
        }

        // Duration GUI
        if (titleStr.contains("Duration:")) {
            event.setCancelled(true);
            if (event.getCurrentItem() != null && event.getCurrentItem().getType() != Material.GRAY_STAINED_GLASS_PANE) {
                String[] parts = titleStr.split(" Duration: ");
                if (parts.length == 2) {
                    String typeStr = parts[0].toLowerCase();
                    String targetName = parts[1].trim();

                    Player target = plugin.getServer().getPlayer(targetName);
                    if (target != null) {
                        DurationGUI durationGUI = new DurationGUI(plugin, target, typeStr, player);
                        durationGUI.handleClick(event.getSlot(), player);
                    }
                }
            }
            return;
        }

        // Punish GUI
        if (titleStr.contains("Punish:")) {
            event.setCancelled(true);
            if (event.getCurrentItem() != null && event.getCurrentItem().getType() != Material.GRAY_STAINED_GLASS_PANE) {
                String targetName = titleStr.replace("Punish: ", "").trim();
                Player target = plugin.getServer().getPlayer(targetName);
                if (target != null) {
                    PunishGUI punishGUI = new PunishGUI(plugin, target);
                    punishGUI.handleClick(event.getSlot(), player);
                }
            }
            return;
        }

        // StaffMode Inventar-Schutz
        if (plugin.getStaffModeManager().isStaffMode(player) && !player.hasPermission("ashbornstaff.staffmode.bypass")) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getWhoClicked() instanceof Player player) {
            if (plugin.getStaffModeManager().isStaffMode(player) && !player.hasPermission("ashbornstaff.staffmode.bypass")) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPlayerSwapHandItems(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        if (plugin.getStaffModeManager().isStaffMode(player) && !player.hasPermission("ashbornstaff.staffmode.bypass")) {
            event.setCancelled(true);
        }
    }
}