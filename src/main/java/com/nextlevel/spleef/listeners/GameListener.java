package com.nextlevel.spleef.listeners;

import com.nextlevel.spleef.SpleefPlugin;
import com.nextlevel.spleef.game.GameState;
import com.nextlevel.spleef.game.SpleefGame;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;

public class GameListener implements Listener {

    private final SpleefPlugin plugin;

    public GameListener(SpleefPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        SpleefGame game = plugin.getGameManager().getPlayerGame(player);

        if (game == null) {
            return;
        }

        // Only allow block breaking during active game
        if (game.getState() != GameState.ACTIVE) {
            event.setCancelled(true);
            return;
        }

        // Only allow alive players to break blocks
        if (!game.isPlayerAlive(player.getUniqueId())) {
            event.setCancelled(true);
            return;
        }

        Block block = event.getBlock();

        // Check if block is within arena
        if (!game.getArena().isInArena(block.getLocation())) {
            event.setCancelled(true);
            return;
        }

        // Only allow breaking floor material or similar blocks
        Material floorMaterial = game.getArena().getFloorMaterial();
        if (block.getType() != floorMaterial &&
            block.getType() != Material.SNOW_BLOCK &&
            block.getType() != Material.ICE &&
            block.getType() != Material.PACKED_ICE &&
            block.getType() != Material.BLUE_ICE) {
            event.setCancelled(true);
            return;
        }

        // Don't drop items
        event.setDropItems(false);

        // Check for multi-break powerup
        if (plugin.getPowerUpManager().hasMultiBreak(player)) {
            int radius = plugin.getConfig().getInt("powerups.multi-break.radius", 1);
            breakBlocksAround(block, radius, floorMaterial);
        }
    }

    private void breakBlocksAround(Block center, int radius, Material floorMaterial) {
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (x == 0 && z == 0) continue;

                Block block = center.getRelative(x, 0, z);
                if (block.getType() == floorMaterial ||
                    block.getType() == Material.SNOW_BLOCK ||
                    block.getType() == Material.ICE ||
                    block.getType() == Material.PACKED_ICE ||
                    block.getType() == Material.BLUE_ICE) {
                    block.setType(Material.AIR);
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        SpleefGame game = plugin.getGameManager().getPlayerGame(player);

        if (game != null) {
            if (!plugin.getConfig().getBoolean("arena.block-place", false)) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        SpleefGame game = plugin.getGameManager().getPlayerGame(player);

        if (game == null) {
            return;
        }

        // Check if player fell below death zone
        if (game.getState() == GameState.ACTIVE && game.isPlayerAlive(player.getUniqueId())) {
            if (game.getArena().isBelowArena(player.getLocation())) {
                game.eliminatePlayer(player);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        SpleefGame game = plugin.getGameManager().getPlayerGame(player);
        if (game == null) {
            return;
        }

        // Cancel fall damage in arena
        if (!plugin.getConfig().getBoolean("arena.fall-damage", false)) {
            if (event.getCause() == EntityDamageEvent.DamageCause.FALL) {
                event.setCancelled(true);
            }
        }

        // Cancel PVP damage if disabled
        if (!plugin.getConfig().getBoolean("arena.pvp-enabled", false)) {
            if (event.getCause() == EntityDamageEvent.DamageCause.ENTITY_ATTACK ||
                event.getCause() == EntityDamageEvent.DamageCause.ENTITY_SWEEP_ATTACK ||
                event.getCause() == EntityDamageEvent.DamageCause.PROJECTILE) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        SpleefGame game = plugin.getGameManager().getPlayerGame(player);
        if (game != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onItemDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        SpleefGame game = plugin.getGameManager().getPlayerGame(player);

        if (game != null) {
            if (!plugin.getConfig().getBoolean("arena.item-drop", false)) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onItemPickup(PlayerPickupItemEvent event) {
        Player player = event.getPlayer();
        SpleefGame game = plugin.getGameManager().getPlayerGame(player);

        if (game != null) {
            if (!plugin.getConfig().getBoolean("arena.item-pickup", false)) {
                event.setCancelled(true);
            }
        }
    }
}
