
package io.github.playverse.nickname.client;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TeamClientCache {

    private static final Map<String, TeamInfo> TEAMS =
            new ConcurrentHashMap<>();

    // TAB 팀 심볼 표시 여부
    private static volatile boolean tabEnabled = false;

    public static void setTeam(
            String playerUuid,
            String teamId,
            String displayName,
            String color,
            String leaderUuid,
            String symbol,
            boolean tabEnabled
    ) {

        TeamClientCache.tabEnabled = tabEnabled;

        if (teamId == null || teamId.isBlank()) {
            TEAMS.remove(playerUuid);
            return;
        }

        TEAMS.put(
                playerUuid,
                new TeamInfo(
                        teamId,
                        displayName,
                        color,
                        leaderUuid,
                        symbol
                )
        );
    }

    // 플레이어 팀 정보 가져오기
    public static TeamInfo getTeam(String playerUuid) {
        return TEAMS.get(playerUuid);
    }

    // TAB 팀 심볼 표시 여부
    public static boolean isTabEnabled() {
        return tabEnabled;
    }

    // 캐시 초기화
    public static void clear() {
        TEAMS.clear();
        tabEnabled = false;
    }

    public record TeamInfo(
            String teamId,
            String displayName,
            String color,
            String leaderUuid,
            String symbol
    ) {}
}
