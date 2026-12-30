package io.github.playverse.nickname;

import net.neoforged.fml.common.Mod;

@Mod("universal_nickname")
public final class UniversalNicknameNeoForge {
    public UniversalNicknameNeoForge(net.neoforged.bus.api.IEventBus bus) {
        io.github.playverse.nickname.neoforge.Network.bind(bus);
        new UniversalNickname().onInitialize();
    }
}
