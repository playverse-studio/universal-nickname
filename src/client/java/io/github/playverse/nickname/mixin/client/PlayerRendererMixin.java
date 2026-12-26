
package io.github.playverse.nickname.mixin.client;

import io.github.playverse.nickname.client.ClientNicknameCache;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {

    @ModifyVariable(
            method = "renderNameTag",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private Component universalNickname$replaceName(
            Component original,
            AbstractClientPlayer player,
            Component displayName,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            float partialTick
    ) {
        String nickname = ClientNicknameCache.getNickname(
                player.getUUID().toString()
        );

        if (nickname == null || nickname.isBlank()) {
            return original;
        }

        return Component.literal(nickname);
    }
}
