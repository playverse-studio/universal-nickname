package io.github.playverse.nickname.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.authlib.GameProfile;
import io.github.playverse.nickname.client.ClientNicknameCache;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerInfo.class)
public abstract class PlayerInfoMixin {

    @Shadow
    @Final
    private GameProfile profile;

    // 다른 모드도 TAB 이름을 이어서 수정할 수 있도록 반환값만 바꾼다
    @ModifyReturnValue(method = "getTabListDisplayName", at = @At("RETURN"))
    private Component universalNickname$replaceTabName(Component original) {
        String uuid = profile.getId().toString();
        String nickname = ClientNicknameCache.getNickname(uuid);
        ChatFormatting color = ClientNicknameCache.getColor(uuid);
        if (nickname == null && color == null) return original;

        MutableComponent name = Component.literal(nickname == null ? profile.getName() : nickname);
        return color == null ? name : name.withStyle(color);
    }
}
