
package io.github.playverse.nickname.client;

import io.github.playverse.nickname.network.TeamSyncPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

public class TeamClientNetworking {

    public static void register() {

        ClientPlayNetworking.registerGlobalReceiver(
                TeamSyncPayload.TYPE,
                (payload, context) -> {

                    TeamClientCache.setTeam(
                            payload.playerUuid(),
                            payload.teamId(),
                            payload.displayName(),
                            payload.color(),
                            payload.leaderUuid(),
                            payload.symbol(),
                            payload.tabEnabled()
                    );

                    System.out.println(
                            "[Universal Nickname] Received team: "
                                    + payload.playerUuid()
                                    + " -> "
                                    + payload.teamId()
                                    + " (symbol: "
                                    + payload.symbol()
                                    + ", TAB: "
                                    + payload.tabEnabled()
                                    + ")"
                    );
                }
        );

        ClientPlayConnectionEvents.DISCONNECT.register(
                (handler, client) -> {
                    TeamClientCache.clear();

                    System.out.println(
                            "[Universal Nickname] Team cache cleared!"
                    );
                }
        );

        System.out.println(
                "[Universal Nickname] Team client networking registered!"
        );
    }
}
