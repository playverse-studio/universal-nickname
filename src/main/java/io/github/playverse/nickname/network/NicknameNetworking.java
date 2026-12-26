package io.github.playverse.nickname.network;

import io.github.playverse.nickname.api.Nicknames;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

public class NicknameNetworking {

    public static void register() {
        PayloadTypeRegistry.playS2C().register(NicknameSyncPayload.TYPE, NicknameSyncPayload.CODEC);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> server.execute(() -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                NicknameSyncPayload payload = payloadOf(player.getUUID());
                if (!payload.nickname().isEmpty() || !payload.color().isEmpty()) send(handler.player, payload);
            }
            broadcast(server, handler.player.getUUID());
        }));
    }

    public static void broadcast(MinecraftServer server, UUID player) {
        NicknameSyncPayload payload = payloadOf(player);
        server.getPlayerList().getPlayers().forEach(target -> send(target, payload));
    }

    private static NicknameSyncPayload payloadOf(UUID player) {
        ChatFormatting color = Nicknames.getColor(player);
        return new NicknameSyncPayload(player.toString(), Nicknames.nameOf(player, ""), color == null ? "" : color.getName());
    }

    private static void send(ServerPlayer target, NicknameSyncPayload payload) {
        if (ServerPlayNetworking.canSend(target, NicknameSyncPayload.TYPE)) ServerPlayNetworking.send(target, payload);
    }
}
