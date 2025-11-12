package com.nextlevel.spleef.commands;

import com.nextlevel.spleef.SpleefPlugin;
import com.nextlevel.spleef.arena.Arena;
import com.nextlevel.spleef.utils.MessageUtils;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;

public class SpleefAdminCommand implements CommandExecutor, TabCompleter {

    private final SpleefPlugin plugin;
    private final Map<UUID, String> setupMode;

    public SpleefAdminCommand(SpleefPlugin plugin) {
        this.plugin = plugin;
        this.setupMode = new HashMap<>();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players!");
            return true;
        }

        if (!player.hasPermission("spleef.admin")) {
            MessageUtils.sendMessage(player, plugin.getConfig().getString("messages.no-permission"));
            return true;
        }

        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "create":
                if (args.length < 2) {
                    MessageUtils.sendMessage(player, "&cUsage: /spleefadmin create <name>");
                    return true;
                }
                handleCreate(player, args[1]);
                break;

            case "delete":
                if (args.length < 2) {
                    MessageUtils.sendMessage(player, "&cUsage: /spleefadmin delete <arena>");
                    return true;
                }
                handleDelete(player, args[1]);
                break;

            case "setlobby":
                if (args.length < 2) {
                    MessageUtils.sendMessage(player, "&cUsage: /spleefadmin setlobby <arena>");
                    return true;
                }
                handleSetLobby(player, args[1]);
                break;

            case "setspectator":
                if (args.length < 2) {
                    MessageUtils.sendMessage(player, "&cUsage: /spleefadmin setspectator <arena>");
                    return true;
                }
                handleSetSpectator(player, args[1]);
                break;

            case "addspawn":
                if (args.length < 2) {
                    MessageUtils.sendMessage(player, "&cUsage: /spleefadmin addspawn <arena>");
                    return true;
                }
                handleAddSpawn(player, args[1]);
                break;

            case "setcorner":
                if (args.length < 3) {
                    MessageUtils.sendMessage(player, "&cUsage: /spleefadmin setcorner <arena> <1|2>");
                    return true;
                }
                handleSetCorner(player, args[1], args[2]);
                break;

            case "setdeathzone":
                if (args.length < 2) {
                    MessageUtils.sendMessage(player, "&cUsage: /spleefadmin setdeathzone <arena>");
                    return true;
                }
                handleSetDeathZone(player, args[1]);
                break;

            case "enable":
                if (args.length < 2) {
                    MessageUtils.sendMessage(player, "&cUsage: /spleefadmin enable <arena>");
                    return true;
                }
                handleEnable(player, args[1], true);
                break;

            case "disable":
                if (args.length < 2) {
                    MessageUtils.sendMessage(player, "&cUsage: /spleefadmin disable <arena>");
                    return true;
                }
                handleEnable(player, args[1], false);
                break;

            case "info":
                if (args.length < 2) {
                    MessageUtils.sendMessage(player, "&cUsage: /spleefadmin info <arena>");
                    return true;
                }
                handleInfo(player, args[1]);
                break;

            case "reload":
                handleReload(player);
                break;

            case "stop":
                if (args.length < 2) {
                    MessageUtils.sendMessage(player, "&cUsage: /spleefadmin stop <arena>");
                    return true;
                }
                handleStop(player, args[1]);
                break;

