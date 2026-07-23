package de.lbegms.ashbornStaff.manager;

import de.lbegms.ashbornStaff.AshbornStaff;
import org.bukkit.configuration.file.FileConfiguration;

public class ConfigManager {

    private final AshbornStaff plugin;
    private FileConfiguration config;

    public ConfigManager(AshbornStaff plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();
        this.config = plugin.getConfig();
    }

    public boolean isVanishOnStaffMode() {
        return config.getBoolean("settings.vanish-on-staff-mode", true);
    }

    public boolean isNightVisionEnabled() {
        return config.getBoolean("settings.night-vision", true);
    }

    public String getDiscordInvite() {
        return config.getString("settings.discord-invite", "discord.gg/ashborn");
    }

    // Prüft ob ein Built-in Command aktiviert ist
    public boolean isBuiltInCommandEnabled(String command) {
        return config.getBoolean("settings.built-in-commands." + command + ".enabled", false);
    }

    // Prüft ob Broadcast für einen Command aktiviert ist
    public boolean isBroadcastEnabled(String command) {
        return config.getBoolean("settings.built-in-commands." + command + ".broadcast", true);
    }

    // Command-Templates aus der Config
    public String getCommand(String key) {
        return config.getString("commands." + key, "");
    }

    public String buildCommand(String key, String playerName, String reason) {
        String template = getCommand(key);
        if (template.isEmpty()) return "";
        return template.replace("%player%", playerName).replace("%reason%", reason);
    }

    public String buildDurationCommand(String key, String playerName, String duration, String reason) {
        String template = getCommand(key);
        if (template.isEmpty()) return "";
        return template.replace("%player%", playerName)
                .replace("%duration%", duration)
                .replace("%reason%", reason);
    }
}