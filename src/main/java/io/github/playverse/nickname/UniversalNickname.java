
package io.github.playverse.nickname;

import io.github.playverse.nickname.data.DataManager;
import io.github.playverse.nickname.data.TeamDataManager;
import io.github.playverse.nickname.network.NicknameNetworking;
import io.github.playverse.nickname.network.TeamNetworking;
import io.github.playverse.nickname.nickname.NicknameCommand;
import io.github.playverse.nickname.team.TeamChatManager;
import io.github.playverse.nickname.team.TeamCommand;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public class UniversalNickname implements ModInitializer {

	public static final String MOD_ID = "universal_nickname";

	@Override
	public void onInitialize() {

		// 네트워크 초기화
		NicknameNetworking.register();
		TeamNetworking.register();

		// 팀 채팅 이벤트 등록
		TeamChatManager.registerEvents();

		// 서버 시작 시 데이터 불러오기
		ServerLifecycleEvents.SERVER_STARTING.register(server -> {
			DataManager.getInstance().load(server);
			TeamDataManager.getInstance().load(server);
		});

		// 서버 종료 시 데이터 저장 및 임시 상태 초기화
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			DataManager.getInstance().save();
			TeamDataManager.getInstance().save();
			TeamChatManager.clear();
		});

		// 명령어 등록
		CommandRegistrationCallback.EVENT.register(
				(dispatcher, registryAccess, environment) -> {
					NicknameCommand.register(dispatcher);
					TeamCommand.register(dispatcher);
					TeamChatManager.registerCommands(dispatcher);
				}
		);

		System.out.println("[Universal Nickname] Mod initialized!");
	}
}
