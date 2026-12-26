
package io.github.playverse.nickname.client;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import java.util.Optional;

public class NicknameChatFormatter {

    private static final org.slf4j.Logger LOGGER =
            org.slf4j.LoggerFactory.getLogger("universal_nickname");

    public static void register() {
        LOGGER.info("NicknameChatFormatter 등록 시도");

        ClientReceiveMessageEvents.MODIFY_GAME.register(
                (message, overlay) -> {

                    if (overlay) {
                        return message;
                    }

                    String text = message.getString();

                    Minecraft minecraft = Minecraft.getInstance();

                    if (minecraft.getConnection() == null) {
                        return message;
                    }

                    for (PlayerInfo playerInfo :
                            minecraft.getConnection().getOnlinePlayers()) {

                        String playerName =
                                playerInfo.getProfile().getName();

                        String prefix = "<" + playerName + "> ";

                        if (!text.startsWith(prefix)) {
                            continue;
                        }

                        String uuid = playerInfo.getProfile()
                                .getId().toString();

                        String nickname =
                                ClientNicknameCache.getNickname(uuid);

                        if (nickname == null || nickname.isBlank()) {
                            return message;
                        }

                        int[] remaining = {prefix.length()};
                        Style[] prefixStyle = {Style.EMPTY};
                        boolean[] foundPrefixStyle = {false};

                        MutableComponent body = Component.empty();

                        message.visit(
                                (style, content) -> {

                                    int skip = Math.min(
                                            remaining[0],
                                            content.length()
                                    );

                                    if (skip > 0 && !foundPrefixStyle[0]) {
                                        prefixStyle[0] = style;
                                        foundPrefixStyle[0] = true;
                                    }

                                    remaining[0] -= skip;

                                    if (skip < content.length()) {
                                        body.append(
                                                Component.literal(
                                                        content.substring(skip)
                                                ).setStyle(style)
                                        );
                                    }

                                    return Optional.empty();
                                },
                                Style.EMPTY
                        );

                        // < 기호는 기존 스타일 유지
                        MutableComponent formattedMessage =
                                Component.literal("<")
                                        .setStyle(prefixStyle[0]);

                        // 닉네임에 개인 색상 적용
                        MutableComponent nicknameComponent =
                                Component.literal(nickname);

                        String nicknameColor =
                                ClientNicknameCache.getNicknameColor(uuid);

                        if (nicknameColor != null
                                && !nicknameColor.isBlank()) {

                            ChatFormatting color =
                                    ChatFormatting.getByName(nicknameColor);

                            if (color != null) {
                                nicknameComponent.setStyle(
                                        prefixStyle[0].withColor(color)
                                );
                            } else {
                                nicknameComponent.setStyle(prefixStyle[0]);
                            }

                        } else {
                            nicknameComponent.setStyle(prefixStyle[0]);
                        }

                        formattedMessage.append(nicknameComponent);

                        // > 와 공백은 기존 스타일 유지
                        formattedMessage.append(
                                Component.literal("> ")
                                        .setStyle(prefixStyle[0])
                        );

                        formattedMessage.append(body);

                        LOGGER.info(
                                "채팅 닉네임 변경: {} -> {}",
                                playerName,
                                nickname
                        );

                        return formattedMessage;
                    }

                    return message;
                }
        );

        LOGGER.info("NicknameChatFormatter 등록 완료");
    }
}
