
package io.github.playverse.nickname.client;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.github.playverse.nickname.client.NicknameClientNetworking;
import io.github.playverse.nickname.client.TeamClientNetworking;

public class UniversalNicknameClient implements ClientModInitializer {

    private static final Logger LOGGER =
            LoggerFactory.getLogger("universal_nickname");

    @Override
    public void onInitializeClient() {
        TeamClientNetworking.register();
        NicknameClientNetworking.register();
        LOGGER.info("NicknameClientNetworking 등록 완료!");
        LOGGER.info("Universal Nickname client initialized!");
    }
}
