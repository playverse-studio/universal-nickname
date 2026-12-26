package io.github.playverse.nickname.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import java.util.Optional;

class NicknameChatFormatter {

    /** "<계정 이름> 내용" 형식이면 계정 이름을 닉네임으로 바꾼다. */
    static Component format(Component message) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null) return message;

        String text = message.getString();
        for (PlayerInfo player : connection.getOnlinePlayers()) {
            String prefix = "<" + player.getProfile().getName() + "> ";
            if (text.startsWith(prefix)) {
                String uuid = player.getProfile().getId().toString();
                String nickname = ClientNicknameCache.getNickname(uuid);
                if (nickname == null) return message;
                return replacePrefix(message, prefix.length(), nickname, ClientNicknameCache.getColor(uuid));
            }
        }
        return message;
    }

    private static Component replacePrefix(Component message, int prefixLength, String nickname, ChatFormatting color) {
        Style style = message.visit((s, text) -> text.isEmpty() ? Optional.empty() : Optional.of(s), Style.EMPTY)
                .orElse(Style.EMPTY);
        MutableComponent result = Component.empty()
                .append(Component.literal("<").setStyle(style))
                .append(Component.literal(nickname).setStyle(color == null ? style : style.withColor(color)))
                .append(Component.literal("> ").setStyle(style));

        // 본문은 조각마다 원래 스타일을 유지한다
        int[] skip = {prefixLength};
        message.visit((s, text) -> {
            int cut = Math.min(skip[0], text.length());
            skip[0] -= cut;
            if (cut < text.length()) result.append(Component.literal(text.substring(cut)).setStyle(s));
            return Optional.empty();
        }, Style.EMPTY);
        return result;
    }
}
