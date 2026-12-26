package io.github.playverse.nickname.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import io.github.playverse.nickname.UniversalNickname;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/** 닉네임과 닉네임 색상을 월드 폴더의 universal_nickname/data.json에 보관한다. */
public class DataManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final DataManager INSTANCE = new DataManager();

    private final Map<String, String> nicknames = new LinkedHashMap<>();
    private final Map<String, String> nicknameColors = new LinkedHashMap<>();

    private Path file;
    // 읽기에 실패한 파일을 빈 데이터로 덮어쓰지 않기 위한 표시
    private boolean loaded;

    private DataManager() {}

    public static DataManager getInstance() {
        return INSTANCE;
    }

    public void load(MinecraftServer server) {
        file = server.getWorldPath(LevelResource.ROOT).resolve("universal_nickname/data.json");
        loaded = false;
        nicknames.clear();
        nicknameColors.clear();

        try {
            DataFile data = Files.exists(file) ? GSON.fromJson(Files.readString(file), DataFile.class) : null;
            if (data != null) {
                copyValid(data.nicknames, nicknames);
                copyValid(data.nicknameColors, nicknameColors);
                nicknameColors.replaceAll((uuid, color) -> color.toLowerCase(Locale.ROOT));
            }
            loaded = true;
        } catch (IOException | JsonParseException e) {
            UniversalNickname.LOGGER.error("Failed to load {}. Saving is disabled to protect it.", file, e);
        }
    }

    public void save() {
        if (!loaded) return;

        try {
            Files.createDirectories(file.getParent());
            // 저장 도중 꺼져도 기존 파일이 깨지지 않도록 임시 파일을 거친다
            Path temp = file.resolveSibling("data.json.tmp");
            Files.writeString(temp, GSON.toJson(new DataFile(nicknames, nicknameColors)));
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            UniversalNickname.LOGGER.error("Failed to save {}", file, e);
        }
    }

    /** 설정하지 않았으면 null */
    public String getNickname(UUID uuid) {
        return nicknames.get(uuid.toString());
    }

    public void setNickname(UUID uuid, String nickname) {
        nicknames.put(uuid.toString(), nickname);
        save();
    }

    public void resetNickname(UUID uuid) {
        nicknames.remove(uuid.toString());
        save();
    }

    /** 설정하지 않았으면 null */
    public String getNicknameColor(UUID uuid) {
        return nicknameColors.get(uuid.toString());
    }

    public void setNicknameColor(UUID uuid, String color) {
        nicknameColors.put(uuid.toString(), color);
        save();
    }

    public void resetNicknameColor(UUID uuid) {
        nicknameColors.remove(uuid.toString());
        save();
    }

    private static void copyValid(Map<String, String> from, Map<String, String> to) {
        if (from == null) return;
        from.forEach((uuid, value) -> {
            if (isUuid(uuid) && value != null && !value.isBlank()) to.put(uuid, value);
        });
    }

    private static boolean isUuid(String value) {
        try {
            UUID.fromString(value);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private record DataFile(Map<String, String> nicknames, Map<String, String> nicknameColors) {}
}
