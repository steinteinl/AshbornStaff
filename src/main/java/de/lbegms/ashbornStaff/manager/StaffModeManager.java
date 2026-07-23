package de.lbegms.ashbornStaff.manager;

import de.lbegms.ashbornStaff.AshbornStaff;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.*;

public class StaffModeManager {

    private final AshbornStaff plugin;
    private final Set<UUID> staffPlayers;
    private final Map<UUID, ItemStack[]> savedInventories;
    private final Map<UUID, ItemStack[]> savedArmor;
    private final Map<UUID, GameMode> savedGameModes;

    public StaffModeManager(AshbornStaff plugin) {
        this.plugin = plugin;
        this.staffPlayers = new HashSet<>();
        this.savedInventories = new HashMap<>();
        this.savedArmor = new HashMap<>();
        this.savedGameModes = new HashMap<>();
    }

    public void enableStaffMode(Player player) {
        if (isStaffMode(player)) {
            return;
        }

        savedInventories.put(player.getUniqueId(), player.getInventory().getContents().clone());
        savedArmor.put(player.getUniqueId(), player.getInventory().getArmorContents().clone());
        savedGameModes.put(player.getUniqueId(), player.getGameMode());

        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        giveStaffItems(player);

        player.setGameMode(GameMode.SURVIVAL);
        player.setAllowFlight(true);
        player.setFlying(true);
        player.setInvulnerable(true);

        if (plugin.getConfigManager().isNightVisionEnabled()) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, PotionEffect.INFINITE_DURATION, 0, false, false, false));
        }

        if (plugin.getConfigManager().isVanishOnStaffMode()) {
            player.setMetadata("vanished", new FixedMetadataValue(plugin, true));
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (!p.hasPermission("ashbornstaff.staffmode.bypass")) {
                    p.hidePlayer(plugin, player);
                }
            }
        }

        staffPlayers.add(player.getUniqueId());

        player.sendMessage(Component.text()
                .content("➤ ")
                .color(NamedTextColor.DARK_GRAY)
                .append(Component.text("Staff Mode", NamedTextColor.GOLD, TextDecoration.BOLD))
                .append(Component.text(" » ", NamedTextColor.DARK_GRAY))
                .append(Component.text("Enabled", NamedTextColor.GREEN))
                .build());

        notifyStaff(player, true);
    }

    public void disableStaffMode(Player player) {
        if (!isStaffMode(player)) {
            return;
        }

        ItemStack[] savedInv = savedInventories.get(player.getUniqueId());
        ItemStack[] savedArm = savedArmor.get(player.getUniqueId());
        GameMode savedGameMode = savedGameModes.get(player.getUniqueId());

        player.getInventory().clear();
        player.getInventory().setArmorContents(null);

        if (savedInv != null) {
            player.getInventory().setContents(savedInv);
        }
        if (savedArm != null) {
            player.getInventory().setArmorContents(savedArm);
        }

        if (savedGameMode != null) {
            player.setGameMode(savedGameMode);
        } else {
            player.setGameMode(GameMode.SURVIVAL);
        }

        player.setAllowFlight(false);
        player.setFlying(false);
        player.setInvulnerable(false);
        player.removePotionEffect(PotionEffectType.NIGHT_VISION);

        if (player.hasMetadata("vanished")) {
            player.removeMetadata("vanished", plugin);
            for (Player p : Bukkit.getOnlinePlayers()) {
                p.showPlayer(plugin, player);
            }
        }

        staffPlayers.remove(player.getUniqueId());
        savedInventories.remove(player.getUniqueId());
        savedArmor.remove(player.getUniqueId());
        savedGameModes.remove(player.getUniqueId());

        player.sendMessage(Component.text()
                .content("➤ ")
                .color(NamedTextColor.DARK_GRAY)
                .append(Component.text("Staff Mode", NamedTextColor.GOLD, TextDecoration.BOLD))
                .append(Component.text(" » ", NamedTextColor.DARK_GRAY))
                .append(Component.text("Disabled", NamedTextColor.RED))
                .build());

        notifyStaff(player, false);
    }

    public void toggleStaffMode(Player player) {
        if (isStaffMode(player)) {
            disableStaffMode(player);
        } else {
            enableStaffMode(player);
        }
    }

    public void toggleVanish(Player player) {
        if (player.hasMetadata("vanished")) {
            player.removeMetadata("vanished", plugin);
            for (Player p : Bukkit.getOnlinePlayers()) {
                p.showPlayer(plugin, player);
            }
            player.sendMessage(Component.text()
                    .color(NamedTextColor.RED)
                    .content("➤ Vanish disabled")
                    .build());
        } else {
            player.setMetadata("vanished", new FixedMetadataValue(plugin, true));
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (!p.hasPermission("ashbornstaff.staffmode.bypass")) {
                    p.hidePlayer(plugin, player);
                }
            }
            player.sendMessage(Component.text()
                    .color(NamedTextColor.GREEN)
                    .content("➤ Vanish enabled")
                    .build());
        }
    }

    private void giveStaffItems(Player player) {
        PlayerInventory inv = player.getInventory();
        ConfigurationSection itemsSection = plugin.getConfig().getConfigurationSection("items");

        if (itemsSection == null) {
            setDefaultItems(inv);
            return;
        }

        for (String key : itemsSection.getKeys(false)) {
            ConfigurationSection itemConfig = itemsSection.getConfigurationSection(key);
            if (itemConfig == null) continue;

            int slot = itemConfig.getInt("slot", -1);
            if (slot < 0 || slot > 8) continue;

            String materialName = itemConfig.getString("material", "BARRIER");
            Material material;
            try {
                material = Material.valueOf(materialName.toUpperCase());
            } catch (IllegalArgumentException e) {
                material = Material.BARRIER;
            }

            String name = itemConfig.getString("name", "✦ Item ✦");
            String command = itemConfig.getString("command", "");

            ItemStack item = createItem(material,
                    Component.text(name, NamedTextColor.GOLD),
                    Component.text("Right-click to use", NamedTextColor.GRAY));

            if (!command.isEmpty()) {
                addCommandLore(item, command);
            }

            inv.setItem(slot, item);
        }
    }

    private void setDefaultItems(PlayerInventory inv) {
        // Slot 0 - Teleporter
        inv.setItem(0, createItem(Material.COMPASS,
                Component.text("✦ Teleporter ✦", NamedTextColor.GOLD),
                Component.text("Click to open teleport menu", NamedTextColor.GRAY)));

        // Slot 1 - Inspector
        inv.setItem(1, createItem(Material.BOOK,
                Component.text("✦ Inspector ✦", NamedTextColor.AQUA),
                Component.text("Right-click player to inspect", NamedTextColor.GRAY)));

        // Slot 2 - Freeze
        inv.setItem(2, createItem(Material.PACKED_ICE,
                Component.text("✦ Freeze ✦", NamedTextColor.BLUE),
                Component.text("Right-click player to freeze", NamedTextColor.GRAY)));

        // Slot 3 - InvSee
        ItemStack chest = createItem(Material.CHEST,
                Component.text("✦ InvSee ✦", NamedTextColor.GREEN),
                Component.text("Right-click player to see inventory", NamedTextColor.GRAY));
        addCommandLore(chest, "invsee %player%");
        inv.setItem(3, chest);

        // Slot 4 - Punish
        inv.setItem(4, createItem(Material.ANVIL,
                Component.text("✦ Punish ✦", NamedTextColor.RED),
                Component.text("Right-click player to punish", NamedTextColor.GRAY)));

        // Slot 5 - Leave Staff Mode
        inv.setItem(5, createItem(Material.BARRIER,
                Component.text("✦ Leave Staff Mode ✦", NamedTextColor.DARK_RED),
                Component.text("Click to leave staff mode", NamedTextColor.GRAY)));

        // Slot 6 - Vanish
        ItemStack feather = createItem(Material.FEATHER,
                Component.text("✦ Vanish ✦", NamedTextColor.DARK_PURPLE),
                Component.text("Click to toggle vanish", NamedTextColor.GRAY));
        addCommandLore(feather, "ashbornvanish");
        inv.setItem(6, feather);

        // Slot 7 - TpHere
        inv.setItem(7, createItem(Material.ENDER_PEARL,
                Component.text("✦ TpHere ✦", NamedTextColor.LIGHT_PURPLE),
                Component.text("Click to teleport players to you", NamedTextColor.GRAY)));

        // Slot 8 - Staff List
        inv.setItem(8, createItem(Material.CLOCK,
                Component.text("✦ Staff List ✦", NamedTextColor.WHITE),
                Component.text("Click to view online staff", NamedTextColor.GRAY)));
    }

    private void addCommandLore(ItemStack item, String command) {
        ItemMeta meta = item.getItemMeta();
        List<Component> lore = meta.lore();
        if (lore == null) lore = new ArrayList<>();
        lore.add(Component.text("CMD:" + command, NamedTextColor.DARK_GRAY));
        meta.lore(lore);
        item.setItemMeta(meta);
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

    public boolean isStaffMode(Player player) {
        return staffPlayers.contains(player.getUniqueId());
    }

    public Set<UUID> getStaffPlayers() {
        return Collections.unmodifiableSet(staffPlayers);
    }

    public void disableAll() {
        new HashSet<>(staffPlayers).forEach(uuid -> {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                disableStaffMode(player);
            }
        });
    }

    private void notifyStaff(Player player, boolean entered) {
        Component message = Component.text()
                .content("[Staff] ")
                .color(NamedTextColor.GOLD)
                .append(Component.text(player.getName(), NamedTextColor.YELLOW))
                .append(Component.text(entered ? " entered" : " left", NamedTextColor.GRAY))
                .append(Component.text(" staff mode", NamedTextColor.GRAY))
                .build();

        for (UUID uuid : staffPlayers) {
            Player staff = Bukkit.getPlayer(uuid);
            if (staff != null && !staff.equals(player)) {
                staff.sendMessage(message);
            }
        }

        Bukkit.getConsoleSender().sendMessage(message);
    }
}