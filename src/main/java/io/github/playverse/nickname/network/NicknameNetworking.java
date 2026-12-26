
package io.github.playverse.nickname.network;

import io.github.playverse.nickname.data.DataManager;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.server.level.ServerPlayer;

public class NicknameNetworking {

    public static void register() {

        PayloadTypeRegistry.playS2C().register(
                NicknameSyncPayload.TYPE,
                NicknameSyncPayload.CODEC
        );

        ServerPlayConnectionEvents.JOIN.register(
                (handler, sender, server) -> {

                    ServerPlayer player = handler.player;

                    server.execute(() -> {

                        if (!player.isAlive()
                                || server.getPlayerList().getPlayer(
                                player.getUUID()
                        ) == null) {
                            return;
                        }

                        String nickname =
                                DataManager.getInstance()
                                        .getNickname(player.getUUID());

                        syncAllTo(player);

                        if ((nickname != null && !nickname.isBlank())
                                || hasColor(player)) {

                            broadcastPlayerData(player);
                        }
                    });
                }
        );
    }

    // 색상 설정 여부
    private static boolean hasColor(ServerPlayer player) {
        String color = DataManager.getInstance()
                .getNicknameColor(player.getUUID());

        return color != null && !color.isBlank();
    }

    // 특정 플레이어에게 전체 닉네임과 색상 전송
    public static void syncAllTo(ServerPlayer target) {

        if (!ServerPlayNetworking.canSend(
                target,
                NicknameSyncPayload.TYPE
        )) {
            return;
        }

        for (ServerPlayer onlinePlayer :
                target.getServer()
                        .getPlayerList()
                        .getPlayers()) {

            String nickname =
                    DataManager.getInstance()
                            .getNickname(onlinePlayer.getUUID());

            String color =
                    DataManager.getInstance()
                            .getNicknameColor(onlinePlayer.getUUID());

            if (nickname == null) {
                nickname = "";
            }

            if (color == null) {
                color = "";
            }

            if (nickname.isBlank() && color.isBlank()) {
                continue;
            }

            ServerPlayNetworking.send(
                    target,
                    new NicknameSyncPayload(
                            onlinePlayer.getUUID().toString(),
                            nickname,
                            color
                    )
            );
        }
    }

    // 닉네임 변경 내용 전송
    public static void broadcastNickname(
            ServerPlayer sourcePlayer,
            String nickname
    ) {
        broadcastPlayerData(sourcePlayer);
    }

    // 닉네임과 색상 전체 상태 전송
    public static void broadcastPlayerData(
            ServerPlayer sourcePlayer
    ) {

        String nickname =
                DataManager.getInstance()
                        .getNickname(sourcePlayer.getUUID());

        String color =
                DataManager.getInstance()
                        .getNicknameColor(sourcePlayer.getUUID());

        if (nickname == null) {
            nickname = "";
        }

        if (color == null) {
            color = "";
        }

        for (ServerPlayer target :
                sourcePlayer.getServer()
                        .getPlayerList()
                        .getPlayers()) {

            if (!ServerPlayNetworking.canSend(
                    target,
                    NicknameSyncPayload.TYPE
            )) {
                continue;
            }

            ServerPlayNetworking.send(
                    target,
                    new NicknameSyncPayload(
                            sourcePlayer.getUUID().toString(),
                            nickname,
                            color
                    )
            );
        }
    }
}
