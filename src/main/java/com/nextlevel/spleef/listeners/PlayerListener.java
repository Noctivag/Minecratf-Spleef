package com.nextlevel.spleef.listeners;

import com.nextlevel.spleef.SpleefPlugin;
import com.nextlevel.spleef.game.SpleefGame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerListener implements Listener {

    private final SpleefPlugin plugin;

    public PlayerListener(SpleefPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        SpleefGame game = plugin.getGameManager().getPlayerGame(player);

        if (game != null) {
            plugin.getGameManager().leaveGame(player);
        }

        // Clean up any powerups
        plugin.getPowerUpManager().clearPlayerPowerUps(player);
    }
}
