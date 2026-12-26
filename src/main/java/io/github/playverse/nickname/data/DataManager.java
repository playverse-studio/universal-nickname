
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
import java.nio.file.AtomicMoveNotSupportedException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class DataManager {

    private static final Gson GSON =
            new GsonBuilder().setPrettyPrinting().create();

    private static final DataManager INSTANCE =
            new DataManager();

    private final Map<String, String> nicknames =
            new LinkedHashMap<>();

    private final Map<String, String> nicknameColors =
            new LinkedHashMap<>();

    private Path filePath;
    private boolean loaded = false;

    private DataManager() {}

    public static DataManager getInstance() {
        return INSTANCE;
    }

    // 데이터 불러오기
    public void load(MinecraftServer server) {

        loaded = false;

        filePath = server.getWorldPath(LevelResource.ROOT)
                .resolve("universal_nickname/data.json");

        Map<String, String> loadedNicknames =
                new LinkedHashMap<>();

        Map<String, String> loadedColors =
                new LinkedHashMap<>();

        try {
            Files.createDirectories(filePath.getParent());

            if (Files.exists(filePath)) {

                String json = Files.readString(
                        filePath,
                        StandardCharsets.UTF_8
                );

                DataFile data =
                        GSON.fromJson(json, DataFile.class);

                if (data != null) {

                    if (data.nicknames != null) {
                        data.nicknames.forEach((uuid, nickname) -> {

                            if (uuid == null || nickname == null
                                    || nickname.isBlank()) {
                                return;
                            }

                            try {
                                UUID.fromString(uuid);
                                loadedNicknames.put(uuid, nickname);
                            } catch (IllegalArgumentException ignored) {
                            }
                        });
                    }

                    if (data.nicknameColors != null) {
                        data.nicknameColors.forEach((uuid, color) -> {

                            if (uuid == null || color == null
                                    || color.isBlank()) {
                                return;
                            }

                            try {
                                UUID.fromString(uuid);
                                loadedColors.put(
                                        uuid,
                                        color.toLowerCase()
                                );
                            } catch (IllegalArgumentException ignored) {
                            }
                        });
                    }
                }
            }

            nicknames.clear();
            nicknames.putAll(loadedNicknames);

            nicknameColors.clear();
            nicknameColors.putAll(loadedColors);

            loaded = true;

            System.out.println(
                    "[Universal Nickname] Data loaded! Nicknames: "
                            + nicknames.size()
                            + ", Colors: "
                            + nicknameColors.size()
            );

        } catch (IOException | JsonParseException | IllegalStateException e) {

            nicknames.clear();
            nicknameColors.clear();
            loaded = false;

            System.err.println(
                    "[Universal Nickname] Failed to load nickname data! "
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

            DataFile data = new DataFile();
            data.nicknames.putAll(nicknames);
            data.nicknameColors.putAll(nicknameColors);

            Files.writeString(
                    tempPath,
                    GSON.toJson(data),
                    StandardCharsets.UTF_8
            );

            try {
                Files.move(
                        tempPath,
                        filePath,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );

            } catch (AtomicMoveNotSupportedException e) {

                Files.move(
                        tempPath,
                        filePath,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

        } catch (IOException e) {

            System.err.println(
                    "[Universal Nickname] Failed to save nickname data!"
            );

            e.printStackTrace();
        }
    }

    // 닉네임 확인
    public String getNickname(UUID uuid) {

        if (uuid == null) {
            return null;
        }

        return nicknames.get(uuid.toString());
    }

    // 닉네임 설정
    public void setNickname(UUID uuid, String nickname) {

        if (uuid == null || nickname == null || nickname.isBlank()) {
            return;
        }

        nicknames.put(uuid.toString(), nickname);
        save();
    }

    // 닉네임 초기화
    public void resetNickname(UUID uuid) {

        if (uuid == null) {
            return;
        }

        nicknames.remove(uuid.toString());
        save();
    }

    // 개인 닉네임 색상 확인
    public String getNicknameColor(UUID uuid) {

        if (uuid == null) {
            return null;
        }

        return nicknameColors.get(uuid.toString());
    }

    // 개인 닉네임 색상 설정
    public void setNicknameColor(UUID uuid, String color) {

        if (uuid == null || color == null || color.isBlank()) {
            return;
        }

        nicknameColors.put(
                uuid.toString(),
                color.toLowerCase()
        );

        save();
    }

    // 개인 닉네임 색상 초기화
    public void resetNicknameColor(UUID uuid) {

        if (uuid == null) {
            return;
        }

        nicknameColors.remove(uuid.toString());
        save();
    }

    // JSON 저장 및 불러오기용 클래스
    private static class DataFile {

        private Map<String, String> nicknames =
                new LinkedHashMap<>();

        private Map<String, String> nicknameColors =
                new LinkedHashMap<>();
    }
}