            default:
                sendHelp(player);
                break;
        }

        return true;
    }

    private void handleCreate(Player player, String name) {
        if (plugin.getArenaManager().arenaExists(name)) {
            MessageUtils.sendMessage(player, plugin.getConfig().getString("messages.arena-already-exists"));
            return;
        }

        Arena arena = plugin.getArenaManager().createArena(name);
        if (arena != null) {
            String message = plugin.getConfig().getString("messages.arena-created", "Arena created!")
                    .replace("{arena}", name);
            MessageUtils.sendMessage(player, message);
        } else {
            MessageUtils.sendMessage(player, "&cFailed to create arena!");
        }
    }

    private void handleDelete(Player player, String name) {
        if (!plugin.getArenaManager().arenaExists(name)) {
            MessageUtils.sendMessage(player, plugin.getConfig().getString("messages.arena-not-found"));
            return;
        }

        // Stop any active games first
        Arena arena = plugin.getArenaManager().getArena(name);
        plugin.getGameManager().stopGame(arena);

        boolean deleted = plugin.getArenaManager().deleteArena(name);
        if (deleted) {
            String message = plugin.getConfig().getString("messages.arena-deleted", "Arena deleted!")
                    .replace("{arena}", name);
            MessageUtils.sendMessage(player, message);
        } else {
            MessageUtils.sendMessage(player, "&cFailed to delete arena!");
        }
    }

    private void handleSetLobby(Player player, String name) {
        Arena arena = plugin.getArenaManager().getArena(name);
        if (arena == null) {
            MessageUtils.sendMessage(player, plugin.getConfig().getString("messages.arena-not-found"));
            return;
        }

        arena.setLobby(player.getLocation());
        plugin.getArenaManager().saveArenas();
        MessageUtils.sendMessage(player, "&aLobby location set for arena: &e" + name);
    }

    private void handleSetSpectator(Player player, String name) {
        Arena arena = plugin.getArenaManager().getArena(name);
        if (arena == null) {
            MessageUtils.sendMessage(player, plugin.getConfig().getString("messages.arena-not-found"));
            return;
        }

        arena.setSpectatorSpawn(player.getLocation());
        plugin.getArenaManager().saveArenas();
        MessageUtils.sendMessage(player, "&aSpectator spawn set for arena: &e" + name);
    }

    private void handleAddSpawn(Player player, String name) {
        Arena arena = plugin.getArenaManager().getArena(name);
        if (arena == null) {
            MessageUtils.sendMessage(player, plugin.getConfig().getString("messages.arena-not-found"));
            return;
        }

        arena.addSpawnPoint(player.getLocation());
        plugin.getArenaManager().saveArenas();
        MessageUtils.sendMessage(player, "&aSpawn point added to arena: &e" + name + " &7(Total: " + arena.getSpawnPoints().size() + ")");
    }

    private void handleSetCorner(Player player, String name, String corner) {
        Arena arena = plugin.getArenaManager().getArena(name);
        if (arena == null) {
            MessageUtils.sendMessage(player, plugin.getConfig().getString("messages.arena-not-found"));
            return;
        }

        if (corner.equals("1")) {
            arena.setCorner1(player.getLocation());
            MessageUtils.sendMessage(player, "&aCorner 1 set for arena: &e" + name);
        } else if (corner.equals("2")) {
            arena.setCorner2(player.getLocation());
            MessageUtils.sendMessage(player, "&aCorner 2 set for arena: &e" + name);
        } else {
            MessageUtils.sendMessage(player, "&cInvalid corner number! Use 1 or 2.");
            return;
        }

        plugin.getArenaManager().saveArenas();
    }

    private void handleSetDeathZone(Player player, String name) {
        Arena arena = plugin.getArenaManager().getArena(name);
        if (arena == null) {
            MessageUtils.sendMessage(player, plugin.getConfig().getString("messages.arena-not-found"));
            return;
        }

        arena.setDeathZone(player.getLocation());
        plugin.getArenaManager().saveArenas();
        MessageUtils.sendMessage(player, "&aDeath zone set for arena: &e" + name);
    }

    private void handleEnable(Player player, String name, boolean enable) {
        Arena arena = plugin.getArenaManager().getArena(name);
        if (arena == null) {
            MessageUtils.sendMessage(player, plugin.getConfig().getString("messages.arena-not-found"));
            return;
        }

        if (enable && !arena.isReady()) {
            MessageUtils.sendMessage(player, "&cArena is not ready! Make sure to set:");
            MessageUtils.sendMessageWithoutPrefix(player, "&7- Lobby location");
            MessageUtils.sendMessageWithoutPrefix(player, "&7- At least one spawn point");
            MessageUtils.sendMessageWithoutPrefix(player, "&7- Both corners");
            MessageUtils.sendMessageWithoutPrefix(player, "&7- Death zone");
            return;
        }

        arena.setEnabled(enable);
        plugin.getArenaManager().saveArenas();
        MessageUtils.sendMessage(player, "&aArena &e" + name + " &a" + (enable ? "enabled" : "disabled") + "!");
    }

    private void handleInfo(Player player, String name) {
        Arena arena = plugin.getArenaManager().getArena(name);
        if (arena == null) {
            MessageUtils.sendMessage(player, plugin.getConfig().getString("messages.arena-not-found"));
            return;
        }

        MessageUtils.sendMessage(player, "&6&lArena Info: &e" + name);
        MessageUtils.sendMessageWithoutPrefix(player, "&7Enabled: " + (arena.isEnabled() ? "&aYes" : "&cNo"));
        MessageUtils.sendMessageWithoutPrefix(player, "&7Ready: " + (arena.isReady() ? "&aYes" : "&cNo"));
        MessageUtils.sendMessageWithoutPrefix(player, "&7Lobby: " + (arena.getLobby() != null ? "&aSet" : "&cNot set"));
        MessageUtils.sendMessageWithoutPrefix(player, "&7Spectator: " + (arena.getSpectatorSpawn() != null ? "&aSet" : "&cNot set"));
        MessageUtils.sendMessageWithoutPrefix(player, "&7Spawn points: &e" + arena.getSpawnPoints().size());
        MessageUtils.sendMessageWithoutPrefix(player, "&7Corner 1: " + (arena.getCorner1() != null ? "&aSet" : "&cNot set"));
        MessageUtils.sendMessageWithoutPrefix(player, "&7Corner 2: " + (arena.getCorner2() != null ? "&aSet" : "&cNot set"));
        MessageUtils.sendMessageWithoutPrefix(player, "&7Death zone: " + (arena.getDeathZone() != null ? "&aSet" : "&cNot set"));
        MessageUtils.sendMessageWithoutPrefix(player, "&7Min players: &e" + arena.getMinPlayers());
        MessageUtils.sendMessageWithoutPrefix(player, "&7Max players: &e" + arena.getMaxPlayers());
    }

    private void handleReload(Player player) {
        plugin.getConfigManager().reload();
        plugin.getArenaManager().loadArenas();
        MessageUtils.sendMessage(player, plugin.getConfig().getString("messages.reload-success"));
    }

    private void handleStop(Player player, String name) {
        Arena arena = plugin.getArenaManager().getArena(name);
        if (arena == null) {
            MessageUtils.sendMessage(player, plugin.getConfig().getString("messages.arena-not-found"));
            return;
        }

        plugin.getGameManager().stopGame(arena);
        MessageUtils.sendMessage(player, "&aGame stopped for arena: &e" + name);
    }

    private void sendHelp(Player player) {
        MessageUtils.sendMessage(player, "&6&lSpleef Admin Commands:");
        MessageUtils.sendMessageWithoutPrefix(player, "&e/spadmin create <name> &8- &7Create an arena");
        MessageUtils.sendMessageWithoutPrefix(player, "&e/spadmin delete <arena> &8- &7Delete an arena");
        MessageUtils.sendMessageWithoutPrefix(player, "&e/spadmin setlobby <arena> &8- &7Set lobby location");
        MessageUtils.sendMessageWithoutPrefix(player, "&e/spadmin setspectator <arena> &8- &7Set spectator spawn");
        MessageUtils.sendMessageWithoutPrefix(player, "&e/spadmin addspawn <arena> &8- &7Add spawn point");
        MessageUtils.sendMessageWithoutPrefix(player, "&e/spadmin setcorner <arena> <1|2> &8- &7Set arena corner");
        MessageUtils.sendMessageWithoutPrefix(player, "&e/spadmin setdeathzone <arena> &8- &7Set death zone");
        MessageUtils.sendMessageWithoutPrefix(player, "&e/spadmin enable <arena> &8- &7Enable arena");
        MessageUtils.sendMessageWithoutPrefix(player, "&e/spadmin disable <arena> &8- &7Disable arena");
        MessageUtils.sendMessageWithoutPrefix(player, "&e/spadmin info <arena> &8- &7Arena information");
        MessageUtils.sendMessageWithoutPrefix(player, "&e/spadmin stop <arena> &8- &7Stop game");
        MessageUtils.sendMessageWithoutPrefix(player, "&e/spadmin reload &8- &7Reload configuration");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("create", "delete", "setlobby", "setspectator", "addspawn",
                            "setcorner", "setdeathzone", "enable", "disable", "info", "reload", "stop")
                    .stream()
                    .filter(s -> s.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length == 2 && !args[0].equalsIgnoreCase("create") && !args[0].equalsIgnoreCase("reload")) {
            return new ArrayList<>(plugin.getArenaManager().getArenaNames())
                    .stream()
                    .filter(s -> s.toLowerCase().startsWith(args[1].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("setcorner")) {
            return Arrays.asList("1", "2");
        }

        return new ArrayList<>();
    }
}
