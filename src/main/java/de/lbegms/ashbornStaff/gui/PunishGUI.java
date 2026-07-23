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
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.*;

public class PunishGUI {

    private final AshbornStaff plugin;
    private final Player target;
    private final Inventory inventory;

    public PunishGUI(AshbornStaff plugin, Player target) {
        this.plugin = plugin;
        this.target = target;
        this.inventory = Bukkit.createInventory(null, 27,
                Component.text("Punish: " + target.getName(), NamedTextColor.RED));
        setupGUI();
    }

    private void setupGUI() {
        // Spieler Kopf
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta headMeta = (SkullMeta) head.getItemMeta();
        headMeta.setOwningPlayer(target);
        headMeta.displayName(Component.text(target.getName(), NamedTextColor.YELLOW, TextDecoration.BOLD));
        headMeta.lore(Arrays.asList(
                Component.text("Click to kick", NamedTextColor.GRAY)
        ));
        head.setItemMeta(headMeta);
        inventory.setItem(4, head);

        // Warn
        inventory.setItem(11, createItem(Material.PAPER,
                Component.text("Warn", NamedTextColor.YELLOW),
                Component.text("Warn the player", NamedTextColor.GRAY)));

        // Mute
        inventory.setItem(12, createItem(Material.BOOK,
                Component.text("Mute", NamedTextColor.GOLD),
                Component.text("Mute the player", NamedTextColor.GRAY)));

        // Kick
        inventory.setItem(13, createItem(Material.IRON_BOOTS,
                Component.text("Kick", NamedTextColor.GREEN),
                Component.text("Kick the player", NamedTextColor.GRAY)));

        // Ban
        inventory.setItem(14, createItem(Material.IRON_AXE,
                Component.text("Ban", NamedTextColor.RED),
                Component.text("Ban the player", NamedTextColor.GRAY)));

        // History
        inventory.setItem(22, createItem(Material.BOOKSHELF,
                Component.text("History", NamedTextColor.AQUA),
                Component.text("View punishment history", NamedTextColor.GRAY)));

        // Glass Panes
        ItemStack glass = createItem(Material.GRAY_STAINED_GLASS_PANE, Component.text(" "));
        for (int i = 0; i < 27; i++) {
            if (inventory.getItem(i) == null) {
                inventory.setItem(i, glass);
            }
        }
    }

    public void handleClick(int slot, Player staff) {
        String reason = "Punished by " + staff.getName();

        switch (slot) {
            case 11 -> { // Warn
                staff.closeInventory();
                executeCommand(staff, "ashbornwarn " + target.getName() + " " + reason);
            }
            case 12 -> { // Mute
                staff.closeInventory();
                new DurationGUI(plugin, target, "mute", staff).open(staff);
            }
            case 13, 4 -> { // Kick
                staff.closeInventory();
                executeCommand(staff, "ashbornkick " + target.getName() + " " + reason);
            }
            case 14 -> { // Ban
                staff.closeInventory();
                new DurationGUI(plugin, target, "ban", staff).open(staff);
            }
            case 22 -> { // History
                staff.closeInventory();
                showHistory(staff);
            }
        }
    }

    private void showHistory(Player staff) {
        List<String> history = plugin.getPunishmentManager().getHistory(target.getUniqueId());
        staff.sendMessage(Component.text("━━━ Punishment History: " + target.getName() + " ━━━", NamedTextColor.GOLD));
        if (history.isEmpty()) {
            staff.sendMessage(Component.text("  No punishments found", NamedTextColor.GREEN));
        } else {
            for (String entry : history) {
                staff.sendMessage(Component.text("  " + entry, NamedTextColor.GRAY));
            }
        }
    }

    private void executeCommand(Player staff, String command) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            Bukkit.dispatchCommand(staff, command);
        });
    }

    private ItemStack createItem(Material material, Component name, Component... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(name.decoration(TextDecoration.ITALIC, false));
        List<Component> loreList = new ArrayList<>();
        for (Component line : lore) {
            loreList.add(line.decoration(TextDecoration.ITALIC, false));
        }
        meta.lore(loreList);
        item.setItemMeta(meta);
        return item;
    }

    public void open(Player player) {
        player.openInventory(inventory);
    }

    public Inventory getInventory() {
        return inventory;
    }

    public Player getTarget() {
        return target;
    }
}