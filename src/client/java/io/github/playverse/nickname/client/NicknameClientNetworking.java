package io.github.playverse.nickname.client;

import io.github.playverse.nickname.network.NicknameSyncPayload;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

public class NicknameClientNetworking {

    public static void register() {

        ClientPlayNetworking.registerGlobalReceiver(
                NicknameSyncPayload.TYPE,
                (payload, context) -> {

                    ClientNicknameCache.setNickname(
                            payload.playerUuid(),
                            payload.nickname(),
                            payload.color()
                    );

                    System.out.println(
                            "[Universal Nickname] Received player data: "
                                    + payload.playerUuid()
                                    + " -> "
                                    + payload.nickname()
                                    + " / "
                                    + payload.color()
                    );
                }
        );

        ClientPlayConnectionEvents.DISCONNECT.register(
                (handler, client) -> {
                    ClientNicknameCache.clear();

                    System.out.println(
                            "[Universal Nickname] Nickname cache cleared!"
                    );
                }
        );

        NicknameChatFormatter.register();

        System.out.println(
                "[Universal Nickname] Client networking registered!"
        );
    }
}