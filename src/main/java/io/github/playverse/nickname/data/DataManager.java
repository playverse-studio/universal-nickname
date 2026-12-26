package io.github.playverse.nickname.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import io.github.playverse.nickname.UniversalNickname;
import io.github.playverse.nickname.network.NicknameNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

public class DataManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final DataManager INSTANCE = new DataManager();

    private final Map<UUID, String> nicknames = new LinkedHashMap<>();
    private final Map<UUID, ChatFormatting> colors = new LinkedHashMap<>();

    private MinecraftServer server;
    private Path file;
    private boolean loaded;

    private DataManager() {}

    public static DataManager getInstance() {
        return INSTANCE;
    }

    public void load(MinecraftServer server) {
        this.server = server;
        file = server.getWorldPath(LevelResource.ROOT).resolve("universal_nickname/data.json");
        loaded = false;
        nicknames.clear();
        colors.clear();

        try {
            DataFile data = Files.exists(file) ? GSON.fromJson(Files.readString(file), DataFile.class) : null;
            if (data != null) {
                read(data.nicknames, nicknames, name -> name.isBlank() ? null : name);
                read(data.nicknameColors, colors, ChatFormatting::getByName);
            }
            loaded = true;
        } catch (IOException | JsonParseException e) {
            UniversalNickname.LOGGER.error("Failed to load {}. Saving is disabled to protect it.", file, e);
        }
    }

    public void unload() {
        server = null;
        loaded = false;
        nicknames.clear();
        colors.clear();
    }

    public String getNickname(UUID player) {
        return nicknames.get(player);
    }

    public ChatFormatting getColor(UUID player) {
        return colors.get(player);
    }

    public void setNickname(UUID player, String nickname) {
        update(nicknames, player, nickname);
    }

    public void setColor(UUID player, ChatFormatting color) {
        update(colors, player, color);
    }

    private <T> void update(Map<UUID, T> map, UUID player, T value) {
        if (server == null) throw new IllegalStateException("Nicknames can only be changed while a server is running");
        if (value == null) map.remove(player);
        else map.put(player, value);
        save();
        NicknameNetworking.broadcast(server, player);
    }

    private void save() {
        if (!loaded) return;

        DataFile data = new DataFile(new LinkedHashMap<>(), new LinkedHashMap<>());
        nicknames.forEach((player, nickname) -> data.nicknames.put(player.toString(), nickname));
        colors.forEach((player, color) -> data.nicknameColors.put(player.toString(), color.getName()));

        try {
            Files.createDirectories(file.getParent());
            Path temp = file.resolveSibling("data.json.tmp");
            Files.writeString(temp, GSON.toJson(data));
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            UniversalNickname.LOGGER.error("Failed to save {}", file, e);
        }
    }

    private static <T> void read(Map<String, String> from, Map<UUID, T> to, Function<String, T> parser) {
        if (from == null) return;
        from.forEach((player, text) -> {
            T value = text == null ? null : parser.apply(text);
            if (value == null) return;
            try {
                to.put(UUID.fromString(player), value);
            } catch (IllegalArgumentException e) {
                UniversalNickname.LOGGER.warn("Ignoring invalid player UUID {}", player);
            }
        });
    }

    private record DataFile(Map<String, String> nicknames, Map<String, String> nicknameColors) {}
}
