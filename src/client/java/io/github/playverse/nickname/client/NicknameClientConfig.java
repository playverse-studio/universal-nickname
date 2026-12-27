package io.github.playverse.nickname.client;

import io.github.playverse.config.api.Config;
import io.github.playverse.config.api.ConfigSide;
import io.github.playverse.config.api.Option;
import io.github.playverse.nickname.UniversalNickname;

public final class NicknameClientConfig {

    private static final Config CONFIG = new Config(UniversalNickname.MOD_ID, ConfigSide.CLIENT);

    public static final Option<Boolean> SHOW_IN_CHAT = CONFIG.toggle("show.chat", true);
    public static final Option<Boolean> SHOW_IN_TAB = CONFIG.toggle("show.tab", true);
    public static final Option<Boolean> SHOW_ABOVE_HEAD = CONFIG.toggle("show.name_tag", true);

    private NicknameClientConfig() {}

    static void register() {}
}
