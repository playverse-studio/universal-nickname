package io.github.playverse.nickname.api;

import io.github.playverse.nickname.data.DataManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Reads and changes player nicknames and nickname colors.
 *
 * <p>Changes are saved with the world and synced to every connected client. Offline players are supported.
 * All methods must be called on the server thread.
 */
public final class Nicknames {

    /** The maximum nickname length, in Unicode code points. */
    public static final int MAX_LENGTH = 16;

    private Nicknames() {}

    /**
     * Returns the nickname set for a player.
     *
     * @param player the player's UUID
     * @return the nickname, or {@code null} if none is set
     * @see #nameOf(UUID, String)
     */
    @Nullable
    public static String get(UUID player) {
        return DataManager.getInstance().getNickname(player);
    }

    /**
     * Returns the nickname color set for a player.
     *
     * @param player the player's UUID
     * @return the color, or {@code null} if none is set
     */
    @Nullable
    public static ChatFormatting getColor(UUID player) {
        return DataManager.getInstance().getColor(player);
    }

    /**
     * Sets a player's nickname.
     *
     * @param player   the player's UUID
     * @param nickname the new nickname, or {@code null} to reset it
     * @throws IllegalArgumentException if the nickname is not {@linkplain #isValid(String) valid}
     * @throws IllegalStateException    if no server is running
     */
    public static void set(UUID player, @Nullable String nickname) {
        if (nickname != null && !isValid(nickname)) throw new IllegalArgumentException("Invalid nickname: " + nickname);
        DataManager.getInstance().setNickname(player, nickname);
    }

    /**
     * Sets a player's nickname color. It applies to the account name if the player has no nickname.
     *
     * @param player the player's UUID
     * @param color  the new color, or {@code null} to reset it
     * @throws IllegalArgumentException if the value is not a color, such as {@link ChatFormatting#BOLD}
     * @throws IllegalStateException    if no server is running
     */
    public static void setColor(UUID player, @Nullable ChatFormatting color) {
        if (color != null && !color.isColor()) throw new IllegalArgumentException("Not a color: " + color.getName());
        DataManager.getInstance().setColor(player, color);
    }

    /**
     * Resets a player's nickname, keeping the color.
     *
     * @param player the player's UUID
     * @throws IllegalStateException if no server is running
     */
    public static void reset(UUID player) {
        set(player, null);
    }

    /**
     * Resets a player's nickname color, keeping the nickname.
     *
     * @param player the player's UUID
     * @throws IllegalStateException if no server is running
     */
    public static void resetColor(UUID player) {
        setColor(player, null);
    }

    /**
     * Checks whether a nickname can be passed to {@link #set(UUID, String)}.
     *
     * @param nickname the nickname to check
     * @return {@code true} if it is not blank and has at most {@link #MAX_LENGTH} characters
     */
    public static boolean isValid(String nickname) {
        return !nickname.isBlank() && nickname.codePointCount(0, nickname.length()) <= MAX_LENGTH;
    }

    /**
     * Returns the name to show for a player.
     *
     * @param player the player
     * @return the nickname, or the account name if none is set
     */
    public static String nameOf(Player player) {
        return nameOf(player.getUUID(), player.getGameProfile().getName());
    }

    /**
     * Returns the name to show for a player who may be offline.
     *
     * @param player   the player's UUID
     * @param fallback the name to use if no nickname is set
     * @return the nickname, or {@code fallback} if none is set
     */
    public static String nameOf(UUID player, String fallback) {
        String nickname = get(player);
        return nickname == null ? fallback : nickname;
    }

    /**
     * Returns the name to show for a player, with the nickname color applied.
     *
     * @param player the player
     * @return a new component with the nickname or account name
     */
    public static MutableComponent displayNameOf(Player player) {
        return displayNameOf(player.getUUID(), player.getGameProfile().getName());
    }

    /**
     * Returns the name to show for a player who may be offline, with the nickname color applied.
     *
     * @param player   the player's UUID
     * @param fallback the name to use if no nickname is set
     * @return a new component with the nickname or {@code fallback}
     */
    public static MutableComponent displayNameOf(UUID player, String fallback) {
        MutableComponent name = Component.literal(nameOf(player, fallback));
        ChatFormatting color = getColor(player);
        return color == null ? name : name.withStyle(color);
    }
}
