package io.github.playverse.nickname.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.authlib.GameProfile;
import io.github.playverse.nickname.client.ClientNicknameCache;
import io.github.playverse.nickname.client.NicknameClientConfig;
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

    @ModifyReturnValue(method = "getTabListDisplayName", at = @At("RETURN"))
    private Component universalNickname$replaceTabName(Component original) {
        if (!NicknameClientConfig.SHOW_IN_TAB.getValue()) return original;
        String uuid = profile.getId().toString();
        String nickname = ClientNicknameCache.getNickname(uuid);
        ChatFormatting color = ClientNicknameCache.getColor(uuid);
        if (nickname == null && color == null) return original;

        MutableComponent name = Component.literal(nickname == null ? profile.getName() : nickname);
        return color == null ? name : name.withStyle(color);
    }
}
