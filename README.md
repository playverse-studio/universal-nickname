# Universal Nickname

닉네임과 닉네임 색상을 관리하는 Fabric 모드 (Minecraft 1.21.1)

## 명령어

| 명령어 | 설명 |
|---|---|
| `/nick` | 내 닉네임 확인 |
| `/nick set <이름>` | 닉네임 설정 (최대 16자) |
| `/nick color <색상>` | 닉네임 색상 설정 |
| `/nick reset`, `/nick color reset` | 초기화 |

## API

`io.github.playverse.nickname.api.Nicknames`만 쓰면 됩니다. 저장과 클라이언트 동기화는 자동으로 처리됩니다.

```kotlin
Nicknames.nameOf(player)
Nicknames.displayNameOf(player)

Nicknames.set(player.uuid, "피카츄")
Nicknames.setColor(player.uuid, ChatFormatting.YELLOW)
Nicknames.reset(player.uuid)
```

| 메서드 | 반환 |
|---|---|
| `get(uuid)`, `getColor(uuid)` | 설정한 값, 없으면 `null` |
| `nameOf(player)`, `nameOf(uuid, fallback)` | 닉네임, 없으면 계정 이름이나 `fallback` |
| `displayNameOf(player)`, `displayNameOf(uuid, fallback)` | 위와 같고 색상까지 적용된 `Component` |
| `isValid(nickname)` | 쓸 수 있는 닉네임인지 |

- 서버 스레드에서만 호출하세요.
- `set`과 `setColor`는 서버가 실행 중일 때만 쓸 수 있고, 잘못된 값이면 `IllegalArgumentException`을 던집니다.

### 의존성 추가

`settings.gradle.kts`

```kotlin
includeBuild("mods/universal-nickname")
```

`build.gradle.kts`

```kotlin
implementation("io.github.playverse:universal-nickname") {
	targetConfiguration = "namedElements"
	isTransitive = false
}
```

`fabric.mod.json`

```json
"depends": { "universal_nickname": "*" }
```
