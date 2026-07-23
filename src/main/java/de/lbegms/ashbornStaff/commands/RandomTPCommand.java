package de.lbegms.ashbornStaff.commands;

import de.lbegms.ashbornStaff.AshbornStaff;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class RandomTPCommand implements CommandExecutor {

    private final AshbornStaff plugin;
    private final Random random = new Random();

    public RandomTPCommand(AshbornStaff plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!plugin.getConfigManager().isBuiltInCommandEnabled("randomtp")) {
            sender.sendMessage(Component.text("This command is disabled!", NamedTextColor.RED));
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Only players can use this command!", NamedTextColor.RED));
            return true;
        }

        World world = player.getWorld();
        int maxRange = 5000;

        Location randomLocation = findSafeLocation(world, maxRange);

        if (randomLocation != null) {
            player.teleport(randomLocation);
            player.sendMessage(Component.text()
                    .color(NamedTextColor.GREEN)
                    .content("➤ Teleported to a random location!")
                    .build());
        } else {
            player.sendMessage(Component.text()
                    .color(NamedTextColor.RED)
                    .content("Could not find a safe location! Try again.")
                    .build());
        }

        return true;
    }

    private Location findSafeLocation(World world, int maxRange) {
        for (int i = 0; i < 20; i++) {
            int x = random.nextInt(maxRange * 2) - maxRange;
            int z = random.nextInt(maxRange * 2) - maxRange;

            // Höchsten Block finden
            int y = world.getHighestBlockYAt(x, z);

            // Prüfe ob sicher (kein Wasser/Lava)
            Block block = world.getBlockAt(x, y - 1, z);
            Block air = world.getBlockAt(x, y, z);
            Block above = world.getBlockAt(x, y + 1, z);

            if (block.getType().isSolid() &&
                    air.getType() == Material.AIR &&
                    above.getType() == Material.AIR &&
                    block.getType() != Material.LAVA &&
                    block.getType() != Material.WATER) {
                return new Location(world, x + 0.5, y, z + 0.5);
            }
        }
        return null;
    }
}