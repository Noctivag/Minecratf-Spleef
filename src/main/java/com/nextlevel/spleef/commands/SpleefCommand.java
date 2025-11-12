package com.nextlevel.spleef.commands;

import com.nextlevel.spleef.SpleefPlugin;
import com.nextlevel.spleef.arena.Arena;
import com.nextlevel.spleef.game.SpleefGame;
import com.nextlevel.spleef.utils.MessageUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class SpleefCommand implements CommandExecutor, TabCompleter {

    private final SpleefPlugin plugin;

    public SpleefCommand(SpleefPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players!");
            return true;
        }

        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "join":
                if (args.length < 2) {
                    MessageUtils.sendMessage(player, "&cUsage: /spleef join <arena>");
                    return true;
                }
                handleJoin(player, args[1]);
                break;

            case "leave":
                handleLeave(player);
                break;

            case "list":
                handleList(player);
                break;

            case "stats":
                if (args.length >= 2) {
                    handleStats(player, args[1]);
                } else {
                    handleStats(player, player.getName());
                }
                break;

            case "leaderboard":
            case "top":
                handleLeaderboard(player);
                break;

            default:
                sendHelp(player);
                break;
        }

        return true;
    }

    private void handleJoin(Player player, String arenaName) {
        if (plugin.getGameManager().isInGame(player)) {
            MessageUtils.sendMessage(player, plugin.getConfig().getString("messages.already-in-game"));
            return;
        }

        Arena arena = plugin.getArenaManager().getArena(arenaName);
        if (arena == null) {
            MessageUtils.sendMessage(player, "&cArena not found!");
            return;
        }

        if (!arena.isEnabled()) {
            MessageUtils.sendMessage(player, "&cThis arena is currently disabled!");
            return;
        }

        if (!arena.isReady()) {
            MessageUtils.sendMessage(player, "&cThis arena is not properly configured!");
            return;
        }

        if (!player.hasPermission("spleef.join")) {
            MessageUtils.sendMessage(player, plugin.getConfig().getString("messages.no-permission"));
            return;
        }

        boolean joined = plugin.getGameManager().joinGame(player, arena);
        if (!joined) {
            MessageUtils.sendMessage(player, plugin.getConfig().getString("messages.game-full"));
        }
    }

    private void handleLeave(Player player) {
        if (!plugin.getGameManager().isInGame(player)) {
            MessageUtils.sendMessage(player, "&cYou are not in a game!");
            return;
        }

        plugin.getGameManager().leaveGame(player);
    }

    private void handleList(Player player) {
        List<Arena> arenas = plugin.getArenaManager().getEnabledArenas();

        if (arenas.isEmpty()) {
            MessageUtils.sendMessage(player, "&cNo arenas available!");
            return;
        }

        MessageUtils.sendMessage(player, "&6&lAvailable Arenas:");
        for (Arena arena : arenas) {
            SpleefGame game = plugin.getGameManager().getGame(arena);
            String status = game != null ? "&aActive &7(" + game.getPlayerCount() + "&7/&7" + arena.getMaxPlayers() + "&7)" : "&7Waiting";
            MessageUtils.sendMessageWithoutPrefix(player, "&8- &e" + arena.getName() + " &8[" + status + "&8]");
        }
    }

    private void handleStats(Player player, String targetName) {
        Player target = plugin.getServer().getPlayer(targetName);
        if (target == null) {
            MessageUtils.sendMessage(player, "&cPlayer not found!");
            return;
        }

        var stats = plugin.getStatsManager().getStats(target.getUniqueId());
        MessageUtils.sendMessage(player, "&6&l" + target.getName() + "'s Stats:");
        MessageUtils.sendMessageWithoutPrefix(player, "&7Wins: &a" + stats.getWins());
        MessageUtils.sendMessageWithoutPrefix(player, "&7Losses: &c" + stats.getLosses());
        MessageUtils.sendMessageWithoutPrefix(player, "&7Games Played: &e" + stats.getGamesPlayed());
        MessageUtils.sendMessageWithoutPrefix(player, "&7Win Rate: &b" + String.format("%.1f%%", stats.getWinRate()));
    }

    private void handleLeaderboard(Player player) {
        var topPlayers = plugin.getStatsManager().getTopPlayers(10);

        if (topPlayers.isEmpty()) {
            MessageUtils.sendMessage(player, "&cNo statistics available yet!");
            return;
        }

        MessageUtils.sendMessage(player, "&6&lTop 10 Players:");
        int rank = 1;
        for (var entry : topPlayers) {
            String playerName = plugin.getServer().getOfflinePlayer(entry.getKey()).getName();
            MessageUtils.sendMessageWithoutPrefix(player,
                    "&e#" + rank + " &f" + playerName + " &8- &aWins: " + entry.getValue().getWins() +
                    " &8| &7Games: " + entry.getValue().getGamesPlayed());
            rank++;
        }
    }

    private void sendHelp(Player player) {
        MessageUtils.sendMessage(player, "&6&lSpleef Commands:");
        MessageUtils.sendMessageWithoutPrefix(player, "&e/spleef join <arena> &8- &7Join a game");
        MessageUtils.sendMessageWithoutPrefix(player, "&e/spleef leave &8- &7Leave current game");
        MessageUtils.sendMessageWithoutPrefix(player, "&e/spleef list &8- &7List available arenas");
        MessageUtils.sendMessageWithoutPrefix(player, "&e/spleef stats [player] &8- &7View statistics");
        MessageUtils.sendMessageWithoutPrefix(player, "&e/spleef leaderboard &8- &7View top players");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("join", "leave", "list", "stats", "leaderboard")
                    .stream()
                    .filter(s -> s.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("join")) {
            return new ArrayList<>(plugin.getArenaManager().getArenaNames())
                    .stream()
                    .filter(s -> s.toLowerCase().startsWith(args[1].toLowerCase()))
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();
    }
}
