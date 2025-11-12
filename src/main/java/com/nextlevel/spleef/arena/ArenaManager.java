package com.nextlevel.spleef.arena;

import com.nextlevel.spleef.SpleefPlugin;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.*;

public class ArenaManager {

    private final SpleefPlugin plugin;
    private final Map<String, Arena> arenas;

    public ArenaManager(SpleefPlugin plugin) {
        this.plugin = plugin;
        this.arenas = new HashMap<>();
        loadArenas();
    }

    public void loadArenas() {
        arenas.clear();

        FileConfiguration config = plugin.getConfigManager().getArenasConfig();
        ConfigurationSection arenasSection = config.getConfigurationSection("arenas");

        if (arenasSection == null) {
            plugin.getLogger().info("No arenas found in configuration.");
            return;
        }

        for (String arenaName : arenasSection.getKeys(false)) {
            ConfigurationSection arenaSection = arenasSection.getConfigurationSection(arenaName);
            if (arenaSection != null) {
                Arena arena = Arena.deserialize(arenaName, arenaSection);
                arenas.put(arenaName, arena);
                plugin.getLogger().info("Loaded arena: " + arenaName);
            }
        }

        plugin.getLogger().info("Loaded " + arenas.size() + " arena(s).");
    }

    public void saveArenas() {
        FileConfiguration config = plugin.getConfigManager().getArenasConfig();

        // Clear existing arenas
        config.set("arenas", null);

        // Save all arenas
        for (Map.Entry<String, Arena> entry : arenas.entrySet()) {
            ConfigurationSection section = config.createSection("arenas." + entry.getKey());
            entry.getValue().serialize(section);
        }

        plugin.getConfigManager().saveArenas();
    }

    public void saveAll() {
        saveArenas();
    }

    public Arena createArena(String name) {
        if (arenas.containsKey(name.toLowerCase())) {
            return null;
        }

        Arena arena = new Arena(name);
        arenas.put(name.toLowerCase(), arena);
        saveArenas();
        return arena;
    }

    public boolean deleteArena(String name) {
        Arena removed = arenas.remove(name.toLowerCase());
        if (removed != null) {
            saveArenas();
            return true;
        }
        return false;
    }

    public Arena getArena(String name) {
        return arenas.get(name.toLowerCase());
    }

    public Collection<Arena> getArenas() {
        return arenas.values();
    }

    public List<Arena> getEnabledArenas() {
        List<Arena> enabled = new ArrayList<>();
        for (Arena arena : arenas.values()) {
            if (arena.isEnabled() && arena.isReady()) {
                enabled.add(arena);
            }
        }
        return enabled;
    }

    public boolean arenaExists(String name) {
        return arenas.containsKey(name.toLowerCase());
    }

    public Set<String> getArenaNames() {
        return arenas.keySet();
    }
}
