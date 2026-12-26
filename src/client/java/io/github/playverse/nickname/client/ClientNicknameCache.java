package io.github.playverse.nickname.client;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientNicknameCache {

    private static final Map<String, String> NICKNAMES =
            new ConcurrentHashMap<>();

    private static final Map<String, String> NICKNAME_COLORS =
            new ConcurrentHashMap<>();

    public static void setNickname(
            String uuid,
            String nickname,
            String color
    ) {
        if (nickname == null || nickname.isBlank()) {
            NICKNAMES.remove(uuid);
        } else {
            NICKNAMES.put(uuid, nickname);
        }

        if (color == null || color.isBlank()) {
            NICKNAME_COLORS.remove(uuid);
        } else {
            NICKNAME_COLORS.put(uuid, color);
        }
    }

    // 기존 코드와의 호환성을 위한 메서드
    public static void setNickname(String uuid, String nickname) {
        setNickname(uuid, nickname, getNicknameColor(uuid));
    }

    public static String getNickname(String uuid) {
        return NICKNAMES.get(uuid);
    }

    public static String getNicknameColor(String uuid) {
        return NICKNAME_COLORS.get(uuid);
    }

    public static void setNicknameColor(String uuid, String color) {
        if (color == null || color.isBlank()) {
            NICKNAME_COLORS.remove(uuid);
        } else {
            NICKNAME_COLORS.put(uuid, color);
        }
    }

    public static void clear() {
        NICKNAMES.clear();
        NICKNAME_COLORS.clear();
    }
}