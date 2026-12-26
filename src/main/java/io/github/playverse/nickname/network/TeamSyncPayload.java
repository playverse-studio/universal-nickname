
package io.github.playverse.nickname.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record TeamSyncPayload(
        String playerUuid,
        String teamId,
        String displayName,
        String color,
        String leaderUuid,
        String symbol,
        boolean tabEnabled
) implements CustomPacketPayload {

    public static final Type<TeamSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(
                    "universal_nickname",
                    "sync_team"
            ));

    public static final StreamCodec<RegistryFriendlyByteBuf, TeamSyncPayload> CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeUtf(payload.playerUuid(), 36);
                        buf.writeUtf(payload.teamId(), 16);
                        buf.writeUtf(payload.displayName(), 64);
                        buf.writeUtf(payload.color(), 32);
                        buf.writeUtf(payload.leaderUuid(), 36);
                        buf.writeUtf(payload.symbol(), 32);
                        buf.writeBoolean(payload.tabEnabled());
                    },
                    buf -> new TeamSyncPayload(
                            buf.readUtf(36),
                            buf.readUtf(16),
                            buf.readUtf(64),
                            buf.readUtf(32),
                            buf.readUtf(36),
                            buf.readUtf(32),
                            buf.readBoolean()
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
