package io.github.playverse.nickname.nickname;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.playverse.config.api.Option;
import io.github.playverse.nickname.NicknameConfig;
import io.github.playverse.nickname.api.Nicknames;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Locale;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class NicknameCommand {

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
        ChatFormatting color = Nicknames.getColor(player.getUUID());
        return reply(context, Component.literal("현재 닉네임: " + Nicknames.nameOf(player)
                + "\n닉네임 색상: " + (color == null ? "기본값" : color.getName())));
    }

    private static int set(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        if (!isAllowed(context, NicknameConfig.CAN_RENAME)) return fail(context, "닉네임은 관리자만 바꿀 수 있습니다");
        ServerPlayer player = context.getSource().getPlayerOrException();
        String nickname = StringArgumentType.getString(context, "name").trim();
        if (!Nicknames.isValid(nickname)) return fail(context, "닉네임은 1~" + Nicknames.MAX_LENGTH + "자여야 합니다");

        Nicknames.set(player.getUUID(), nickname);
        return reply(context, Component.literal("닉네임을 '" + nickname + "'(으)로 설정했습니다"));
    }

    private static int reset(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        if (!isAllowed(context, NicknameConfig.CAN_RENAME)) return fail(context, "닉네임은 관리자만 바꿀 수 있습니다");
        ServerPlayer player = context.getSource().getPlayerOrException();
        Nicknames.reset(player.getUUID());
        return reply(context, Component.literal("닉네임을 초기화했습니다"));
    }

    private static int setColor(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        if (!isAllowed(context, NicknameConfig.CAN_RECOLOR)) return fail(context, "닉네임 색상은 관리자만 바꿀 수 있습니다");
        ServerPlayer player = context.getSource().getPlayerOrException();
        String name = StringArgumentType.getString(context, "color").toLowerCase(Locale.ROOT);
        if (!COLORS.contains(name)) return fail(context, "사용할 수 없는 색상입니다");

        ChatFormatting color = ChatFormatting.getByName(name);
        Nicknames.setColor(player.getUUID(), color);
        return reply(context, Component.literal("닉네임 색상을 '")
                .append(Component.literal(name).withStyle(color))
                .append("'(으)로 설정했습니다"));
    }

    private static int resetColor(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        if (!isAllowed(context, NicknameConfig.CAN_RECOLOR)) return fail(context, "닉네임 색상은 관리자만 바꿀 수 있습니다");
        ServerPlayer player = context.getSource().getPlayerOrException();
        Nicknames.resetColor(player.getUUID());
        return reply(context, Component.literal("닉네임 색상을 초기화했습니다"));
    }

    private static boolean isAllowed(CommandContext<CommandSourceStack> context, Option<Boolean> option) {
        return option.getValue() || context.getSource().hasPermission(2);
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
