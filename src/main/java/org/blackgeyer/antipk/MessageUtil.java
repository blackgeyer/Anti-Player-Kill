package org.blackgeyer.antipk;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public final class MessageUtil {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    private static final Pattern LEGACY =
            Pattern.compile("&(#[0-9a-f]{6}|[0-9a-fk-or])", Pattern.CASE_INSENSITIVE);

    private static final Map<Character, String> CODES = Map.ofEntries(
            Map.entry('0', "<black>"),
            Map.entry('1', "<dark_blue>"),
            Map.entry('2', "<dark_green>"),
            Map.entry('3', "<dark_aqua>"),
            Map.entry('4', "<dark_red>"),
            Map.entry('5', "<dark_purple>"),
            Map.entry('6', "<gold>"),
            Map.entry('7', "<gray>"),
            Map.entry('8', "<dark_gray>"),
            Map.entry('9', "<blue>"),
            Map.entry('a', "<green>"),
            Map.entry('b', "<aqua>"),
            Map.entry('c', "<red>"),
            Map.entry('d', "<light_purple>"),
            Map.entry('e', "<yellow>"),
            Map.entry('f', "<white>"),
            Map.entry('k', "<obfuscated>"),
            Map.entry('l', "<bold>"),
            Map.entry('m', "<strikethrough>"),
            Map.entry('n', "<underlined>"),
            Map.entry('o', "<italic>"),
            Map.entry('r', "<reset>")
    );

    private MessageUtil() {}

    public static String formatLegacyToMiniMessage(String text) {
        if (text == null) return "";
        return LEGACY.matcher(text.replace('§', '&')).replaceAll(match -> {
            String code = match.group(1);
            if (code.charAt(0) == '#') {
                return "<" + code + ">";
            }
            return CODES.get(Character.toLowerCase(code.charAt(0)));
        });
    }

    public static String formatLegacyToMiniList(List<String> text) {
        if (text == null) return "";
        return formatLegacyToMiniMessage(String.join("\n", text));
    }

    public static Component parse(String text, TagResolver... resolvers) {
        return MINI_MESSAGE.deserialize(formatLegacyToMiniMessage(text), resolvers);
    }

    public static Component parseList(List<String> text, TagResolver... resolvers) {
        return MINI_MESSAGE.deserialize(formatLegacyToMiniList(text), resolvers);
    }

    public static void sendMessage(CommandSender sender, String text) {
        sendMessage(sender, text, new TagResolver[0]);
    }

    public static void sendMessage(CommandSender sender, String text, TagResolver... resolvers) {
        if (sender == null || text == null || text.isEmpty()) return;
        sender.sendMessage(parse(text, resolvers));
    }

    public static void sendList(CommandSender sender, List<String> text) {
        sendMessage(sender, text, new TagResolver[0]);
    }

    public static void sendMessage(CommandSender sender, List<String> text, TagResolver... resolvers) {
        if (sender == null || text == null || text.isEmpty()) return;
        sender.sendMessage(parseList(text, resolvers));
    }
}