
package io.github.playverse.nickname.team;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;

import io.github.playverse.nickname.data.DataManager;
import io.github.playverse.nickname.data.TeamDataManager;
import io.github.playverse.nickname.network.TeamNetworking;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

public class TeamCommand {

    public static void register(
            CommandDispatcher<CommandSourceStack> dispatcher
    ) {

        dispatcher.register(
                Commands.literal("team")

                        // 팀 생성
                        .then(Commands.literal("create")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("id", StringArgumentType.word())
                                        .then(Commands.argument("name", StringArgumentType.word())
                                                .then(Commands.argument("color", StringArgumentType.word())
                                                        .executes(context -> {

                                                            String id = StringArgumentType.getString(context, "id").toLowerCase();
                                                            String name = StringArgumentType.getString(context, "name");
                                                            String colorName = StringArgumentType.getString(context, "color");

                                                            ChatFormatting color = ChatFormatting.getByName(colorName);

                                                            if (color == null || !color.isColor()) {
                                                                context.getSource().sendFailure(
                                                                        Component.literal("올바른 색상을 입력해주세요.")
                                                                );
                                                                return 0;
                                                            }

                                                            ServerPlayer creator = context.getSource().getEntity() instanceof ServerPlayer player
                                                                    ? player : null;

                                                            UUID leader = creator == null ? null : creator.getUUID();

                                                            TeamDataManager manager = TeamDataManager.getInstance();

                                                            if (!manager.createTeam(id, name, color.getName(), leader)) {
                                                                context.getSource().sendFailure(
                                                                        Component.literal("팀 생성에 실패했습니다. 팀 ID가 중복되었거나 이미 다른 팀에 소속되어 있습니다.")
                                                                );
                                                                return 0;
                                                            }

                                                            TeamNetworking.broadcastAll(context.getSource().getServer());

                                                            context.getSource().sendSuccess(
                                                                    () -> Component.literal("팀 '" + name + "' 생성 완료!"),
                                                                    true
                                                            );

                                                            return 1;
                                                        })
                                                )
                                        )
                                )
                        )

                        // 팀 심볼 설정 및 초기화
                        .then(Commands.literal("symbol")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("id", StringArgumentType.word())
                                        .then(Commands.argument("symbol", StringArgumentType.string())
                                                .executes(context -> {

                                                    String teamId = StringArgumentType.getString(context, "id").toLowerCase();
                                                    String symbol = StringArgumentType.getString(context, "symbol");

                                                    TeamDataManager manager = TeamDataManager.getInstance();

                                                    TeamDataManager.TeamInfo team = manager.getTeam(teamId);

                                                    if (team == null) {
                                                        context.getSource().sendFailure(
                                                                Component.literal("존재하지 않는 팀입니다.")
                                                        );
                                                        return 0;
                                                    }

                                                    if (symbol.equalsIgnoreCase("reset")) {
                                                        symbol = "";
                                                    }

                                                    if (!manager.setTeamSymbol(teamId, symbol)) {
                                                        context.getSource().sendFailure(
                                                                Component.literal("팀 심볼 설정에 실패했습니다.")
                                                        );
                                                        return 0;
                                                    }

                                                    TeamNetworking.broadcastAll(context.getSource().getServer());

                                                    String finalSymbol = symbol;

                                                    context.getSource().sendSuccess(
                                                            () -> Component.literal(
                                                                    finalSymbol.isEmpty()
                                                                            ? team.getDisplayName() + " 팀의 심볼을 제거했습니다."
                                                                            : team.getDisplayName() + " 팀의 심볼을 " + finalSymbol + "로 설정했습니다."
                                                            ),
                                                            true
                                                    );

                                                    return 1;
                                                })
                                        )
                                )
                        )

