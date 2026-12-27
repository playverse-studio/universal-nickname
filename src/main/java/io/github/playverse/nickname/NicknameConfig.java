package io.github.playverse.nickname;

import io.github.playverse.config.api.Config;
import io.github.playverse.config.api.ConfigSide;
import io.github.playverse.config.api.Option;

public final class NicknameConfig {

    private static final Config CONFIG = new Config(UniversalNickname.MOD_ID, ConfigSide.SERVER);

    public static final Option<Boolean> CAN_RENAME = CONFIG.toggle("players.rename", true);
    public static final Option<Boolean> CAN_RECOLOR = CONFIG.toggle("players.recolor", true);

    private NicknameConfig() {}

    static void register() {}
}
