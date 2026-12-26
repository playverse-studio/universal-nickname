
package io.github.playverse.nickname.mixin.client;

import io.github.playverse.nickname.client.ClientNicknameCache;
import io.github.playverse.nickname.client.TeamClientCache;
import io.github.playverse.nickname.client.TeamClientCache.TeamInfo;

import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerInfo.class)
public abstract class PlayerInfoMixin {

    private static final ResourceLocation RED_BADGE_FONT =
            ResourceLocation.fromNamespaceAndPath(
                    "universal_nickname",
                    "team"
            );

    @Inject(
            method = "getTabListDisplayName",
            at = @At("RETURN"),
            cancellable = true
    )
    private void universalNickname$replaceTabName(
            CallbackInfoReturnable<Component> cir
    ) {

        PlayerInfo playerInfo = (PlayerInfo) (Object) this;

        String uuid =
                playerInfo.getProfile().getId().toString();

        String nickname =
                ClientNicknameCache.getNickname(uuid);

        if (nickname == null || nickname.isBlank()) {
            nickname = playerInfo.getProfile().getName();
        }

        MutableComponent result =
                Component.literal("");

        if (TeamClientCache.isTabEnabled()) {

            TeamInfo team =
                    TeamClientCache.getTeam(uuid);

            if (team != null) {

                if ("red".equalsIgnoreCase(team.teamId())) {

                    MutableComponent badge =
                            Component.literal("\uE000");

                    badge.setStyle(
                            Style.EMPTY.withFont(RED_BADGE_FONT)
                    );

                    result.append(badge);
                    result.append(Component.literal(" "));

                } else if (
                        team.symbol() != null
                                && !team.symbol().isBlank()
                ) {

                    ChatFormatting color =
                            ChatFormatting.getByName(team.color());

                    MutableComponent symbol =
                            Component.literal(team.symbol());

                    if (color != null) {
                        symbol.withStyle(color);
                    }

                    result.append(symbol);
                    result.append(Component.literal(" "));
                }
            }
        }

        // 개인 닉네임 색상 적용
        MutableComponent nicknameComponent =
                Component.literal(nickname);

        String nicknameColor =
                ClientNicknameCache.getNicknameColor(uuid);

        if (nicknameColor != null && !nicknameColor.isBlank()) {

            ChatFormatting color =
                    ChatFormatting.getByName(nicknameColor);

            if (color != null) {
                nicknameComponent.withStyle(color);
            }
        }

        result.append(nicknameComponent);

        cir.setReturnValue(result);
    }
}
