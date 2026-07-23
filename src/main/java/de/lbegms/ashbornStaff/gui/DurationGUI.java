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

import java.util.ArrayList;
import java.util.List;

public class DurationGUI {

    private final AshbornStaff plugin;
    private final Player target;
    private final String commandType;
    private final Player staff;
    private final Inventory inventory;

    public DurationGUI(AshbornStaff plugin, Player target, String commandType, Player staff) {
        this.plugin = plugin;
        this.target = target;
        this.commandType = commandType;
        this.staff = staff;

        String typeDisplay = commandType.equals("ban") ? "Ban" : "Mute";
        this.inventory = Bukkit.createInventory(null, 27,
                Component.text(typeDisplay + " Duration: " + target.getName(), NamedTextColor.RED));
        setupGUI();
    }

    private void setupGUI() {
        inventory.setItem(10, createDurationItem(Material.CLOCK, Component.text("1 Hour", NamedTextColor.GREEN), "1h"));
        inventory.setItem(11, createDurationItem(Material.CLOCK, Component.text("6 Hours", NamedTextColor.GREEN), "6h"));
        inventory.setItem(12, createDurationItem(Material.CLOCK, Component.text("12 Hours", NamedTextColor.YELLOW), "12h"));
        inventory.setItem(13, createDurationItem(Material.DAYLIGHT_DETECTOR, Component.text("1 Day", NamedTextColor.YELLOW), "1d"));
        inventory.setItem(14, createDurationItem(Material.DAYLIGHT_DETECTOR, Component.text("3 Days", NamedTextColor.GOLD), "3d"));
        inventory.setItem(15, createDurationItem(Material.DAYLIGHT_DETECTOR, Component.text("7 Days", NamedTextColor.GOLD), "7d"));
        inventory.setItem(16, createDurationItem(Material.DAYLIGHT_DETECTOR, Component.text("30 Days", NamedTextColor.RED), "30d"));

        String typeDisplay = commandType.equals("ban") ? "Ban" : "Mute";
        inventory.setItem(22, createItem(Material.BARRIER,
                Component.text("Permanent", NamedTextColor.DARK_RED, TextDecoration.BOLD),
                Component.text("Permanent " + typeDisplay.toLowerCase(), NamedTextColor.GRAY)));

        inventory.setItem(26, createItem(Material.ARROW, Component.text("Back", NamedTextColor.GRAY)));

        ItemStack glass = createItem(Material.GRAY_STAINED_GLASS_PANE, Component.text(" "));
        for (int i = 0; i < 27; i++) {
            if (inventory.getItem(i) == null) {
                inventory.setItem(i, glass);
            }
        }
    }

    public void handleClick(int slot, Player player) {
        String duration = null;

        switch (slot) {
            case 10 -> duration = "1h";
            case 11 -> duration = "6h";
            case 12 -> duration = "12h";
            case 13 -> duration = "1d";
            case 14 -> duration = "3d";
            case 15 -> duration = "7d";
            case 16 -> duration = "30d";
            case 22 -> duration = "permanent";
            case 26 -> {
                player.closeInventory();
                new PunishGUI(plugin, target).open(player);
                return;
            }
            default -> { return; }
        }

        player.closeInventory();

        String reason = "Punished by " + staff.getName();
        String command;

        if (duration.equals("permanent")) {
            command = "ashborn" + commandType + " " + target.getName() + " " + reason;
        } else {
            command = "ashborntemp" + commandType + " " + target.getName() + " " + duration + " " + reason;
        }

        final String finalCommand = command;
        Bukkit.getScheduler().runTask(plugin, () -> {
            Bukkit.dispatchCommand(staff, finalCommand);
        });
    }

    private ItemStack createDurationItem(Material material, Component name, String duration) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(name.decoration(TextDecoration.ITALIC, false));
        List<Component> lore = new ArrayList<>();
        lore.add(Component.text("Duration: " + duration, NamedTextColor.GRAY));
        lore.add(Component.empty());
        lore.add(Component.text("Click to apply", NamedTextColor.GREEN));
        meta.lore(lore);
        item.setItemMeta(meta);
        return item;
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
}