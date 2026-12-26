
package io.github.playverse.nickname.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class TeamDataManager {

    private static final Gson GSON =
            new GsonBuilder().setPrettyPrinting().create();

    private static final TeamDataManager INSTANCE =
            new TeamDataManager();

    private final Map<String, TeamInfo> teams =
            new LinkedHashMap<>();

    private final Map<String, String> playerTeams =
            new LinkedHashMap<>();

    private Path filePath;

    // 데이터 로딩에 성공했는지 확인
    private boolean loaded = false;

    // TAB 팀 심볼 표시 여부
    private boolean tabEnabled = false;

    private TeamDataManager() {}

    public static TeamDataManager getInstance() {
        return INSTANCE;
    }

    // 데이터 불러오기
    public void load(MinecraftServer server) {

        loaded = false;

        filePath = server.getWorldPath(LevelResource.ROOT)
                .resolve("universal_nickname/teams.json");

        Map<String, TeamInfo> loadedTeams =
                new LinkedHashMap<>();

        Map<String, String> loadedPlayerTeams =
                new LinkedHashMap<>();

        try {
            Files.createDirectories(filePath.getParent());

            if (Files.exists(filePath)) {

                String json = Files.readString(
                        filePath,
                        StandardCharsets.UTF_8
                );

                TeamDataFile data =
                        GSON.fromJson(json, TeamDataFile.class);

                if (data != null) {

                    tabEnabled = data.tabEnabled;

                    // 팀 데이터 검증
                    if (data.teams != null) {
                        data.teams.forEach((id, team) -> {

                            if (id == null || id.isBlank()
                                    || team == null
                                    || team.getDisplayName() == null
                                    || team.getDisplayName().isBlank()
                                    || team.getColor() == null
                                    || team.getColor().isBlank()) {
                                return;
                            }

                            loadedTeams.put(id, team);
                        });
                    }

                    // 플레이어 소속 데이터 검증
                    if (data.playerTeams != null) {
                        data.playerTeams.forEach((uuid, teamId) -> {

                            if (uuid == null || teamId == null) {
                                return;
                            }

                            if (!loadedTeams.containsKey(teamId)) {
                                return;
                            }

                            try {
                                UUID.fromString(uuid);
                                loadedPlayerTeams.put(uuid, teamId);
                            } catch (IllegalArgumentException ignored) {
                                // 잘못된 UUID 데이터 제외
                            }
                        });
                    }
                }
            }

            // 검증된 데이터만 실제 데이터에 반영
            teams.clear();
            teams.putAll(loadedTeams);

            playerTeams.clear();
            playerTeams.putAll(loadedPlayerTeams);

            loaded = true;

            System.out.println(
                    "[Universal Nickname] Team data loaded! "
                            + "Teams: " + teams.size()
                            + ", Players: " + playerTeams.size()
            );

        } catch (IOException | JsonParseException | IllegalStateException e) {

            // 로딩 실패 시 기존 파일을 덮어쓰지 않도록 보호
            teams.clear();
            playerTeams.clear();

            loaded = false;

            System.err.println(
                    "[Universal Nickname] Failed to load team data! "
                            + "Saving is disabled to protect existing data."
            );

            e.printStackTrace();
        }
    }

    // 데이터 저장
    public void save() {

        if (filePath == null || !loaded) {
            return;
        }

        Path tempPath = filePath.resolveSibling(
                filePath.getFileName() + ".tmp"
        );

        try {
            Files.createDirectories(filePath.getParent());

            TeamDataFile data = new TeamDataFile();

            data.teams.putAll(teams);
            data.playerTeams.putAll(playerTeams);
            data.tabEnabled = tabEnabled;

            // 임시 파일에 먼저 저장
            Files.writeString(
                    tempPath,
                    GSON.toJson(data),
                    StandardCharsets.UTF_8
            );

            // 임시 파일을 원본 파일로 교체
            try {
                Files.move(
                        tempPath,
                        filePath,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );

            } catch (IOException atomicException) {

                // 원자적 이동을 지원하지 않는 파일 시스템 대응
                Files.move(
                        tempPath,
                        filePath,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

        } catch (IOException e) {

            System.err.println(
                    "[Universal Nickname] Failed to save team data!"
            );

            e.printStackTrace();
        }
    }

    // 팀 생성
    public boolean createTeam(
            String teamId,
            String displayName,
            String color,
            UUID leader
    ) {

        if (teams.containsKey(teamId)) {
            return false;
        }

        if (leader != null &&
                playerTeams.containsKey(leader.toString())) {
            return false;
        }

        teams.put(
                teamId,
                new TeamInfo(displayName, color, leader)
        );

        if (leader != null) {
            playerTeams.put(leader.toString(), teamId);
        }

        save();
        return true;
    }

    // 팀장 확인
    public boolean isLeader(UUID uuid, String teamId) {

        TeamInfo team = teams.get(teamId);

        return team != null
                && uuid != null
                && uuid.equals(team.getLeader());
    }

    // 팀장 권한 이전
    public boolean transferLeader(
            UUID currentLeader,
            UUID newLeader
    ) {

        if (currentLeader == null || newLeader == null) {
            return false;
        }

        String teamId =
                playerTeams.get(currentLeader.toString());

        if (teamId == null) {
            return false;
        }

        TeamInfo team = teams.get(teamId);

        if (team == null) {
            return false;
        }

        if (!currentLeader.equals(team.getLeader())) {
            return false;
        }

        String targetTeam =
                playerTeams.get(newLeader.toString());

        if (!teamId.equals(targetTeam)) {
            return false;
        }

        if (currentLeader.equals(newLeader)) {
            return false;
        }

        team.setLeader(newLeader);

        save();
        return true;
    }

    // 플레이어 팀 가입 및 이동
    public void setPlayerTeam(UUID uuid, String teamId) {

        if (uuid == null || !teams.containsKey(teamId)) {
            return;
        }

        playerTeams.put(uuid.toString(), teamId);
        save();
    }

    // 플레이어 팀 탈퇴
    public void removePlayer(UUID uuid) {

        if (uuid == null) {
            return;
        }

        playerTeams.remove(uuid.toString());
        save();
    }

    // 팀 해체
    public void disbandTeam(String teamId) {

        if (!teams.containsKey(teamId)) {
            return;
        }

        teams.remove(teamId);

        playerTeams.entrySet().removeIf(
                entry -> teamId.equals(entry.getValue())
        );

        save();
    }

    // 팀 심볼 변경
    public boolean setTeamSymbol(String teamId, String symbol) {

        TeamInfo team = teams.get(teamId);

        if (team == null || symbol == null) {
            return false;
        }

        team.setSymbol(symbol);
        save();

        return true;
    }

    // 팀 색상 변경
    public boolean setTeamColor(String teamId, String color) {

        TeamInfo team = teams.get(teamId);

        if (team == null || color == null || color.isBlank()) {
            return false;
        }

        team.setColor(color);
        save();

        return true;
    }

    // TAB 팀 심볼 표시 설정
    public void setTabEnabled(boolean enabled) {

        this.tabEnabled = enabled;
        save();
    }

    // TAB 팀 심볼 표시 여부 확인
    public boolean isTabEnabled() {
        return tabEnabled;
    }

    // 플레이어의 팀 ID 확인
    public String getPlayerTeam(UUID uuid) {

        if (uuid == null) {
            return null;
        }

        return playerTeams.get(uuid.toString());
    }

    // 팀 정보 확인
    public TeamInfo getTeam(String teamId) {
        return teams.get(teamId);
    }

    // 전체 팀 확인
    public Map<String, TeamInfo> getTeams() {
        return Map.copyOf(teams);
    }

    // 팀 정보 클래스
    public static class TeamInfo {

        private String displayName;
        private String color;
        private UUID leader;
        private String symbol = "";

        public TeamInfo(
                String displayName,
                String color,
                UUID leader
        ) {
            this.displayName = displayName;
            this.color = color;
            this.leader = leader;
            this.symbol = "";
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getColor() {
            return color;
        }

        public UUID getLeader() {
            return leader;
        }

        public String getSymbol() {
            return symbol == null ? "" : symbol;
        }

        public void setLeader(UUID leader) {
            this.leader = leader;
        }

        public void setColor(String color) {
            this.color = color;
        }

        public void setSymbol(String symbol) {
            this.symbol = symbol;
        }
    }

    // JSON 저장 및 불러오기용 클래스
    private static class TeamDataFile {

        private Map<String, TeamInfo> teams =
                new LinkedHashMap<>();

        private Map<String, String> playerTeams =
                new LinkedHashMap<>();

        private boolean tabEnabled = false;
    }
}
