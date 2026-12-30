package io.github.playverse.nickname;

import net.fabricmc.api.ModInitializer;

public final class UniversalNicknameFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        new UniversalNickname().onInitialize();
    }
}
