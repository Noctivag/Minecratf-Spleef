package com.nextlevel.spleef.game;

import com.nextlevel.spleef.SpleefPlugin;
import com.nextlevel.spleef.arena.Arena;
import org.bukkit.entity.Player;

import java.util.*;

public class GameManager {

    private final SpleefPlugin plugin;
    private final Map<Arena, SpleefGame> games;
    private final Map<UUID, SpleefGame> playerGames;

    public GameManager(SpleefPlugin plugin) {
        this.plugin = plugin;
        this.games = new HashMap<>();
        this.playerGames = new HashMap<>();
    }

    public SpleefGame getOrCreateGame(Arena arena) {
        return games.computeIfAbsent(arena, a -> new SpleefGame(plugin, a));
    }

    public boolean joinGame(Player player, Arena arena) {
        // Check if player is already in a game
        if (playerGames.containsKey(player.getUniqueId())) {
            return false;
        }

        SpleefGame game = getOrCreateGame(arena);
        if (game.addPlayer(player)) {
            playerGames.put(player.getUniqueId(), game);
            return true;
        }

        return false;
    }

    public void leaveGame(Player player) {
        UUID uuid = player.getUniqueId();
        SpleefGame game = playerGames.get(uuid);

        if (game != null) {
            game.removePlayer(player);
            playerGames.remove(uuid);

            // Clean up empty games
            if (game.getPlayerCount() == 0 && game.getState() == GameState.WAITING) {
                games.remove(game.getArena());
            }
        }
    }

    public SpleefGame getPlayerGame(Player player) {
        return playerGames.get(player.getUniqueId());
    }

    public SpleefGame getGame(Arena arena) {
        return games.get(arena);
    }

    public boolean isInGame(Player player) {
        return playerGames.containsKey(player.getUniqueId());
    }

    public Collection<SpleefGame> getActiveGames() {
        return games.values();
    }

    public void stopAllGames() {
        for (SpleefGame game : new ArrayList<>(games.values())) {
            game.stop();
        }
        games.clear();
        playerGames.clear();
    }

    public void stopGame(Arena arena) {
        SpleefGame game = games.get(arena);
        if (game != null) {
            game.stop();
            games.remove(arena);

            // Remove all players from playerGames map
            for (UUID uuid : new HashSet<>(game.getPlayers())) {
                playerGames.remove(uuid);
            }
        }
    }
}
