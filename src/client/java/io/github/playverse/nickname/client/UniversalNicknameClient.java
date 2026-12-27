package io.github.playverse.nickname.client;

import io.github.playverse.nickname.network.NicknameSyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class UniversalNicknameClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        NicknameClientConfig.register();
        ClientPlayNetworking.registerGlobalReceiver(NicknameSyncPayload.TYPE, (payload, context) ->
                ClientNicknameCache.setNickname(payload.playerUuid(), payload.nickname(), payload.color()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientNicknameCache.clear());
        ClientReceiveMessageEvents.MODIFY_GAME.register((message, overlay) ->
                overlay || !NicknameClientConfig.SHOW_IN_CHAT.getValue() ? message : NicknameChatFormatter.format(message));
    }
}
