package com.nextlevel.spleef.powerups;

import com.nextlevel.spleef.SpleefPlugin;
import com.nextlevel.spleef.utils.MessageUtils;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class PowerUpManager {

    private final SpleefPlugin plugin;
    private final Map<UUID, Set<PowerUpType>> activePowerUps;
    private final Map<UUID, Integer> doubleJumpUses;

    public PowerUpManager(SpleefPlugin plugin) {
        this.plugin = plugin;
        this.activePowerUps = new HashMap<>();
        this.doubleJumpUses = new HashMap<>();
    }

    public void givePowerUp(Player player, PowerUpType type) {
        UUID uuid = player.getUniqueId();

        activePowerUps.computeIfAbsent(uuid, k -> new HashSet<>()).add(type);

        String message = plugin.getConfig().getString("messages.powerup-received", "You received a powerup!")
                .replace("{powerup}", type.getDisplayName());
        MessageUtils.sendMessage(player, message);

        applyPowerUp(player, type);
    }

    private void applyPowerUp(Player player, PowerUpType type) {
        UUID uuid = player.getUniqueId();

        switch (type) {
            case DOUBLE_JUMP:
                if (plugin.getConfig().getBoolean("powerups.double-jump.enabled", true)) {
                    int duration = plugin.getConfig().getInt("powerups.double-jump.duration", 10);
                    doubleJumpUses.put(uuid, 1);

                    // Remove after duration
                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            removePowerUp(player, PowerUpType.DOUBLE_JUMP);
                        }
                    }.runTaskLater(plugin, duration * 20L);
                }
                break;

            case SPEED:
                if (plugin.getConfig().getBoolean("powerups.speed.enabled", true)) {
                    int duration = plugin.getConfig().getInt("powerups.speed.duration", 8);
                    int amplifier = plugin.getConfig().getInt("powerups.speed.amplifier", 2);

                    player.addPotionEffect(new PotionEffect(
                            PotionEffectType.SPEED,
                            duration * 20,
                            amplifier - 1,
                            false,
                            true,
                            true
                    ));

                    // Remove from active list after duration
                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            removePowerUp(player, PowerUpType.SPEED);
                        }
                    }.runTaskLater(plugin, duration * 20L);
                }
                break;

            case MULTI_BREAK:
                if (plugin.getConfig().getBoolean("powerups.multi-break.enabled", true)) {
                    int duration = plugin.getConfig().getInt("powerups.multi-break.duration", 5);

                    // Remove after duration
                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            removePowerUp(player, PowerUpType.MULTI_BREAK);
                        }
                    }.runTaskLater(plugin, duration * 20L);
                }
                break;

            case FREEZE:
                if (plugin.getConfig().getBoolean("powerups.freeze.enabled", true)) {
                    int duration = plugin.getConfig().getInt("powerups.freeze.duration", 3);

                    // Freeze nearby players
                    for (Player nearbyPlayer : player.getWorld().getPlayers()) {
                        if (nearbyPlayer.equals(player)) continue;
                        if (nearbyPlayer.getLocation().distance(player.getLocation()) <= 5.0) {
                            nearbyPlayer.addPotionEffect(new PotionEffect(
                                    PotionEffectType.SLOWNESS,
                                    duration * 20,
                                    10,
                                    false,
                                    true,
                                    true
                            ));
                            MessageUtils.sendMessage(nearbyPlayer, "&cYou have been frozen!");
                        }
                    }

                    removePowerUp(player, PowerUpType.FREEZE);
                }
                break;
        }

        String message = plugin.getConfig().getString("messages.powerup-activated", "Powerup activated!")
                .replace("{powerup}", type.getDisplayName());
        MessageUtils.sendMessage(player, message);
    }

    public void removePowerUp(Player player, PowerUpType type) {
        UUID uuid = player.getUniqueId();

        Set<PowerUpType> playerPowerUps = activePowerUps.get(uuid);
        if (playerPowerUps != null) {
            playerPowerUps.remove(type);

            if (type == PowerUpType.DOUBLE_JUMP) {
                doubleJumpUses.remove(uuid);
            }

            String message = plugin.getConfig().getString("messages.powerup-expired", "Powerup expired!")
                    .replace("{powerup}", type.getDisplayName());
            MessageUtils.sendMessage(player, message);
        }
    }

    public boolean hasPowerUp(Player player, PowerUpType type) {
        Set<PowerUpType> playerPowerUps = activePowerUps.get(player.getUniqueId());
        return playerPowerUps != null && playerPowerUps.contains(type);
    }

    public boolean hasDoubleJump(Player player) {
        return doubleJumpUses.containsKey(player.getUniqueId()) && doubleJumpUses.get(player.getUniqueId()) > 0;
    }

    public void useDoubleJump(Player player) {
        UUID uuid = player.getUniqueId();
        if (doubleJumpUses.containsKey(uuid)) {
            int uses = doubleJumpUses.get(uuid);
            if (uses > 0) {
                doubleJumpUses.put(uuid, uses - 1);
                player.setVelocity(player.getLocation().getDirection().multiply(0.5).setY(0.8));
            }
        }
    }

    public boolean hasMultiBreak(Player player) {
        return hasPowerUp(player, PowerUpType.MULTI_BREAK);
    }

    public void clearPlayerPowerUps(Player player) {
        UUID uuid = player.getUniqueId();
        activePowerUps.remove(uuid);
        doubleJumpUses.remove(uuid);
    }

    public Set<PowerUpType> getActivePowerUps(Player player) {
        return activePowerUps.getOrDefault(player.getUniqueId(), new HashSet<>());
    }
}
