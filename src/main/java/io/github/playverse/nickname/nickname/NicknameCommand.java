
package io.github.playverse.nickname.nickname;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;

import io.github.playverse.nickname.data.DataManager;
import io.github.playverse.nickname.network.NicknameNetworking;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public class NicknameCommand {

    private static final List<String> COLORS = List.of(
            "red",
            "blue",
            "green",
            "yellow",
            "aqua",
            "gold",
            "light_purple",
            "white"
    );

    private static final SuggestionProvider<net.minecraft.commands.CommandSourceStack>
            COLOR_SUGGESTIONS = (context, builder) ->
            SharedSuggestionProvider.suggest(
                    COLORS,
                    builder
            );

    public static void register(
            com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.CommandSourceStack> dispatcher
    ) {

        dispatcher.register(
                Commands.literal("nick")

                        // /nick
                        .executes(context -> {

                            ServerPlayer player =
                                    context.getSource().getPlayerOrException();

                            String nickname = DataManager.getInstance()
                                    .getNickname(player.getUUID());

                            String color = DataManager.getInstance()
                                    .getNicknameColor(player.getUUID());

                            if (nickname == null || nickname.isBlank()) {
                                nickname = player.getName().getString();
                            }

                            String finalNickname = nickname;
                            String finalColor = color;

                            context.getSource().sendSuccess(
                                    () -> Component.literal(
                                            "현재 닉네임: " + finalNickname
                                                    + "\n닉네임 색상: "
                                                    + (finalColor == null
                                                    || finalColor.isBlank()
                                                    ? "기본값"
                                                    : finalColor)
                                    ),
                                    false
                            );

                            return 1;
                        })

                        // /nick set <name>
                        .then(
                                Commands.literal("set")
                                        .then(
                                                Commands.argument(
                                                                "name",
                                                                StringArgumentType.greedyString()
                                                        )
                                                        .executes(context -> {

                                                            ServerPlayer player =
                                                                    context.getSource()
                                                                            .getPlayerOrException();

                                                            String nickname =
                                                                    StringArgumentType
                                                                            .getString(context, "name")
                                                                            .trim();

                                                            if (nickname.isBlank()) {
                                                                context.getSource().sendFailure(
                                                                        Component.literal(
                                                                                "닉네임은 비워둘 수 없어."
                                                                        )
                                                                );
                                                                return 0;
                                                            }

                                                            if (nickname.codePointCount(
                                                                    0,
                                                                    nickname.length()
                                                            ) > 16) {
                                                                context.getSource().sendFailure(
                                                                        Component.literal(
                                                                                "닉네임은 16자를 초과할 수 없어."
                                                                        )
                                                                );
                                                                return 0;
                                                            }

                                                            DataManager.getInstance().setNickname(
                                                                    player.getUUID(),
                                                                    nickname
                                                            );

                                                            NicknameNetworking.broadcastNickname(
                                                                    player,
                                                                    nickname
                                                            );

                                                            context.getSource().sendSuccess(
                                                                    () -> Component.literal(
                                                                            "닉네임이 변경됐어: " + nickname
                                                                    ),
                                                                    false
                                                            );

                                                            return 1;
                                                        })
                                        )
                        )

                        // /nick reset
                        .then(
                                Commands.literal("reset")
                                        .executes(context -> {

                                            ServerPlayer player =
                                                    context.getSource()
                                                            .getPlayerOrException();

                                            DataManager.getInstance().resetNickname(
                                                    player.getUUID()
                                            );

                                            NicknameNetworking.broadcastNickname(
                                                    player,
                                                    ""
                                            );

                                            context.getSource().sendSuccess(
                                                    () -> Component.literal(
                                                            "닉네임이 초기화됐어."
                                                    ),
                                                    false
                                            );

                                            return 1;
                                        })
                        )

                        // /nick color <color>
                        .then(
                                Commands.literal("color")
                                        .then(
                                                Commands.argument(
                                                                "color",
                                                                StringArgumentType.word()
                                                        )
                                                        .suggests(COLOR_SUGGESTIONS)
                                                        .executes(context -> {

                                                            ServerPlayer player =
                                                                    context.getSource()
                                                                            .getPlayerOrException();

                                                            String color =
                                                                    StringArgumentType.getString(
                                                                            context,
                                                                            "color"
                                                                    ).toLowerCase();

                                                            if (!COLORS.contains(color)) {
                                                                context.getSource().sendFailure(
                                                                        Component.literal(
                                                                                "사용할 수 없는 색상이야."
                                                                        )
                                                                );
                                                                return 0;
                                                            }

                                                            ChatFormatting formatting =
                                                                    ChatFormatting.getByName(color);

                                                            if (formatting == null
                                                                    || !formatting.isColor()) {
                                                                context.getSource().sendFailure(
                                                                        Component.literal(
                                                                                "올바르지 않은 색상이야."
                                                                        )
                                                                );
                                                                return 0;
                                                            }

                                                            DataManager.getInstance()
                                                                    .setNicknameColor(
                                                                            player.getUUID(),
                                                                            color
                                                                    );

                                                            NicknameNetworking.broadcastPlayerData(
                                                                    player
                                                            );

                                                            context.getSource().sendSuccess(
                                                                    () -> Component.literal(
                                                                            "닉네임 색상이 변경됐어: " + color
                                                                    ).withStyle(formatting),
                                                                    false
                                                            );

                                                            return 1;
                                                        })
                                        )

                                        // /nick color reset
                                        .then(
                                                Commands.literal("reset")
                                                        .executes(context -> {

                                                            ServerPlayer player =
                                                                    context.getSource()
                                                                            .getPlayerOrException();

                                                            DataManager.getInstance()
                                                                    .resetNicknameColor(
                                                                            player.getUUID()
                                                                    );

                                                            NicknameNetworking.broadcastPlayerData(
                                                                    player
                                                            );

                                                            context.getSource().sendSuccess(
                                                                    () -> Component.literal(
                                                                            "닉네임 색상이 초기화됐어."
                                                                    ),
                                                                    false
                                                            );

                                                            return 1;
                                                        })
                                        )
                        )
        );
    }
}
