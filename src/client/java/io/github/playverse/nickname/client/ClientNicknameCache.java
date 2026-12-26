package io.github.playverse.nickname.client;

import net.minecraft.ChatFormatting;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** 서버가 보내준 닉네임과 색상 */
public class ClientNicknameCache {

    private static final Map<String, String> NICKNAMES = new ConcurrentHashMap<>();
    private static final Map<String, ChatFormatting> COLORS = new ConcurrentHashMap<>();

    public static void setNickname(String uuid, String nickname, String color) {
        put(NICKNAMES, uuid, nickname.isBlank() ? null : nickname);
        put(COLORS, uuid, ChatFormatting.getByName(color));
    }

    /** 없으면 null */
    public static String getNickname(String uuid) {
        return NICKNAMES.get(uuid);
    }

    /** 없으면 null */
    public static ChatFormatting getColor(String uuid) {
        return COLORS.get(uuid);
    }

    public static void clear() {
        NICKNAMES.clear();
        COLORS.clear();
    }

    private static <T> void put(Map<String, T> map, String uuid, T value) {
        if (value == null) map.remove(uuid);
        else map.put(uuid, value);
    }
}
