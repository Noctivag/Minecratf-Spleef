package com.nextlevel.spleef.stats;

import com.nextlevel.spleef.SpleefPlugin;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.*;
import java.util.stream.Collectors;

public class StatsManager {

    private final SpleefPlugin plugin;
    private final Map<UUID, PlayerStats> stats;

    public StatsManager(SpleefPlugin plugin) {
        this.plugin = plugin;
        this.stats = new HashMap<>();
        loadStats();
    }

    public void loadStats() {
        if (!plugin.getConfig().getBoolean("game.enable-stats", true)) {
            return;
        }

        stats.clear();

        FileConfiguration config = plugin.getConfigManager().getStatsConfig();
        ConfigurationSection playersSection = config.getConfigurationSection("players");

        if (playersSection == null) {
            plugin.getLogger().info("No player statistics found.");
            return;
        }

        for (String uuidString : playersSection.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(uuidString);
                ConfigurationSection playerSection = playersSection.getConfigurationSection(uuidString);

                if (playerSection != null) {
                    int wins = playerSection.getInt("wins", 0);
                    int losses = playerSection.getInt("losses", 0);
                    int gamesPlayed = playerSection.getInt("games-played", 0);

                    PlayerStats playerStats = new PlayerStats(uuid, wins, losses, gamesPlayed);
                    stats.put(uuid, playerStats);
                }
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid UUID in stats: " + uuidString);
            }
        }

        plugin.getLogger().info("Loaded statistics for " + stats.size() + " player(s).");
    }

    public void saveStats() {
        if (!plugin.getConfig().getBoolean("game.enable-stats", true)) {
            return;
        }

        FileConfiguration config = plugin.getConfigManager().getStatsConfig();

        // Clear existing stats
        config.set("players", null);

        // Save all stats
        for (Map.Entry<UUID, PlayerStats> entry : stats.entrySet()) {
            String path = "players." + entry.getKey().toString();
            PlayerStats playerStats = entry.getValue();

            config.set(path + ".wins", playerStats.getWins());
            config.set(path + ".losses", playerStats.getLosses());
            config.set(path + ".games-played", playerStats.getGamesPlayed());
        }

        plugin.getConfigManager().saveStats();
    }

    public void saveAll() {
        saveStats();
    }

    public PlayerStats getStats(UUID uuid) {
        return stats.computeIfAbsent(uuid, PlayerStats::new);
    }

    public void incrementWins(UUID uuid) {
        PlayerStats playerStats = getStats(uuid);
        playerStats.incrementWins();
    }

    public void incrementLosses(UUID uuid) {
        PlayerStats playerStats = getStats(uuid);
        playerStats.incrementLosses();
    }

    public void addGamePlayed(UUID uuid) {
        PlayerStats playerStats = getStats(uuid);
        playerStats.incrementGamesPlayed();
    }

    public List<Map.Entry<UUID, PlayerStats>> getTopPlayers(int limit) {
        return stats.entrySet().stream()
                .sorted((e1, e2) -> {
                    // Sort by wins first
                    int winsCompare = Integer.compare(e2.getValue().getWins(), e1.getValue().getWins());
                    if (winsCompare != 0) return winsCompare;

                    // Then by win rate
                    return Double.compare(e2.getValue().getWinRate(), e1.getValue().getWinRate());
                })
                .limit(limit)
                .collect(Collectors.toList());
    }

    public int getPlayerRank(UUID uuid) {
        List<Map.Entry<UUID, PlayerStats>> sortedStats = stats.entrySet().stream()
                .sorted((e1, e2) -> {
                    int winsCompare = Integer.compare(e2.getValue().getWins(), e1.getValue().getWins());
                    if (winsCompare != 0) return winsCompare;
                    return Double.compare(e2.getValue().getWinRate(), e1.getValue().getWinRate());
                })
                .collect(Collectors.toList());

        for (int i = 0; i < sortedStats.size(); i++) {
            if (sortedStats.get(i).getKey().equals(uuid)) {
                return i + 1;
            }
        }

        return -1;
    }
}
