package com.nextlevel.spleef.arena;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;

import java.util.*;

public class Arena {

    private final String name;
    private Location lobby;
    private Location spectatorSpawn;
    private List<Location> spawnPoints;
    private Location corner1;
    private Location corner2;
    private Location deathZone;
    private Material floorMaterial;
    private boolean enabled;
    private int minPlayers;
    private int maxPlayers;

    // For arena regeneration
    private Map<Location, Material> originalBlocks;

    public Arena(String name) {
        this.name = name;
        this.spawnPoints = new ArrayList<>();
        this.originalBlocks = new HashMap<>();
        this.enabled = false;
        this.minPlayers = 2;
        this.maxPlayers = 8;
        this.floorMaterial = Material.SNOW_BLOCK;
    }

    public void saveOriginalBlocks() {
        if (corner1 == null || corner2 == null) return;

        originalBlocks.clear();

        int minX = Math.min(corner1.getBlockX(), corner2.getBlockX());
        int maxX = Math.max(corner1.getBlockX(), corner2.getBlockX());
        int minY = Math.min(corner1.getBlockY(), corner2.getBlockY());
        int maxY = Math.max(corner1.getBlockY(), corner2.getBlockY());
        int minZ = Math.min(corner1.getBlockZ(), corner2.getBlockZ());
        int maxZ = Math.max(corner1.getBlockZ(), corner2.getBlockZ());

        World world = corner1.getWorld();

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    Location loc = new Location(world, x, y, z);
                    Block block = loc.getBlock();
                    originalBlocks.put(loc, block.getType());
                }
            }
        }
    }

    public void regenerate() {
        for (Map.Entry<Location, Material> entry : originalBlocks.entrySet()) {
            entry.getKey().getBlock().setType(entry.getValue());
        }
    }

    public boolean isInArena(Location location) {
        if (corner1 == null || corner2 == null) return false;
        if (!location.getWorld().equals(corner1.getWorld())) return false;

        int minX = Math.min(corner1.getBlockX(), corner2.getBlockX());
        int maxX = Math.max(corner1.getBlockX(), corner2.getBlockX());
        int minY = Math.min(corner1.getBlockY(), corner2.getBlockY());
        int maxY = Math.max(corner1.getBlockY(), corner2.getBlockY());
        int minZ = Math.min(corner1.getBlockZ(), corner2.getBlockZ());
        int maxZ = Math.max(corner1.getBlockZ(), corner2.getBlockZ());

        return location.getBlockX() >= minX && location.getBlockX() <= maxX
                && location.getBlockY() >= minY && location.getBlockY() <= maxY
                && location.getBlockZ() >= minZ && location.getBlockZ() <= maxZ;
    }

    public boolean isBelowArena(Location location) {
        if (deathZone == null) return false;
        if (!location.getWorld().equals(deathZone.getWorld())) return false;
        return location.getY() <= deathZone.getY();
    }

    public boolean isReady() {
        return lobby != null && !spawnPoints.isEmpty() && corner1 != null
                && corner2 != null && deathZone != null;
    }

    public void serialize(ConfigurationSection section) {
        section.set("enabled", enabled);
        section.set("min-players", minPlayers);
        section.set("max-players", maxPlayers);
        section.set("floor-material", floorMaterial.name());

        if (lobby != null) {
            section.set("lobby", serializeLocation(lobby));
        }
        if (spectatorSpawn != null) {
            section.set("spectator-spawn", serializeLocation(spectatorSpawn));
        }
        if (corner1 != null) {
            section.set("corner1", serializeLocation(corner1));
        }
        if (corner2 != null) {
            section.set("corner2", serializeLocation(corner2));
        }
        if (deathZone != null) {
            section.set("death-zone", serializeLocation(deathZone));
        }

        List<String> spawns = new ArrayList<>();
        for (Location spawn : spawnPoints) {
            spawns.add(serializeLocation(spawn));
        }
        section.set("spawns", spawns);
    }

    public static Arena deserialize(String name, ConfigurationSection section) {
        Arena arena = new Arena(name);

        arena.enabled = section.getBoolean("enabled", false);
        arena.minPlayers = section.getInt("min-players", 2);
        arena.maxPlayers = section.getInt("max-players", 8);

        String materialName = section.getString("floor-material", "SNOW_BLOCK");
        try {
            arena.floorMaterial = Material.valueOf(materialName);
        } catch (IllegalArgumentException e) {
            arena.floorMaterial = Material.SNOW_BLOCK;
        }

        if (section.contains("lobby")) {
            arena.lobby = deserializeLocation(section.getString("lobby"));
        }
        if (section.contains("spectator-spawn")) {
            arena.spectatorSpawn = deserializeLocation(section.getString("spectator-spawn"));
        }
        if (section.contains("corner1")) {
            arena.corner1 = deserializeLocation(section.getString("corner1"));
        }
        if (section.contains("corner2")) {
            arena.corner2 = deserializeLocation(section.getString("corner2"));
        }
        if (section.contains("death-zone")) {
            arena.deathZone = deserializeLocation(section.getString("death-zone"));
        }

        if (section.contains("spawns")) {
            for (String spawn : section.getStringList("spawns")) {
                Location loc = deserializeLocation(spawn);
                if (loc != null) {
                    arena.spawnPoints.add(loc);
                }
            }
        }

        return arena;
    }

    private String serializeLocation(Location loc) {
        return loc.getWorld().getName() + "," + loc.getX() + "," + loc.getY() + ","
                + loc.getZ() + "," + loc.getYaw() + "," + loc.getPitch();
    }

    private static Location deserializeLocation(String str) {
        try {
            String[] parts = str.split(",");
            World world = org.bukkit.Bukkit.getWorld(parts[0]);
            if (world == null) return null;

            double x = Double.parseDouble(parts[1]);
            double y = Double.parseDouble(parts[2]);
            double z = Double.parseDouble(parts[3]);
            float yaw = parts.length > 4 ? Float.parseFloat(parts[4]) : 0;
            float pitch = parts.length > 5 ? Float.parseFloat(parts[5]) : 0;

            return new Location(world, x, y, z, yaw, pitch);
        } catch (Exception e) {
            return null;
        }
    }

    // Getters and setters
    public String getName() {
        return name;
    }

    public Location getLobby() {
        return lobby;
    }

    public void setLobby(Location lobby) {
        this.lobby = lobby;
    }

    public Location getSpectatorSpawn() {
        return spectatorSpawn;
    }

    public void setSpectatorSpawn(Location spectatorSpawn) {
        this.spectatorSpawn = spectatorSpawn;
    }

    public List<Location> getSpawnPoints() {
        return spawnPoints;
    }

    public void addSpawnPoint(Location spawn) {
        this.spawnPoints.add(spawn);
    }

    public void clearSpawnPoints() {
        this.spawnPoints.clear();
    }

    public Location getCorner1() {
        return corner1;
    }

    public void setCorner1(Location corner1) {
        this.corner1 = corner1;
    }

    public Location getCorner2() {
        return corner2;
    }

    public void setCorner2(Location corner2) {
        this.corner2 = corner2;
    }

    public Location getDeathZone() {
        return deathZone;
    }

    public void setDeathZone(Location deathZone) {
        this.deathZone = deathZone;
    }

    public Material getFloorMaterial() {
        return floorMaterial;
    }

    public void setFloorMaterial(Material floorMaterial) {
        this.floorMaterial = floorMaterial;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getMinPlayers() {
        return minPlayers;
    }

    public void setMinPlayers(int minPlayers) {
        this.minPlayers = minPlayers;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    public Map<Location, Material> getOriginalBlocks() {
        return originalBlocks;
    }
}
