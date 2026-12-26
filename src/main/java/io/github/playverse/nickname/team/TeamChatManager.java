
package io.github.playverse.nickname.team;

import com.mojang.brigadier.CommandDispatcher;

import io.github.playverse.nickname.data.DataManager;
import io.github.playverse.nickname.data.TeamDataManager;

import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TeamChatManager {

    // 팀 채팅 모드인 플레이어 UUID
    private static final Set<UUID> TEAM_CHAT_PLAYERS =
            ConcurrentHashMap.newKeySet();

    // 채팅 이벤트 등록
    public static void registerEvents() {

        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register(
                (message, sender, boundChatType) -> {

                    UUID senderUuid = sender.getUUID();

                    // 전체 채팅 모드라면 바닐라 채팅 허용
                    if (!TEAM_CHAT_PLAYERS.contains(senderUuid)) {
                        return true;
                    }

                    TeamDataManager manager =
                            TeamDataManager.getInstance();

                    String teamId =
                            manager.getPlayerTeam(senderUuid);

                    // 팀이 없는 경우 전체 채팅으로 복귀
                    if (teamId == null) {
                        TEAM_CHAT_PLAYERS.remove(senderUuid);

                        sender.sendSystemMessage(
                                Component.literal(
                                        "팀이 없어 전체 채팅으로 전환되었습니다."
                                ).withStyle(ChatFormatting.YELLOW)
                        );

                        return false;
                    }

                    TeamDataManager.TeamInfo team =
                            manager.getTeam(teamId);

                    if (team == null) {
                        TEAM_CHAT_PLAYERS.remove(senderUuid);

                        sender.sendSystemMessage(
                                Component.literal(
                                        "팀 정보를 찾을 수 없어 전체 채팅으로 전환되었습니다."
                                ).withStyle(ChatFormatting.YELLOW)
                        );

                        return false;
                    }

                    // 발신자 닉네임
                    String nickname =
                            DataManager.getInstance()
                                    .getNickname(senderUuid);

                    if (nickname == null || nickname.isBlank()) {
                        nickname = sender.getGameProfile().getName();
                    }

                    // 팀 이름 접두사
                    MutableComponent prefix =
                            Component.literal(
                                    "[" + team.getDisplayName() + "] "
                            );

                    ChatFormatting color =
                            ChatFormatting.getByName(team.getColor());

                    if (color != null && color.isColor()) {
                        prefix.withStyle(color);
                    }

                    // 최종 메시지
                    Component formattedMessage =
                            prefix
                                    .append(
                                            Component.literal(
                                                    nickname + ": "
                                            ).withStyle(ChatFormatting.WHITE)
                                    )
                                    .append(message.decoratedContent());

                    // 같은 팀의 온라인 플레이어에게 전달
                    for (ServerPlayer recipient :
                            sender.getServer()
                                    .getPlayerList()
                                    .getPlayers()) {

                        String recipientTeam =
                                manager.getPlayerTeam(
                                        recipient.getUUID()
                                );

                        if (teamId.equals(recipientTeam)) {
                            recipient.sendSystemMessage(
                                    formattedMessage
                            );
                        }
                    }

                    // 바닐라 전체 채팅 차단
                    return false;
                }
        );
    }

    // 명령어 등록
    public static void registerCommands(
            CommandDispatcher<CommandSourceStack> dispatcher
    ) {

        // /tc : 팀 채팅 전환
        dispatcher.register(
                Commands.literal("tc")
                        .executes(context -> {

                            ServerPlayer player =
                                    context.getSource().getPlayerOrException();

                            String teamId =
                                    TeamDataManager.getInstance()
                                            .getPlayerTeam(player.getUUID());

                            if (teamId == null) {
                                context.getSource().sendFailure(
                                        Component.literal(
                                                "팀에 가입해야 팀 채팅을 사용할 수 있습니다."
                                        )
                                );
                                return 0;
                            }

                            TEAM_CHAT_PLAYERS.add(player.getUUID());

                            player.sendSystemMessage(
                                    Component.literal(
                                            "채팅 모드: 팀 채팅"
                                    ).withStyle(ChatFormatting.GREEN)
                            );

                            return 1;
                        })
        );

        // /gc : 전체 채팅 전환
        dispatcher.register(
                Commands.literal("gc")
                        .executes(context -> {

                            ServerPlayer player =
                                    context.getSource().getPlayerOrException();

                            TEAM_CHAT_PLAYERS.remove(player.getUUID());

                            player.sendSystemMessage(
                                    Component.literal(
                                            "채팅 모드: 전체 채팅"
                                    ).withStyle(ChatFormatting.GREEN)
                            );

                            return 1;
                        })
        );
    }

    // 서버 종료 및 재시작 시 초기화용
    public static void clear() {
        TEAM_CHAT_PLAYERS.clear();
    }
}
