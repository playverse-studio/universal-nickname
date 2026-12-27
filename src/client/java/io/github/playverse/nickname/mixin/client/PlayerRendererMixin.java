package io.github.playverse.nickname.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.playverse.nickname.client.ClientNicknameCache;
import io.github.playverse.nickname.client.NicknameClientConfig;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {

    @ModifyVariable(method = "renderNameTag", at = @At("HEAD"), argsOnly = true)
    private Component universalNickname$replaceName(Component original, @Local(argsOnly = true) AbstractClientPlayer player) {
        if (!NicknameClientConfig.SHOW_ABOVE_HEAD.getValue()) return original;
        String nickname = ClientNicknameCache.getNickname(player.getUUID().toString());
        return nickname == null ? original : Component.literal(nickname);
    }
}
