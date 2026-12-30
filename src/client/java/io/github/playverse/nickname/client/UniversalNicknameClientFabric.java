package io.github.playverse.nickname.client;

import net.fabricmc.api.ClientModInitializer;

public final class UniversalNicknameClientFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        new UniversalNicknameClient().onInitializeClient();
    }
}
