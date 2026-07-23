package de.lbegms.ashbornStaff.gui;

import de.lbegms.ashbornStaff.AshbornStaff;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.*;

public class TpHereGUI {

    private final AshbornStaff plugin;
    private final Inventory inventory;
    private final Map<Integer, Player> slotPlayerMap;

    public TpHereGUI(AshbornStaff plugin) {
        this.plugin = plugin;
        this.slotPlayerMap = new HashMap<>();
        this.inventory = Bukkit.createInventory(null, 54,
                Component.text("Teleport to you", NamedTextColor.GOLD));

        setupGUI();
    }

    private void setupGUI() {
        int slot = 0;
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (slot >= 54) break;

            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) head.getItemMeta();
            meta.setOwningPlayer(player);
            meta.displayName(Component.text(player.getName(), NamedTextColor.YELLOW, TextDecoration.BOLD));

            List<Component> lore = new ArrayList<>();
            lore.add(Component.text("World: " + player.getWorld().getName(), NamedTextColor.GRAY));
            lore.add(Component.text("Health: " + String.format("%.0f", player.getHealth()), NamedTextColor.RED));

            if (plugin.getStaffModeManager().isStaffMode(player)) {
                lore.add(Component.text("In Staff Mode", NamedTextColor.GOLD));
            }
            if (player.hasMetadata("vanished")) {
                lore.add(Component.text("Vanished", NamedTextColor.DARK_PURPLE));
            }

            lore.add(Component.empty());
            lore.add(Component.text("Click to teleport player to YOU!", NamedTextColor.GREEN));
            meta.lore(lore);

            head.setItemMeta(meta);
            inventory.setItem(slot, head);
            slotPlayerMap.put(slot, player);
            slot++;
        }
    }

    public void handleClick(int slot, Player staff) {
        Player target = slotPlayerMap.get(slot);
        if (target != null && target.isOnline()) {
            target.teleport(staff.getLocation());

            staff.sendMessage(Component.text()
                    .color(NamedTextColor.GREEN)
                    .content("➤ Teleported " + target.getName() + " to you!")
                    .build());

            target.sendMessage(Component.text()
                    .color(NamedTextColor.YELLOW)
                    .content("➤ You have been teleported to " + staff.getName() + "!")
                    .build());

            staff.closeInventory();
        }
    }

    public void open(Player player) {
        player.openInventory(inventory);
    }

    public Inventory getInventory() {
        return inventory;
    }
}