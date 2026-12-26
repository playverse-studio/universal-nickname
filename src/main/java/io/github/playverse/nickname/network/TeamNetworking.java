
package io.github.playverse.nickname.network;

import io.github.playverse.nickname.data.TeamDataManager;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class TeamNetworking {

    public static void register() {

        PayloadTypeRegistry.playS2C().register(
                TeamSyncPayload.TYPE,
                TeamSyncPayload.CODEC
        );

        // 접속 시 전체 팀 정보 동기화
        ServerPlayConnectionEvents.JOIN.register(
                (handler, sender, server) -> {

                    server.execute(() -> {
                        broadcastAll(server);
                    });
                }
        );
    }

    // 모든 접속자에게 현재 온라인 플레이어들의 팀 정보 전송
    public static void broadcastAll(MinecraftServer server) {

        for (ServerPlayer target :
                server.getPlayerList().getPlayers()) {

            syncAllTo(target);
        }
    }

    // 특정 플레이어에게 전체 팀 정보 전송
    public static void syncAllTo(ServerPlayer target) {

        if (!ServerPlayNetworking.canSend(
                target,
                TeamSyncPayload.TYPE
        )) {
            System.out.println(
                    "[Universal Nickname] Client cannot receive team payload!"
            );
            return;
        }

        TeamDataManager manager =
                TeamDataManager.getInstance();

        boolean tabEnabled = manager.isTabEnabled();

        for (ServerPlayer onlinePlayer :
                target.getServer()
                        .getPlayerList()
                        .getPlayers()) {

            String teamId =
                    manager.getPlayerTeam(onlinePlayer.getUUID());

            // 팀이 없는 플레이어
            if (teamId == null) {

                send(
                        target,
                        onlinePlayer.getUUID().toString(),
                        "",
                        "",
                        "",
                        "",
                        "",
                        tabEnabled
                );

                continue;
            }

            TeamDataManager.TeamInfo team =
                    manager.getTeam(teamId);

            if (team == null) {
                continue;
            }

            String leaderUuid =
                    team.getLeader() == null
                            ? ""
                            : team.getLeader().toString();

            send(
                    target,
                    onlinePlayer.getUUID().toString(),
                    teamId,
                    team.getDisplayName(),
                    team.getColor(),
                    leaderUuid,
                    team.getSymbol(),
                    tabEnabled
            );
        }
    }

    private static void send(
            ServerPlayer target,
            String playerUuid,
            String teamId,
            String displayName,
            String color,
            String leaderUuid,
            String symbol,
            boolean tabEnabled
    ) {

        ServerPlayNetworking.send(
                target,
                new TeamSyncPayload(
                        playerUuid,
                        teamId,
                        displayName,
                        color,
                        leaderUuid,
                        symbol,
                        tabEnabled
                )
        );
    }
}