                        // 팀 색상 변경
                        .then(Commands.literal("color")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("id", StringArgumentType.word())
                                        .then(Commands.argument("color", StringArgumentType.word())
                                                .executes(context -> {

                                                    String teamId = StringArgumentType.getString(context, "id").toLowerCase();
                                                    String colorName = StringArgumentType.getString(context, "color");

                                                    ChatFormatting color = ChatFormatting.getByName(colorName);

                                                    if (color == null || !color.isColor()) {
                                                        context.getSource().sendFailure(
                                                                Component.literal("올바른 색상을 입력해주세요.")
                                                        );
                                                        return 0;
                                                    }

                                                    TeamDataManager manager = TeamDataManager.getInstance();

                                                    TeamDataManager.TeamInfo team = manager.getTeam(teamId);

                                                    if (team == null) {
                                                        context.getSource().sendFailure(
                                                                Component.literal("존재하지 않는 팀입니다.")
                                                        );
                                                        return 0;
                                                    }

                                                    if (!manager.setTeamColor(teamId, color.getName())) {
                                                        context.getSource().sendFailure(
                                                                Component.literal("팀 색상 변경에 실패했습니다.")
                                                        );
                                                        return 0;
                                                    }

                                                    TeamNetworking.broadcastAll(context.getSource().getServer());

                                                    context.getSource().sendSuccess(
                                                            () -> Component.literal(
                                                                    team.getDisplayName() + " 팀의 색상을 "
                                                                            + color.getName() + "으로 변경했습니다."
                                                            ).withStyle(color),
                                                            true
                                                    );

                                                    return 1;
                                                })
                                        )
                                )
                        )

                        // TAB 팀 심볼 표시 설정
                        .then(Commands.literal("tab")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.literal("on")
                                        .executes(context -> {

                                            TeamDataManager manager = TeamDataManager.getInstance();

                                            manager.setTabEnabled(true);

                                            TeamNetworking.broadcastAll(context.getSource().getServer());

                                            context.getSource().sendSuccess(
                                                    () -> Component.literal("TAB 팀 심볼 표시를 활성화했습니다.")
                                                            .withStyle(ChatFormatting.GREEN),
                                                    true
                                            );

                                            return 1;
                                        })
                                )
                                .then(Commands.literal("off")
                                        .executes(context -> {

                                            TeamDataManager manager = TeamDataManager.getInstance();

                                            manager.setTabEnabled(false);

                                            TeamNetworking.broadcastAll(context.getSource().getServer());

                                            context.getSource().sendSuccess(
                                                    () -> Component.literal("TAB 팀 심볼 표시를 비활성화했습니다.")
                                                            .withStyle(ChatFormatting.RED),
                                                    true
                                            );

                                            return 1;
                                        })
                                )
                        )

                        // 팀 가입 및 이동
                        .then(Commands.literal("join")
                                .then(Commands.argument("id", StringArgumentType.word())
                                        .executes(context -> {

                                            ServerPlayer player = context.getSource().getPlayerOrException();

                                            String teamId = StringArgumentType.getString(context, "id").toLowerCase();

                                            TeamDataManager manager = TeamDataManager.getInstance();

                                            TeamDataManager.TeamInfo team = manager.getTeam(teamId);

                                            if (team == null) {
                                                context.getSource().sendFailure(
                                                        Component.literal("존재하지 않는 팀입니다.")
                                                );
                                                return 0;
                                            }

                                            String currentTeam = manager.getPlayerTeam(player.getUUID());

                                            if (teamId.equals(currentTeam)) {
                                                context.getSource().sendFailure(
                                                        Component.literal("이미 해당 팀에 가입되어 있습니다.")
                                                );
                                                return 0;
                                            }

                                            if (currentTeam != null &&
                                                    manager.isLeader(player.getUUID(), currentTeam)) {

                                                context.getSource().sendFailure(
                                                        Component.literal("팀장은 팀을 이동하기 전에 팀장 권한을 이전해야 합니다.")
                                                );
                                                return 0;
                                            }

                                            manager.setPlayerTeam(player.getUUID(), teamId);

                                            TeamNetworking.broadcastAll(context.getSource().getServer());

                                            context.getSource().sendSuccess(
                                                    () -> Component.literal(team.getDisplayName() + " 팀에 가입했습니다."),
                                                    false
                                            );

                                            return 1;
                                        })
                                )
                        )

                        // 팀 탈퇴
                        .then(Commands.literal("leave")
                                .executes(context -> {

                                    ServerPlayer player = context.getSource().getPlayerOrException();

                                    TeamDataManager manager = TeamDataManager.getInstance();

                                    String teamId = manager.getPlayerTeam(player.getUUID());

                                    if (teamId == null) {
                                        context.getSource().sendFailure(
                                                Component.literal("현재 소속된 팀이 없습니다.")
                                        );
                                        return 0;
                                    }

                                    if (manager.isLeader(player.getUUID(), teamId)) {
                                        context.getSource().sendFailure(
                                                Component.literal("팀장은 팀장 권한을 이전해야 탈퇴할 수 있습니다.")
                                        );
                                        return 0;
                                    }

                                    manager.removePlayer(player.getUUID());

                                    TeamNetworking.broadcastAll(context.getSource().getServer());

                                    context.getSource().sendSuccess(
                                            () -> Component.literal("팀에서 탈퇴했습니다."),
                                            false
                                    );

                                    return 1;
                                })
                        )

                        // 팀장 권한 이전
                        .then(Commands.literal("promote")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(context -> {

                                            ServerPlayer sender = context.getSource().getPlayerOrException();
                                            ServerPlayer target = EntityArgument.getPlayer(context, "player");

                                            TeamDataManager manager = TeamDataManager.getInstance();

                                            String teamId = manager.getPlayerTeam(sender.getUUID());

                                            if (teamId == null) {
                                                context.getSource().sendFailure(
                                                        Component.literal("팀에 가입되어 있지 않습니다.")
                                                );
                                                return 0;
                                            }

                                            if (!manager.isLeader(sender.getUUID(), teamId)) {
                                                context.getSource().sendFailure(
                                                        Component.literal("팀장만 권한을 이전할 수 있습니다.")
                                                );
                                                return 0;
                                            }

                                            if (!manager.transferLeader(sender.getUUID(), target.getUUID())) {
                                                context.getSource().sendFailure(
                                                        Component.literal("팀장 권한 이전에 실패했습니다. 대상이 같은 팀에 있는지 확인해주세요.")
                                                );
                                                return 0;
                                            }

                                            TeamNetworking.broadcastAll(context.getSource().getServer());

                                            context.getSource().sendSuccess(
                                                    () -> Component.literal(target.getGameProfile().getName() + "님에게 팀장 권한을 이전했습니다."),
                                                    false
                                            );

                                            target.sendSystemMessage(
                                                    Component.literal("팀장 권한을 받았습니다.")
                                                            .withStyle(ChatFormatting.GREEN)
                                            );

                                            return 1;
                                        })
                                )
                        )

                        // 팀 해체
                        .then(Commands.literal("disband")
                                .then(Commands.argument("id", StringArgumentType.word())
                                        .executes(context -> {

                                            String teamId = StringArgumentType.getString(context, "id").toLowerCase();

                                            TeamDataManager manager = TeamDataManager.getInstance();

                                            TeamDataManager.TeamInfo team = manager.getTeam(teamId);

                                            if (team == null) {
                                                context.getSource().sendFailure(
                                                        Component.literal("존재하지 않는 팀입니다.")
                                                );
                                                return 0;
                                            }

                                            boolean admin = context.getSource().hasPermission(2);

                                            boolean leader = context.getSource().getEntity() instanceof ServerPlayer player
                                                    && manager.isLeader(player.getUUID(), teamId);

                                            if (!admin && !leader) {
                                                context.getSource().sendFailure(
                                                        Component.literal("팀장 또는 관리자만 팀을 해체할 수 있습니다.")
                                                );
                                                return 0;
                                            }

                                            manager.disbandTeam(teamId);

                                            TeamNetworking.broadcastAll(context.getSource().getServer());

                                            context.getSource().sendSuccess(
                                                    () -> Component.literal(team.getDisplayName() + " 팀이 해체되었습니다."),
                                                    true
                                            );

                                            return 1;
                                        })
                                )
                        )

                        // 팀 목록
                        .then(Commands.literal("list")
                                .executes(context -> {

                                    TeamDataManager manager = TeamDataManager.getInstance();

                                    if (manager.getTeams().isEmpty()) {
                                        context.getSource().sendSuccess(
                                                () -> Component.literal("생성된 팀이 없습니다."),
                                                false
                                        );
                                        return 1;
                                    }

                                    context.getSource().sendSuccess(
                                            () -> Component.literal("===== 팀 목록 =====")
                                                    .withStyle(ChatFormatting.GOLD),
                                            false
                                    );

                                    manager.getTeams().forEach((id, team) -> {

                                        ChatFormatting color = ChatFormatting.getByName(team.getColor());

                                        MutableComponent line = Component.literal(
                                                "[" + id + "] " + team.getDisplayName()
                                        );

                                        if (color != null && color.isColor()) {
                                            line.withStyle(color);
                                        }

                                        Component finalLine = line;

                                        context.getSource().sendSuccess(
                                                () -> finalLine,
                                                false
                                        );
                                    });

                                    return 1;
                                })
                        )

                        // 팀 정보
                        .then(Commands.literal("info")
                                .then(Commands.argument("id", StringArgumentType.word())
                                        .executes(context -> {

                                            String teamId = StringArgumentType.getString(context, "id").toLowerCase();

                                            TeamDataManager manager = TeamDataManager.getInstance();

                                            TeamDataManager.TeamInfo team = manager.getTeam(teamId);

                                            if (team == null) {
                                                context.getSource().sendFailure(
                                                        Component.literal("존재하지 않는 팀입니다.")
                                                );
                                                return 0;
                                            }

                                            UUID leaderUuid = team.getLeader();

                                            String leaderName = "없음";

                                            if (leaderUuid != null) {
                                                leaderName = DataManager.getInstance().getNickname(leaderUuid);

                                                if (leaderName == null || leaderName.isBlank()) {
                                                    ServerPlayer onlineLeader = context.getSource()
                                                            .getServer()
                                                            .getPlayerList()
                                                            .getPlayer(leaderUuid);

                                                    leaderName = onlineLeader != null
                                                            ? onlineLeader.getGameProfile().getName()
                                                            : leaderUuid.toString();
                                                }
                                            }

                                            context.getSource().sendSuccess(
                                                    () -> Component.literal("===== 팀 정보 =====")
                                                            .withStyle(ChatFormatting.GOLD),
                                                    false
                                            );

                                            context.getSource().sendSuccess(
                                                    () -> Component.literal("팀 ID: " + teamId),
                                                    false
                                            );

                                            context.getSource().sendSuccess(
                                                    () -> Component.literal("팀 이름: " + team.getDisplayName()),
                                                    false
                                            );

                                            context.getSource().sendSuccess(
                                                    () -> Component.literal("팀 색상: " + team.getColor()),
                                                    false
                                            );

                                            context.getSource().sendSuccess(
                                                    () -> Component.literal("팀 심볼: " +
                                                            (team.getSymbol().isEmpty() ? "없음" : team.getSymbol())),
                                                    false
                                            );

                                            String finalLeaderName = leaderName;

                                            context.getSource().sendSuccess(
                                                    () -> Component.literal("팀장: " + finalLeaderName),
                                                    false
                                            );

                                            return 1;
                                        })
                                )
                        )
        );
    }
}
