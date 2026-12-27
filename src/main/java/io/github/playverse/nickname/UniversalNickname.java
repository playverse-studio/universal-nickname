package io.github.playverse.nickname;

import io.github.playverse.nickname.data.DataManager;
import io.github.playverse.nickname.network.NicknameNetworking;
import io.github.playverse.nickname.nickname.NicknameCommand;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UniversalNickname implements ModInitializer {

    public static final String MOD_ID = "universal_nickname";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        NicknameConfig.register();
        NicknameNetworking.register();
        ServerLifecycleEvents.SERVER_STARTING.register(DataManager.getInstance()::load);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> DataManager.getInstance().unload());
        CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) -> NicknameCommand.register(dispatcher));
    }
}
