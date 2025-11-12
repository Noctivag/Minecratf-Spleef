package com.nextlevel.spleef.game;

import com.nextlevel.spleef.SpleefPlugin;
import com.nextlevel.spleef.arena.Arena;
import com.nextlevel.spleef.utils.MessageUtils;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class SpleefGame {

    private final SpleefPlugin plugin;
    private final Arena arena;
    private final Set<UUID> players;
    private final Set<UUID> alivePlayers;
    private final Set<UUID> spectators;
    private final Map<UUID, Location> playerOriginalLocations;
    private final Map<UUID, GameMode> playerOriginalGameModes;

    private GameState state;
    private BukkitTask countdownTask;
    private BukkitTask gameTask;
    private int countdown;
    private int gameTime;

    public SpleefGame(SpleefPlugin plugin, Arena arena) {
        this.plugin = plugin;
        this.arena = arena;
        this.players = new HashSet<>();
        this.alivePlayers = new HashSet<>();
        this.spectators = new HashSet<>();
        this.playerOriginalLocations = new HashMap<>();
        this.playerOriginalGameModes = new HashMap<>();
        this.state = GameState.WAITING;
        this.countdown = plugin.getConfig().getInt("game.countdown-time", 10);
        this.gameTime = 0;
    }

    public boolean addPlayer(Player player) {
        if (state != GameState.WAITING) {
            return false;
        }

        if (players.size() >= arena.getMaxPlayers()) {
            return false;
        }

        UUID uuid = player.getUniqueId();
        players.add(uuid);
        alivePlayers.add(uuid);

        // Save player's original location and game mode
        playerOriginalLocations.put(uuid, player.getLocation());
        playerOriginalGameModes.put(uuid, player.getGameMode());

        // Teleport to lobby
        player.teleport(arena.getLobby());
        player.setGameMode(GameMode.ADVENTURE);

        MessageUtils.sendMessage(player, plugin.getConfig().getString("messages.joined-game"));

        // Broadcast to other players
        broadcastToPlayers("&e" + player.getName() + " &7joined the game! &8(&7"
                + players.size() + "&8/&7" + arena.getMaxPlayers() + "&8)");

        // Check if we can start
        if (players.size() >= arena.getMinPlayers() && state == GameState.WAITING) {
            startCountdown();
        }

        return true;
    }

    public void removePlayer(Player player) {
        UUID uuid = player.getUniqueId();

        players.remove(uuid);
        alivePlayers.remove(uuid);
        spectators.remove(uuid);

        // Restore player
        restorePlayer(player);

        MessageUtils.sendMessage(player, plugin.getConfig().getString("messages.left-game"));

        if (state == GameState.ACTIVE) {
            broadcastToPlayers("&e" + player.getName() + " &7left the game!");
            checkWinCondition();
        } else if (state == GameState.COUNTDOWN) {
            broadcastToPlayers("&e" + player.getName() + " &7left the game!");
            if (players.size() < arena.getMinPlayers()) {
                cancelCountdown();
            }
        }
    }

    private void startCountdown() {
        state = GameState.COUNTDOWN;
        countdown = plugin.getConfig().getInt("game.countdown-time", 10);

        countdownTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (countdown <= 0) {
                    startGame();
                    cancel();
                    return;
                }

                if (countdown <= 5 || countdown % 10 == 0) {
                    String message = plugin.getConfig().getString("messages.game-starting", "Game starting in {time} seconds!")
                            .replace("{time}", String.valueOf(countdown));
                    broadcastToPlayers(message);

                    for (UUID uuid : players) {
                        Player p = Bukkit.getPlayer(uuid);
                        if (p != null) {
                            p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 1.0f, 1.0f);
                        }
                    }
                }

                countdown--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private void cancelCountdown() {
        if (countdownTask != null) {
            countdownTask.cancel();
            countdownTask = null;
        }
        state = GameState.WAITING;
        broadcastToPlayers(plugin.getConfig().getString("messages.not-enough-players"));
    }

    private void startGame() {
        state = GameState.ACTIVE;

        // Save original arena blocks
        arena.saveOriginalBlocks();

        // Teleport players to spawn points
        List<Location> spawns = new ArrayList<>(arena.getSpawnPoints());
        Collections.shuffle(spawns);

        int index = 0;
        for (UUID uuid : players) {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null) {
                Location spawn = spawns.get(index % spawns.size());
                p.teleport(spawn);
                p.setGameMode(GameMode.SURVIVAL);
                p.getInventory().clear();
                p.setHealth(20.0);
                p.setFoodLevel(20);
                index++;
            }
        }

        broadcastToPlayers(plugin.getConfig().getString("messages.game-started"));

        for (UUID uuid : players) {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null) {
                p.playSound(p.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 1.0f);
            }
        }

        // Start game timer
        gameTime = 0;
        gameTask = new BukkitRunnable() {
            @Override
            public void run() {
                gameTime++;

                int maxTime = plugin.getConfig().getInt("game.max-game-time", 300);
                if (gameTime >= maxTime) {
                    endGame(null);
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    public void eliminatePlayer(Player player) {
        UUID uuid = player.getUniqueId();

        if (!alivePlayers.contains(uuid)) {
            return;
        }

        alivePlayers.remove(uuid);
        spectators.add(uuid);

        player.setGameMode(GameMode.SPECTATOR);
        if (arena.getSpectatorSpawn() != null) {
            player.teleport(arena.getSpectatorSpawn());
        }

        String message = plugin.getConfig().getString("messages.player-eliminated", "{player} has been eliminated!")
                .replace("{player}", player.getName());
        broadcastToPlayers(message);

        // Update stats
        plugin.getStatsManager().incrementLosses(uuid);

        checkWinCondition();
    }

    private void checkWinCondition() {
        if (alivePlayers.size() <= 1) {
            Player winner = null;
            if (alivePlayers.size() == 1) {
                UUID winnerUuid = alivePlayers.iterator().next();
                winner = Bukkit.getPlayer(winnerUuid);
            }
            endGame(winner);
        }
    }

    public void endGame(Player winner) {
        if (state == GameState.ENDING || state == GameState.REGENERATING) {
            return;
        }

        state = GameState.ENDING;

        if (gameTask != null) {
            gameTask.cancel();
            gameTask = null;
        }

        if (winner != null) {
            String message = plugin.getConfig().getString("messages.player-won", "{player} has won the game!")
                    .replace("{player}", winner.getName());
            broadcastToPlayers(message);

            if (plugin.getConfig().getBoolean("game.broadcast-winner", true)) {
                Bukkit.broadcastMessage(MessageUtils.colorize(
                        plugin.getConfig().getString("messages.prefix", "") + message));
            }

            // Update stats
            plugin.getStatsManager().incrementWins(winner.getUniqueId());
            plugin.getStatsManager().addGamePlayed(winner.getUniqueId());
        }

        // Update stats for other players
        for (UUID uuid : players) {
            if (winner == null || !uuid.equals(winner.getUniqueId())) {
                plugin.getStatsManager().addGamePlayed(uuid);
            }
        }

        // Restore players after a delay
        new BukkitRunnable() {
            @Override
            public void run() {
                for (UUID uuid : new HashSet<>(players)) {
                    Player p = Bukkit.getPlayer(uuid);
                    if (p != null) {
                        restorePlayer(p);
                    }
                }

                players.clear();
                alivePlayers.clear();
                spectators.clear();

                // Regenerate arena
                regenerateArena();
            }
        }.runTaskLater(plugin, 100L); // 5 seconds
    }

    private void regenerateArena() {
        state = GameState.REGENERATING;

        if (plugin.getConfig().getBoolean("arena.regenerate-on-end", true)) {
            arena.regenerate();
        }

        state = GameState.WAITING;
    }

    private void restorePlayer(Player player) {
        UUID uuid = player.getUniqueId();

        // Restore location
        Location originalLocation = playerOriginalLocations.get(uuid);
        if (originalLocation != null) {
            player.teleport(originalLocation);
            playerOriginalLocations.remove(uuid);
        }

        // Restore game mode
        GameMode originalGameMode = playerOriginalGameModes.get(uuid);
        if (originalGameMode != null) {
            player.setGameMode(originalGameMode);
            playerOriginalGameModes.remove(uuid);
        }

        player.getInventory().clear();
        player.setHealth(20.0);
        player.setFoodLevel(20);
    }

    public void stop() {
        if (countdownTask != null) {
            countdownTask.cancel();
        }
        if (gameTask != null) {
            gameTask.cancel();
        }

        for (UUID uuid : new HashSet<>(players)) {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null) {
                restorePlayer(p);
            }
        }

        players.clear();
        alivePlayers.clear();
        spectators.clear();

        state = GameState.WAITING;
    }

    private void broadcastToPlayers(String message) {
        for (UUID uuid : players) {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null) {
                MessageUtils.sendMessage(p, message);
            }
        }
    }

    // Getters
    public Arena getArena() {
        return arena;
    }

    public Set<UUID> getPlayers() {
        return players;
    }

    public Set<UUID> getAlivePlayers() {
        return alivePlayers;
    }

    public Set<UUID> getSpectators() {
        return spectators;
    }

    public GameState getState() {
        return state;
    }

    public boolean isPlayerInGame(UUID uuid) {
        return players.contains(uuid);
    }

    public boolean isPlayerAlive(UUID uuid) {
        return alivePlayers.contains(uuid);
    }

    public int getPlayerCount() {
        return players.size();
    }
}
