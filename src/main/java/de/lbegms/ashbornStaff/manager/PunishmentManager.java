package de.lbegms.ashbornStaff.manager;

import de.lbegms.ashbornStaff.AshbornStaff;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class PunishmentManager {

    private final AshbornStaff plugin;
    private File punishmentsFile;
    private FileConfiguration punishmentsConfig;

    // Aktive Mutes im RAM (UUID -> Reason)
    private final Map<UUID, String> activeMutes = new HashMap<>();
    // Aktive Warns (UUID -> List of warnings)
    private final Map<UUID, List<Warning>> activeWarns = new HashMap<>();

    public PunishmentManager(AshbornStaff plugin) {
        this.plugin = plugin;
        loadPunishments();
    }

    private void loadPunishments() {
        punishmentsFile = new File(plugin.getDataFolder(), "punishments.yml");
        if (!punishmentsFile.exists()) {
            try {
                punishmentsFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create punishments.yml!");
            }
        }
        punishmentsConfig = YamlConfiguration.loadConfiguration(punishmentsFile);

        // Lade aktive Mutes aus der Datei
        if (punishmentsConfig.contains("mutes")) {
            for (String uuidStr : punishmentsConfig.getConfigurationSection("mutes").getKeys(false)) {
                UUID uuid = UUID.fromString(uuidStr);
                String reason = punishmentsConfig.getString("mutes." + uuidStr + ".reason");
                activeMutes.put(uuid, reason);
            }
        }

        // Lade aktive Warns aus der Datei
        if (punishmentsConfig.contains("warns")) {
            for (String uuidStr : punishmentsConfig.getConfigurationSection("warns").getKeys(false)) {
                UUID uuid = UUID.fromString(uuidStr);
                List<Warning> warnings = new ArrayList<>();
                for (String key : punishmentsConfig.getConfigurationSection("warns." + uuidStr).getKeys(false)) {
                    String reason = punishmentsConfig.getString("warns." + uuidStr + "." + key + ".reason");
                    String staff = punishmentsConfig.getString("warns." + uuidStr + "." + key + ".staff");
                    long date = punishmentsConfig.getLong("warns." + uuidStr + "." + key + ".date");
                    warnings.add(new Warning(reason, staff, date));
                }
                activeWarns.put(uuid, warnings);
            }
        }
    }

    public void savePunishments() {
        try {
            punishmentsConfig.save(punishmentsFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save punishments.yml!");
        }
    }

    // === BAN ===
    public void banPlayer(UUID uuid, String name, String reason, String staffName) {
        String path = "bans." + uuid.toString();
        punishmentsConfig.set(path + ".name", name);
        punishmentsConfig.set(path + ".reason", reason);
        punishmentsConfig.set(path + ".banned_by", staffName);
        punishmentsConfig.set(path + ".date", System.currentTimeMillis());
        punishmentsConfig.set(path + ".type", "PERMANENT");
        savePunishments();
    }

    public void tempBanPlayer(UUID uuid, String name, String reason, String staffName, String duration, long unbanTime) {
        String path = "bans." + uuid.toString();
        punishmentsConfig.set(path + ".name", name);
        punishmentsConfig.set(path + ".reason", reason);
        punishmentsConfig.set(path + ".banned_by", staffName);
        punishmentsConfig.set(path + ".date", System.currentTimeMillis());
        punishmentsConfig.set(path + ".type", "TEMPORARY");
        punishmentsConfig.set(path + ".duration", duration);
        punishmentsConfig.set(path + ".unban_time", unbanTime);
        savePunishments();
    }

    public void unbanPlayer(UUID uuid) {
        punishmentsConfig.set("bans." + uuid.toString(), null);
        savePunishments();
    }

    public boolean isBanned(UUID uuid) {
        return punishmentsConfig.contains("bans." + uuid.toString());
    }

    public String getBanReason(UUID uuid) {
        return punishmentsConfig.getString("bans." + uuid + ".reason", "No reason");
    }

    public String getBanType(UUID uuid) {
        return punishmentsConfig.getString("bans." + uuid + ".type", "PERMANENT");
    }

    public long getUnbanTime(UUID uuid) {
        return punishmentsConfig.getLong("bans." + uuid + ".unban_time", 0);
    }

    public String getBanDuration(UUID uuid) {
        return punishmentsConfig.getString("bans." + uuid + ".duration", "Unknown");
    }

    public String getBanStaff(UUID uuid) {
        return punishmentsConfig.getString("bans." + uuid + ".banned_by", "Console");
    }

    // === MUTE ===
    public void mutePlayer(UUID uuid, String name, String reason, String staffName) {
        activeMutes.put(uuid, reason);
        String path = "mutes." + uuid.toString();
        punishmentsConfig.set(path + ".name", name);
        punishmentsConfig.set(path + ".reason", reason);
        punishmentsConfig.set(path + ".muted_by", staffName);
        punishmentsConfig.set(path + ".date", System.currentTimeMillis());
        punishmentsConfig.set(path + ".type", "PERMANENT");
        savePunishments();
    }

    public void tempMutePlayer(UUID uuid, String name, String reason, String staffName, String duration, long unmuteTime) {
        activeMutes.put(uuid, reason);
        String path = "mutes." + uuid.toString();
        punishmentsConfig.set(path + ".name", name);
        punishmentsConfig.set(path + ".reason", reason);
        punishmentsConfig.set(path + ".muted_by", staffName);
        punishmentsConfig.set(path + ".date", System.currentTimeMillis());
        punishmentsConfig.set(path + ".type", "TEMPORARY");
        punishmentsConfig.set(path + ".duration", duration);
        punishmentsConfig.set(path + ".unmute_time", unmuteTime);
        savePunishments();
    }

    public void unmutePlayer(UUID uuid) {
        activeMutes.remove(uuid);
        punishmentsConfig.set("mutes." + uuid.toString(), null);
        savePunishments();
    }

    public boolean isMuted(UUID uuid) {
        return activeMutes.containsKey(uuid);
    }

    public String getMuteReason(UUID uuid) {
        return activeMutes.getOrDefault(uuid, "No reason");
    }

    // === WARN ===
    public void warnPlayer(UUID uuid, String name, String reason, String staffName) {
        List<Warning> warnings = activeWarns.computeIfAbsent(uuid, k -> new ArrayList<>());
        warnings.add(new Warning(reason, staffName, System.currentTimeMillis()));

        String path = "warns." + uuid.toString() + "." + warnings.size();
        punishmentsConfig.set(path + ".reason", reason);
        punishmentsConfig.set(path + ".staff", staffName);
        punishmentsConfig.set(path + ".date", System.currentTimeMillis());
        savePunishments();
    }

    public List<Warning> getWarnings(UUID uuid) {
        return activeWarns.getOrDefault(uuid, new ArrayList<>());
    }

    public void clearWarnings(UUID uuid) {
        activeWarns.remove(uuid);
        punishmentsConfig.set("warns." + uuid.toString(), null);
        savePunishments();
    }

    // === KICK ===
    public void kickPlayer(UUID uuid, String name, String reason, String staffName) {
        String path = "kicks." + uuid.toString() + "." + System.currentTimeMillis();
        punishmentsConfig.set(path + ".name", name);
        punishmentsConfig.set(path + ".reason", reason);
        punishmentsConfig.set(path + ".kicked_by", staffName);
        punishmentsConfig.set(path + ".date", System.currentTimeMillis());
        savePunishments();
    }

    // === HISTORY ===
    public List<String> getHistory(UUID uuid) {
        List<String> history = new ArrayList<>();

        // Bans
        if (punishmentsConfig.contains("bans." + uuid.toString())) {
            String type = getBanType(uuid);
            String reason = getBanReason(uuid);
            String staff = getBanStaff(uuid);
            if (type.equals("TEMPORARY")) {
                history.add("§cTEMP-BAN: " + reason + " §7(by " + staff + ")");
            } else {
                history.add("§cBAN: " + reason + " §7(by " + staff + ")");
            }
        }

        // Mutes
        if (punishmentsConfig.contains("mutes." + uuid.toString())) {
            String reason = punishmentsConfig.getString("mutes." + uuid + ".reason", "");
            String staff = punishmentsConfig.getString("mutes." + uuid + ".muted_by", "");
            history.add("§eMUTE: " + reason + " §7(by " + staff + ")");
        }

        // Warns
        for (Warning warn : getWarnings(uuid)) {
            history.add("§6WARN: " + warn.reason + " §7(by " + warn.staff + ")");
        }

        // Kicks
        if (punishmentsConfig.contains("kicks." + uuid.toString())) {
            for (String key : punishmentsConfig.getConfigurationSection("kicks." + uuid.toString()).getKeys(false)) {
                String reason = punishmentsConfig.getString("kicks." + uuid + "." + key + ".reason", "");
                String staff = punishmentsConfig.getString("kicks." + uuid + "." + key + ".kicked_by", "");
                history.add("§aKICK: " + reason + " §7(by " + staff + ")");
            }
        }

        return history;
    }

    // Innere Klasse für Warns
    public static class Warning {
        public final String reason;
        public final String staff;
        public final long date;

        public Warning(String reason, String staff, long date) {
            this.reason = reason;
            this.staff = staff;
            this.date = date;
        }
    }
}