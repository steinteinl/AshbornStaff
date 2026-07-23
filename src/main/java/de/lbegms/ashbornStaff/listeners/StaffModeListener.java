package de.lbegms.ashbornStaff.listeners;

import de.lbegms.ashbornStaff.AshbornStaff;
import de.lbegms.ashbornStaff.gui.PunishGUI;
import de.lbegms.ashbornStaff.gui.TeleportGUI;
import de.lbegms.ashbornStaff.gui.TpHereGUI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class StaffModeListener implements Listener {

    private final AshbornStaff plugin;
    private final Map<UUID, BukkitTask> followTasks = new HashMap<>();
    private final Map<UUID, Long> lastInteract = new HashMap<>();
    private static final long INTERACT_COOLDOWN = 200;

    public StaffModeListener(AshbornStaff plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        if (plugin.getStaffModeManager().isStaffMode(player)) {
            plugin.getStaffModeManager().disableStaffMode(player);
        }

        if (plugin.getFreezeManager().isFrozen(player)) {
            plugin.getFreezeManager().getFrozenPlayers().remove(player.getUniqueId());
        }

        BukkitTask task = followTasks.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
        }

        lastInteract.remove(player.getUniqueId());
    }

    @EventHandler
    public void onPlayerToggleSneak(PlayerToggleSneakEvent event) {
        Player player = event.getPlayer();
        if (event.isSneaking()) {
            BukkitTask task = followTasks.remove(player.getUniqueId());
            if (task != null) {
                task.cancel();
                player.sendMessage(Component.text()
                        .color(NamedTextColor.RED)
                        .content("➤ Stopped following")
                        .build());
            }
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (plugin.getStaffModeManager().isStaffMode(player) && !player.hasPermission("ashbornstaff.staffmode.bypass")) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (plugin.getStaffModeManager().isStaffMode(player) && !player.hasPermission("ashbornstaff.staffmode.bypass")) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onItemDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        if (plugin.getStaffModeManager().isStaffMode(player) && !player.hasPermission("ashbornstaff.staffmode.bypass")) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onItemPickup(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (plugin.getStaffModeManager().isStaffMode(player) && !player.hasPermission("ashbornstaff.staffmode.bypass")) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player player) {
            if (plugin.getStaffModeManager().isStaffMode(player) && !player.hasPermission("ashbornstaff.staffmode.bypass")) {
                Component title = event.getView().title();
                String titleStr = title.toString();
                if (!titleStr.contains("Punish:") && !titleStr.contains("Teleport") &&
                        !titleStr.contains("Duration:") && !titleStr.contains("Inventory")) {
                    event.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (plugin.getStaffModeManager().isStaffMode(player)) {
                event.setCancelled(true);
                if (event.getCause() == EntityDamageEvent.DamageCause.FIRE_TICK ||
                        event.getCause() == EntityDamageEvent.DamageCause.FIRE ||
                        event.getCause() == EntityDamageEvent.DamageCause.LAVA) {
                    player.setFireTicks(0);
                }
            }
        }
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player player) {
            if (plugin.getStaffModeManager().isStaffMode(player) && !player.hasPermission("ashbornstaff.staffmode.bypass")) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (plugin.getStaffModeManager().isStaffMode(player)) {
                event.setCancelled(true);
                player.setFoodLevel(20);
                player.setSaturation(20);
            }
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!plugin.getStaffModeManager().isStaffMode(player)) {
            return;
        }

        ItemStack item = event.getItem();
        if (item == null) {
            return;
        }

        event.setCancelled(true);

        String command = getItemCommand(item);

        switch (item.getType()) {
            case COMPASS -> {
                new TeleportGUI(plugin).open(player);
            }
            case BARRIER -> {
                plugin.getStaffModeManager().disableStaffMode(player);
            }
            case FEATHER -> {
                if (command != null && !command.isEmpty()) {
                    executeCommand(player, command.replace("%player%", player.getName()));
                } else {
                    plugin.getStaffModeManager().toggleVanish(player);
                }
            }
            case ENDER_PEARL -> {
                new TpHereGUI(plugin).open(player);
            }
            case CLOCK -> {
                player.sendMessage(Component.text("━━━ Online Staff ━━━", NamedTextColor.GOLD));
                for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                    if (onlinePlayer.hasPermission("ashbornstaff.staffmode")) {
                        String status = plugin.getStaffModeManager().isStaffMode(onlinePlayer) ? " (Staff Mode)" : "";
                        String vanished = onlinePlayer.hasMetadata("vanished") ? " [Vanished]" : "";
                        player.sendMessage(Component.text()
                                .content("  • ")
                                .color(NamedTextColor.DARK_GRAY)
                                .append(Component.text(onlinePlayer.getName(), NamedTextColor.YELLOW))
                                .append(Component.text(status + vanished, NamedTextColor.GRAY))
                                .build());
                    }
                }
            }
            case BOOK, PACKED_ICE, CHEST, ANVIL, LEAD -> {
                player.sendMessage(Component.text("Right-click a player to use this item!", NamedTextColor.YELLOW));
            }
            default -> {
                if (command != null && !command.isEmpty()) {
                    executeCommand(player, command.replace("%player%", player.getName()));
                }
            }
        }
    }

    @EventHandler
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        if (!plugin.getStaffModeManager().isStaffMode(player)) {
            return;
        }

        if (!(event.getRightClicked() instanceof Player target)) {
            return;
        }

        ItemStack item = player.getInventory().getItemInMainHand();
        if (item == null) {
            return;
        }

        long now = System.currentTimeMillis();
        Long last = lastInteract.get(player.getUniqueId());
        if (last != null && (now - last) < INTERACT_COOLDOWN) {
            event.setCancelled(true);
            return;
        }
        lastInteract.put(player.getUniqueId(), now);

        event.setCancelled(true);

        String command = getItemCommand(item);

        switch (item.getType()) {
            case BOOK -> {
                showPlayerInfo(player, target);
            }
            case PACKED_ICE -> {
                if (plugin.getFreezeManager().isFrozen(target)) {
                    plugin.getFreezeManager().unfreezePlayer(target, player);
                } else {
                    plugin.getFreezeManager().freezePlayer(target, player);
                }
            }
            case CHEST -> {
                if (command != null && !command.isEmpty()) {
                    executeCommand(player, command.replace("%player%", target.getName()));
                } else {
                    player.openInventory(target.getInventory());
                    player.sendMessage(Component.text()
                            .color(NamedTextColor.GREEN)
                            .content("➤ Opening inventory of " + target.getName())
                            .build());
                }
            }
            case ANVIL -> {
                PunishGUI gui = new PunishGUI(plugin, target);
                gui.open(player);
            }
            case LEAD -> {
                followPlayer(player, target);
            }
            default -> {
                if (command != null && !command.isEmpty()) {
                    executeCommand(player, command.replace("%player%", target.getName()));
                }
            }
        }
    }

    private String getItemCommand(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasLore()) return null;

        List<Component> lore = meta.lore();
        if (lore == null) return null;

        for (Component line : lore) {
            String text = PlainTextComponentSerializer.plainText().serialize(line);
            if (text.startsWith("CMD:")) {
                return text.substring(4).trim();
            }
        }
        return null;
    }

    private void executeCommand(Player player, String command) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            plugin.getLogger().info("[StaffMode] Executing: /" + command);
            Bukkit.dispatchCommand(player, command);
        });
    }

    private void followPlayer(Player staff, Player target) {
        BukkitTask oldTask = followTasks.remove(staff.getUniqueId());
        if (oldTask != null) {
            oldTask.cancel();
        }

        Location targetLoc = target.getLocation();
        Vector direction = targetLoc.getDirection().normalize();
        Vector right = new Vector(-direction.getZ(), 0, direction.getX()).normalize();
        Location beside = targetLoc.clone().add(right.multiply(2));
        beside.setDirection(targetLoc.getDirection());
        beside.setY(targetLoc.getY());

        staff.teleport(beside);
        staff.setSneaking(false);

        staff.sendMessage(Component.text()
                .color(NamedTextColor.GREEN)
                .content("➤ Now following " + target.getName() + " - Press SHIFT to stop")
                .build());

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!plugin.getStaffModeManager().isStaffMode(staff) || !target.isOnline()) {
                BukkitTask t = followTasks.remove(staff.getUniqueId());
                if (t != null) t.cancel();
                return;
            }

            if (staff.isSneaking()) {
                BukkitTask t = followTasks.remove(staff.getUniqueId());
                if (t != null) t.cancel();
                return;
            }

            Location currentLoc = target.getLocation();
            Vector dir = currentLoc.getDirection().normalize();
            Vector r = new Vector(-dir.getZ(), 0, dir.getX()).normalize();
            Location besideLoc = currentLoc.clone().add(r.multiply(2));
            besideLoc.setY(currentLoc.getY());
            besideLoc.setDirection(currentLoc.getDirection());

            if (staff.getLocation().distance(besideLoc) > 3) {
                staff.teleport(besideLoc);
            } else if (staff.getLocation().distance(besideLoc) > 1) {
                staff.setVelocity(besideLoc.toVector().subtract(staff.getLocation().toVector()).normalize().multiply(0.5));
            }
        }, 0L, 2L);

        followTasks.put(staff.getUniqueId(), task);
    }

    private void showPlayerInfo(Player staff, Player target) {
        staff.sendMessage(Component.text("━━━ Player Info: " + target.getName() + " ━━━", NamedTextColor.GOLD));
        staff.sendMessage(Component.text()
                .color(NamedTextColor.GRAY)
                .content("Health: " + String.format("%.1f/%.1f", target.getHealth(), target.getMaxHealth()))
                .build());
        staff.sendMessage(Component.text()
                .color(NamedTextColor.GRAY)
                .content("Food: " + target.getFoodLevel() + "/20")
                .build());
        staff.sendMessage(Component.text()
                .color(NamedTextColor.GRAY)
                .content("Gamemode: " + target.getGameMode().toString())
                .build());
        staff.sendMessage(Component.text()
                .color(NamedTextColor.GRAY)
                .content("Location: " + target.getWorld().getName() + " " +
                        target.getLocation().getBlockX() + " " +
                        target.getLocation().getBlockY() + " " +
                        target.getLocation().getBlockZ())
                .build());
    }
}