package io.github.playverse.nickname.nickname;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.playverse.nickname.data.DataManager;
import io.github.playverse.nickname.network.NicknameNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class NicknameCommand {

    private static final int MAX_LENGTH = 16;
    private static final List<String> COLORS =
            List.of("red", "blue", "green", "yellow", "aqua", "gold", "light_purple", "white");

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(literal("nick")
                .executes(NicknameCommand::show)
                .then(literal("set")
                        .then(argument("name", StringArgumentType.greedyString()).executes(NicknameCommand::set)))
                .then(literal("reset").executes(NicknameCommand::reset))
                .then(literal("color")
                        .then(literal("reset").executes(NicknameCommand::resetColor))
                        .then(argument("color", StringArgumentType.word())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(COLORS, builder))
                                .executes(NicknameCommand::setColor))));
    }

    private static int show(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        DataManager data = DataManager.getInstance();
        String nickname = Objects.requireNonNullElse(data.getNickname(player.getUUID()), player.getName().getString());
        String color = Objects.requireNonNullElse(data.getNicknameColor(player.getUUID()), "기본값");
        return reply(context, Component.literal("현재 닉네임: " + nickname + "\n닉네임 색상: " + color));
    }

    private static int set(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        String nickname = StringArgumentType.getString(context, "name").trim();
        if (nickname.isBlank()) return fail(context, "닉네임은 비워 둘 수 없습니다");
        if (nickname.codePointCount(0, nickname.length()) > MAX_LENGTH) {
            return fail(context, "닉네임은 " + MAX_LENGTH + "자를 초과할 수 없습니다");
        }

        DataManager.getInstance().setNickname(player.getUUID(), nickname);
        NicknameNetworking.broadcast(player);
        return reply(context, Component.literal("닉네임을 '" + nickname + "'(으)로 설정했습니다"));
    }

    private static int reset(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        DataManager.getInstance().resetNickname(player.getUUID());
        NicknameNetworking.broadcast(player);
        return reply(context, Component.literal("닉네임을 초기화했습니다"));
    }

    private static int setColor(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        String color = StringArgumentType.getString(context, "color").toLowerCase(Locale.ROOT);
        if (!COLORS.contains(color)) return fail(context, "사용할 수 없는 색상입니다");

        DataManager.getInstance().setNicknameColor(player.getUUID(), color);
        NicknameNetworking.broadcast(player);
        return reply(context, Component.literal("닉네임 색상을 '")
                .append(Component.literal(color).withStyle(ChatFormatting.getByName(color)))
                .append("'(으)로 설정했습니다"));
    }

    private static int resetColor(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        DataManager.getInstance().resetNicknameColor(player.getUUID());
        NicknameNetworking.broadcast(player);
        return reply(context, Component.literal("닉네임 색상을 초기화했습니다"));
    }

    private static int reply(CommandContext<CommandSourceStack> context, Component message) {
        context.getSource().sendSuccess(() -> message, false);
        return 1;
    }

    private static int fail(CommandContext<CommandSourceStack> context, String message) {
        context.getSource().sendFailure(Component.literal(message));
        return 0;
    }
}
