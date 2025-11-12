package com.nextlevel.spleef.utils;

import com.nextlevel.spleef.SpleefPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;

public class MessageUtils {

    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.legacyAmpersand();

    public static void sendMessage(Player player, String message) {
        if (message == null || message.isEmpty()) {
            return;
        }

        String prefix = SpleefPlugin.getInstance().getConfig().getString("messages.prefix", "&8[&6Spleef&8] &7");
        Component component = SERIALIZER.deserialize(prefix + colorize(message));
        player.sendMessage(component);
    }

    public static void sendMessageWithoutPrefix(Player player, String message) {
        if (message == null || message.isEmpty()) {
            return;
        }

        Component component = SERIALIZER.deserialize(colorize(message));
        player.sendMessage(component);
    }

    public static String colorize(String message) {
        if (message == null) {
            return "";
        }
        return message.replace("&", "§");
    }

    public static Component toComponent(String message) {
        return SERIALIZER.deserialize(colorize(message));
    }
}
