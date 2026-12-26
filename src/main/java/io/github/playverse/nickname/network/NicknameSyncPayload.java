
package io.github.playverse.nickname.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record NicknameSyncPayload(
        String playerUuid,
        String nickname,
        String color
) implements CustomPacketPayload {

    public static final Type<NicknameSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(
                    "universal_nickname",
                    "sync_nickname"
            ));

    public static final StreamCodec<RegistryFriendlyByteBuf, NicknameSyncPayload> CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeUtf(payload.playerUuid(), 36);
                        buf.writeUtf(payload.nickname(), 64);
                        buf.writeUtf(payload.color(), 32);
                    },
                    buf -> new NicknameSyncPayload(
                            buf.readUtf(36),
                            buf.readUtf(64),
                            buf.readUtf(32)
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
