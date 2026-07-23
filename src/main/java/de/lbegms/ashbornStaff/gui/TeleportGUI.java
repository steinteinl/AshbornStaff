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

public class TeleportGUI {

    private final AshbornStaff plugin;
    private final Inventory inventory;
    private final Map<Integer, Player> slotPlayerMap;

    public TeleportGUI(AshbornStaff plugin) {
        this.plugin = plugin;
        this.slotPlayerMap = new HashMap<>();

        // Immer 54 Slots (6 Reihen) für maximale Spieleranzahl
        this.inventory = Bukkit.createInventory(null, 54,
                Component.text("Teleport to Player", NamedTextColor.GOLD));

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

            lore.add(Component.empty());
            lore.add(Component.text("Click to teleport!", NamedTextColor.GREEN));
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
            staff.teleport(target.getLocation());
            staff.sendMessage(Component.text()
                    .color(NamedTextColor.GREEN)
                    .content("➤ Teleported to " + target.getName())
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