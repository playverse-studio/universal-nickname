package io.github.playverse.nickname.network;

import io.github.playverse.nickname.data.DataManager;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

import java.util.Objects;

public class NicknameNetworking {

    public static void register() {
        PayloadTypeRegistry.playS2C().register(NicknameSyncPayload.TYPE, NicknameSyncPayload.CODEC);

        // JOIN 시점에는 아직 접속자 목록에 없으므로 다음 작업으로 미룬다
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> server.execute(() -> {
            ServerPlayer joined = handler.player;
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                NicknameSyncPayload payload = payloadOf(player);
                if (!payload.nickname().isEmpty() || !payload.color().isEmpty()) send(joined, payload);
            }
            broadcast(joined);
        }));
    }

    /** 플레이어의 닉네임과 색상을 모든 접속자에게 보낸다. */
    public static void broadcast(ServerPlayer player) {
        NicknameSyncPayload payload = payloadOf(player);
        player.server.getPlayerList().getPlayers().forEach(target -> send(target, payload));
    }

    private static NicknameSyncPayload payloadOf(ServerPlayer player) {
        DataManager data = DataManager.getInstance();
        return new NicknameSyncPayload(
                player.getUUID().toString(),
                Objects.requireNonNullElse(data.getNickname(player.getUUID()), ""),
                Objects.requireNonNullElse(data.getNicknameColor(player.getUUID()), "")
        );
    }

    private static void send(ServerPlayer target, NicknameSyncPayload payload) {
        if (ServerPlayNetworking.canSend(target, NicknameSyncPayload.TYPE)) ServerPlayNetworking.send(target, payload);
    }
}
