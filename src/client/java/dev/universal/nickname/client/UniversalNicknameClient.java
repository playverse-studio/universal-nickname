
package dev.universal.nickname.client;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import dev.universal.nickname.client.NicknameClientNetworking;
import dev.universal.nickname.client.TeamClientNetworking;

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
