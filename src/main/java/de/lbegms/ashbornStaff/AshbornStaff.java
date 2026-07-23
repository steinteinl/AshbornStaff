package de.lbegms.ashbornStaff;

import de.lbegms.ashbornStaff.commands.*;
import de.lbegms.ashbornStaff.listeners.*;
import de.lbegms.ashbornStaff.manager.*;
import org.bukkit.plugin.java.JavaPlugin;

public final class AshbornStaff extends JavaPlugin {

    private static AshbornStaff instance;
    private StaffModeManager staffModeManager;
    private FreezeManager freezeManager;
    private StaffChatManager staffChatManager;
    private ConfigManager configManager;
    private PunishmentManager punishmentManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        this.configManager = new ConfigManager(this);
        this.punishmentManager = new PunishmentManager(this);
        this.staffModeManager = new StaffModeManager(this);
        this.freezeManager = new FreezeManager(this);
        this.staffChatManager = new StaffChatManager(this);

        // Core Commands
        getCommand("staffmode").setExecutor(new StaffModeCommand(this));
        getCommand("freeze").setExecutor(new FreezeCommand(this));
        getCommand("staffchat").setExecutor(new StaffChatCommand(this));
        getCommand("ashbornstaff").setExecutor(new AshbornStaffCommand(this));
        getCommand("invsee").setExecutor(new InvSeeCommand(this));

        // Punishment Commands
        getCommand("ashbornban").setExecutor(new BanCommand(this));
        getCommand("ashborntempban").setExecutor(new TempBanCommand(this));
        getCommand("ashbornmute").setExecutor(new MuteCommand(this));
        getCommand("ashborntempmute").setExecutor(new MuteCommand(this));
        getCommand("ashbornkick").setExecutor(new KickCommand(this));
        getCommand("ashbornwarn").setExecutor(new WarnCommand(this));
        getCommand("ashbornunban").setExecutor(new UnbanCommand(this));
        getCommand("ashbornunmute").setExecutor(new UnmuteCommand(this));
        getCommand("ashbornvanish").setExecutor(new VanishCommand(this));
        getCommand("ashbornrandomtp").setExecutor(new RandomTPCommand(this));

        // Listeners
        getServer().getPluginManager().registerEvents(new StaffModeListener(this), this);
        getServer().getPluginManager().registerEvents(new FreezeListener(this), this);
        getServer().getPluginManager().registerEvents(new InventoryListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(this), this);
        getServer().getPluginManager().registerEvents(new ChatListener(), this);

        getLogger().info("AshbornStaff has been enabled!");
    }

    @Override
    public void onDisable() {
        if (staffModeManager != null) {
            staffModeManager.disableAll();
        }
        getLogger().info("AshbornStaff has been disabled!");
    }

    public static AshbornStaff getInstance() { return instance; }
    public StaffModeManager getStaffModeManager() { return staffModeManager; }
    public FreezeManager getFreezeManager() { return freezeManager; }
    public StaffChatManager getStaffChatManager() { return staffChatManager; }
    public ConfigManager getConfigManager() { return configManager; }
    public PunishmentManager getPunishmentManager() { return punishmentManager; }
}