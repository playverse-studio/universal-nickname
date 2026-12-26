package io.github.playverse.nickname.network;

import io.github.playverse.nickname.UniversalNickname;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record NicknameSyncPayload(String playerUuid, String nickname, String color) implements CustomPacketPayload {

    public static final Type<NicknameSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(UniversalNickname.MOD_ID, "sync_nickname"));

    public static final StreamCodec<RegistryFriendlyByteBuf, NicknameSyncPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(36), NicknameSyncPayload::playerUuid,
            ByteBufCodecs.stringUtf8(64), NicknameSyncPayload::nickname,
            ByteBufCodecs.stringUtf8(32), NicknameSyncPayload::color,
            NicknameSyncPayload::new
    );

    @Override
    public Type<NicknameSyncPayload> type() {
        return TYPE;
    }
}
