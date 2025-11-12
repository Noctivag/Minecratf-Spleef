package com.nextlevel.spleef.config;

import com.nextlevel.spleef.SpleefPlugin;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;

public class ConfigManager {

    private final SpleefPlugin plugin;
    private FileConfiguration config;
    private FileConfiguration arenasConfig;
    private FileConfiguration statsConfig;
    private FileConfiguration messagesConfig;

    private File arenasFile;
    private File statsFile;
    private File messagesFile;

    public ConfigManager(SpleefPlugin plugin) {
        this.plugin = plugin;
        loadConfigs();
    }

    public void loadConfigs() {
        // Save default config
        plugin.saveDefaultConfig();
        this.config = plugin.getConfig();

        // Create custom config files
        createCustomConfig("arenas.yml");
        createCustomConfig("stats.yml");
        createCustomConfig("messages.yml");

        // Load custom configs
        this.arenasFile = new File(plugin.getDataFolder(), "arenas.yml");
        this.statsFile = new File(plugin.getDataFolder(), "stats.yml");
        this.messagesFile = new File(plugin.getDataFolder(), "messages.yml");

        this.arenasConfig = YamlConfiguration.loadConfiguration(arenasFile);
        this.statsConfig = YamlConfiguration.loadConfiguration(statsFile);
        this.messagesConfig = YamlConfiguration.loadConfiguration(messagesFile);

        setDefaults();
    }

    private void createCustomConfig(String fileName) {
        File file = new File(plugin.getDataFolder(), fileName);
        if (!file.exists()) {
            file.getParentFile().mkdirs();
            plugin.saveResource(fileName, false);
        }
    }

    private void setDefaults() {
        // Set default config values if not present
        config.addDefault("game.min-players", 2);
        config.addDefault("game.max-players", 8);
        config.addDefault("game.countdown-time", 10);
        config.addDefault("game.max-game-time", 300);
        config.addDefault("game.respawn-delay", 3);
        config.addDefault("game.enable-powerups", true);
        config.addDefault("game.powerup-spawn-chance", 0.15);
        config.addDefault("game.enable-stats", true);
        config.addDefault("game.broadcast-winner", true);

        config.addDefault("arena.default-floor-material", "SNOW_BLOCK");
        config.addDefault("arena.regenerate-on-end", true);
        config.addDefault("arena.fall-damage", false);
        config.addDefault("arena.pvp-enabled", false);
        config.addDefault("arena.block-place", false);
        config.addDefault("arena.item-drop", false);
        config.addDefault("arena.item-pickup", false);

        config.addDefault("messages.prefix", "&8[&6Spleef&8] &7");
        config.addDefault("messages.game-starting", "Game starting in {time} seconds!");
        config.addDefault("messages.game-started", "Game has started! Break blocks under your opponents!");
        config.addDefault("messages.player-eliminated", "&c{player} has been eliminated!");
        config.addDefault("messages.player-won", "&a{player} has won the game!");
        config.addDefault("messages.not-enough-players", "&cNot enough players to start!");
        config.addDefault("messages.already-in-game", "&cYou are already in a game!");
        config.addDefault("messages.game-full", "&cThis game is full!");
        config.addDefault("messages.joined-game", "&aYou joined the game!");
        config.addDefault("messages.left-game", "&eYou left the game!");

        config.addDefault("powerups.double-jump.enabled", true);
        config.addDefault("powerups.double-jump.duration", 10);
        config.addDefault("powerups.speed.enabled", true);
        config.addDefault("powerups.speed.duration", 8);
        config.addDefault("powerups.speed.amplifier", 2);
        config.addDefault("powerups.multi-break.enabled", true);
        config.addDefault("powerups.multi-break.duration", 5);
        config.addDefault("powerups.multi-break.radius", 1);
        config.addDefault("powerups.freeze.enabled", true);
        config.addDefault("powerups.freeze.duration", 3);

        config.options().copyDefaults(true);
        saveConfig();
    }

    public void saveConfig() {
        plugin.saveConfig();
    }

    public void saveArenas() {
        try {
            arenasConfig.save(arenasFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save arenas.yml!");
            e.printStackTrace();
        }
    }

    public void saveStats() {
        try {
            statsConfig.save(statsFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save stats.yml!");
            e.printStackTrace();
        }
    }

    public void saveMessages() {
        try {
            messagesConfig.save(messagesFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save messages.yml!");
            e.printStackTrace();
        }
    }

    public void reload() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();
        this.arenasConfig = YamlConfiguration.loadConfiguration(arenasFile);
        this.statsConfig = YamlConfiguration.loadConfiguration(statsFile);
        this.messagesConfig = YamlConfiguration.loadConfiguration(messagesFile);
    }

    public FileConfiguration getConfig() {
        return config;
    }

    public FileConfiguration getArenasConfig() {
        return arenasConfig;
    }

    public FileConfiguration getStatsConfig() {
        return statsConfig;
    }

    public FileConfiguration getMessagesConfig() {
        return messagesConfig;
    }
}
