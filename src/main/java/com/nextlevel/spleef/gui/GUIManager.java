package com.nextlevel.spleef.gui;

import com.nextlevel.spleef.SpleefPlugin;
import com.nextlevel.spleef.arena.Arena;
import com.nextlevel.spleef.game.SpleefGame;
import com.nextlevel.spleef.utils.MessageUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class GUIManager implements Listener {

    private final SpleefPlugin plugin;

    public GUIManager(SpleefPlugin plugin) {
        this.plugin = plugin;
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    public void openArenaSelector(Player player) {
        List<Arena> arenas = plugin.getArenaManager().getEnabledArenas();

        Inventory inv = Bukkit.createInventory(null, 27, Component.text("Select an Arena"));

        int slot = 0;
        for (Arena arena : arenas) {
            if (slot >= 27) break;

            ItemStack item = new ItemStack(Material.SNOW_BLOCK);
            ItemMeta meta = item.getItemMeta();

            meta.displayName(MessageUtils.toComponent("&6" + arena.getName()));

            List<Component> lore = new ArrayList<>();
            SpleefGame game = plugin.getGameManager().getGame(arena);

            if (game != null) {
                lore.add(MessageUtils.toComponent("&7Status: &aActive"));
                lore.add(MessageUtils.toComponent("&7Players: &e" + game.getPlayerCount() + "&7/&e" + arena.getMaxPlayers()));
            } else {
                lore.add(MessageUtils.toComponent("&7Status: &7Waiting"));
                lore.add(MessageUtils.toComponent("&7Players: &e0&7/&e" + arena.getMaxPlayers()));
            }

            lore.add(Component.empty());
            lore.add(MessageUtils.toComponent("&aClick to join!"));

            meta.lore(lore);
            item.setItemMeta(meta);

            inv.setItem(slot, item);
            slot++;
        }

        player.openInventory(inv);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        Component title = event.getView().title();
        if (!title.equals(Component.text("Select an Arena"))) return;

        event.setCancelled(true);

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) return;

        ItemMeta meta = clicked.getItemMeta();
        if (meta == null || meta.displayName() == null) return;

        String arenaName = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText()
                .serialize(meta.displayName());

        player.closeInventory();

        Arena arena = plugin.getArenaManager().getArena(arenaName);
        if (arena == null) {
            MessageUtils.sendMessage(player, "&cArena not found!");
            return;
        }

        if (plugin.getGameManager().isInGame(player)) {
            MessageUtils.sendMessage(player, plugin.getConfig().getString("messages.already-in-game"));
            return;
        }

        boolean joined = plugin.getGameManager().joinGame(player, arena);
        if (!joined) {
            MessageUtils.sendMessage(player, plugin.getConfig().getString("messages.game-full"));
        }
    }
}
