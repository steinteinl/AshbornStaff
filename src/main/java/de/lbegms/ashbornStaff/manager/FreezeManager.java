package de.lbegms.ashbornStaff.manager;

import de.lbegms.ashbornStaff.AshbornStaff;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.*;

public class FreezeManager {

    private final AshbornStaff plugin;
    private final Set<UUID> frozenPlayers;
    private final Map<UUID, Location> frozenLocations;

    public FreezeManager(AshbornStaff plugin) {
        this.plugin = plugin;
        this.frozenPlayers = new HashSet<>();
        this.frozenLocations = new HashMap<>();
    }

    public void freezePlayer(Player target, Player staff) {
        if (isFrozen(target)) {
            staff.sendMessage(Component.text("This player is already frozen!", NamedTextColor.RED));
            return;
        }

        frozenPlayers.add(target.getUniqueId());
        frozenLocations.put(target.getUniqueId(), target.getLocation().clone());

        target.sendMessage(Component.text()
                .color(NamedTextColor.RED)
                .content("✘ You have been frozen by a staff member! ✘")
                .build());

        target.sendMessage(Component.text()
                .color(NamedTextColor.YELLOW)
                .content("Do not disconnect! Join our Discord: discord.gg/ashborn")
                .build());

        Title title = Title.title(
                Component.text("✘ FROZEN ✘", NamedTextColor.RED, TextDecoration.BOLD),
                Component.text("Do not disconnect!", NamedTextColor.YELLOW),
                Title.Times.times(Duration.ofMillis(500), Duration.ofMillis(3500), Duration.ofMillis(500))
        );
        target.showTitle(title);

        staff.sendMessage(Component.text()
                .color(NamedTextColor.GREEN)
                .content("➤ Frozen: " + target.getName())
                .build());

        // Zeige LibertyBans History via Command
        Bukkit.getScheduler().runTask(plugin, () -> {
            Bukkit.dispatchCommand(staff, "history " + target.getName());
        });

        notifyStaff(staff, target, true);
    }

    public void unfreezePlayer(Player target, Player staff) {
        if (!isFrozen(target)) {
            staff.sendMessage(Component.text("This player is not frozen!", NamedTextColor.RED));
            return;
        }

        frozenPlayers.remove(target.getUniqueId());
        frozenLocations.remove(target.getUniqueId());

        target.sendMessage(Component.text("✔ You have been unfrozen.", NamedTextColor.GREEN));
        target.resetTitle();

        staff.sendMessage(Component.text()
                .color(NamedTextColor.GREEN)
                .content("➤ Unfrozen: " + target.getName())
                .build());

        notifyStaff(staff, target, false);
    }

    private void notifyStaff(Player staff, Player target, boolean frozen) {
        Component message = Component.text()
                .color(NamedTextColor.GOLD)
                .content("[Staff] " + staff.getName() + (frozen ? " froze " : " unfroze ") + target.getName())
                .build();

        for (UUID uuid : plugin.getStaffModeManager().getStaffPlayers()) {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null && !p.equals(staff)) {
                p.sendMessage(message);
            }
        }
    }

    public boolean isFrozen(Player player) {
        return frozenPlayers.contains(player.getUniqueId());
    }

    public Location getFrozenLocation(Player player) {
        return frozenLocations.get(player.getUniqueId());
    }

    public Set<UUID> getFrozenPlayers() {
        return Collections.unmodifiableSet(frozenPlayers);
    }
}