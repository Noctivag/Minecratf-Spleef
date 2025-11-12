package com.nextlevel.spleef;

import com.nextlevel.spleef.arena.ArenaManager;
import com.nextlevel.spleef.commands.SpleefAdminCommand;
import com.nextlevel.spleef.commands.SpleefCommand;
import com.nextlevel.spleef.config.ConfigManager;
import com.nextlevel.spleef.game.GameManager;
import com.nextlevel.spleef.gui.GUIManager;
import com.nextlevel.spleef.listeners.GameListener;
import com.nextlevel.spleef.listeners.PlayerListener;
import com.nextlevel.spleef.powerups.PowerUpManager;
import com.nextlevel.spleef.stats.StatsManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Level;

public class SpleefPlugin extends JavaPlugin {

    private static SpleefPlugin instance;

    private ConfigManager configManager;
    private ArenaManager arenaManager;
    private GameManager gameManager;
    private StatsManager statsManager;
    private GUIManager guiManager;
    private PowerUpManager powerUpManager;

    @Override
    public void onEnable() {
        instance = this;

        long startTime = System.currentTimeMillis();

        // Initialize managers
        try {
            this.configManager = new ConfigManager(this);
            this.arenaManager = new ArenaManager(this);
            this.gameManager = new GameManager(this);
            this.statsManager = new StatsManager(this);
            this.guiManager = new GUIManager(this);
            this.powerUpManager = new PowerUpManager(this);

            // Register commands
            registerCommands();

            // Register listeners
            registerListeners();

            long loadTime = System.currentTimeMillis() - startTime;
            getLogger().info("====================================");
            getLogger().info("Next Level Spleef Plugin Enabled!");
            getLogger().info("Version: " + getDescription().getVersion());
            getLogger().info("Loaded in " + loadTime + "ms");
            getLogger().info("Author: NextLevel");
            getLogger().info("====================================");

        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "Failed to initialize plugin!", e);
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    @Override
    public void onDisable() {
        // Stop all active games
        if (gameManager != null) {
            gameManager.stopAllGames();
        }

        // Save stats
        if (statsManager != null) {
            statsManager.saveAll();
        }

        // Save arenas
        if (arenaManager != null) {
            arenaManager.saveAll();
        }

        getLogger().info("Next Level Spleef Plugin Disabled!");
    }

    private void registerCommands() {
        getCommand("spleef").setExecutor(new SpleefCommand(this));
        getCommand("spleefadmin").setExecutor(new SpleefAdminCommand(this));
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new GameListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
    }

    public static SpleefPlugin getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public ArenaManager getArenaManager() {
        return arenaManager;
    }

    public GameManager getGameManager() {
        return gameManager;
    }

    public StatsManager getStatsManager() {
        return statsManager;
    }

    public GUIManager getGUIManager() {
        return guiManager;
    }

    public PowerUpManager getPowerUpManager() {
        return powerUpManager;
    }
}
