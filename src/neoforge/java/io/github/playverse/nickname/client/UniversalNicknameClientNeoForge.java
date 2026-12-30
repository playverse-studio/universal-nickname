package io.github.playverse.nickname.client;

import net.neoforged.fml.common.Mod;

@Mod(value = "universal_nickname", dist = net.neoforged.api.distmarker.Dist.CLIENT)
public final class UniversalNicknameClientNeoForge {
    public UniversalNicknameClientNeoForge(net.neoforged.bus.api.IEventBus bus) {
        io.github.playverse.nickname.neoforge.ClientHooks.INSTANCE.setBus(bus);
        new UniversalNicknameClient().onInitializeClient();
    }
}
