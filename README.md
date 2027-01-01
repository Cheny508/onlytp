# onlyTP

轻量级的 Minecraft Forge 传送模组。玩家无需开启作弊权限，即可通过指令传送到指定坐标、其他玩家或上次死亡地点，并支持撤销最近一次传送、跨维度传送与 Tab 自动补全。

- Minecraft 1.20.1
- Forge 47.3.22 及以上
- Java 17
- 服务端安装即可，客户端可选安装（语言文件在客户端生效，内置简体中文、繁體中文和英文）

## 指令

| 指令 | 说明 | 可用对象 | Tab 补全 |
| --- | --- | --- | --- |
| `/otp <x> <y> <z> [dimension]` | 传送到指定坐标；省略维度时传送到当前维度 | 所有玩家 | 维度 ID |
| `/tpp <player>` | 传送到指定玩家所在位置，支持跨维度 | 所有玩家 | 在线玩家名 |
| `/grave` | 传送到上次死亡地点，支持跨维度 | 所有玩家 | 无 |
| `/back` | 返回最近一次 `/otp`、`/tpp` 或 `/grave` 传送前的地点；使用后清除记录 | 所有玩家 | 无 |
| `/manage <player> <on\|off>` | 启用或禁用指定玩家的传送功能，支持离线玩家 | 仅 OP（权限等级 2） | 在线玩家名、on/off |

坐标支持小数，例如 `123.456 64.75 -0.001`。传送前会校验坐标是否合法，并触发 Forge 的传送事件，因此可被领地、保护类模组正常拦截。

死亡地点在玩家死亡重生时记录，随玩家存档保存，服务器重启后仍然有效。`/back` 只保存最近一次成功传送前的位置；如果 `/back` 本身失败（例如被保护模组取消），记录不会丢失。

### 示例

```
/otp 100 70 200
/otp 0 80 0 minecraft:the_nether
/otp 123.456 64.75 -0.001
/tpp Steve
/grave
/back
/manage Steve off
/manage 069a79f4-44e9-4726-a5be-fca90e38aaf5 off
```

## 权限

- `/otp`、`/tpp`、`/grave`、`/back` 默认对所有玩家开放，不依赖 `cheats` 或 OP 权限。
- `/manage` 需要权限等级 2（OP），用于关闭某个玩家的传送功能。
- 被 `/manage <player> off` 禁用的玩家无法使用 `/otp`、`/tpp`、`/grave` 和 `/back`；开关状态按玩家 UUID 保存在世界数据中，支持离线管理，并在重启后保留。
- `/manage` 的玩家参数支持在线玩家名、服务器资料缓存中的离线玩家名或玩家 UUID；无法解析名称时请直接输入该玩家的 UUID。离线模式服务器也可以直接输入尚未加入过的玩家名。Tab 补全目前列出在线玩家名，离线玩家请手动输入。

## 安装

1. 安装对应版本的 Minecraft Forge（1.20.1，47.3.22 及以上）。
2. 将构建产物 `onlytp-<version>.jar` 放入服务端的 `mods` 目录。
3. 启动服务器。

## 构建

```bash
./gradlew build
```

产物位于 `build/libs/onlytp-<version>.jar`。修改模组名称、版本、作者等信息请编辑 `gradle.properties`。

## 许可证

MITNC License，详见 [LICENSE](LICENSE)。

---

# onlyTP (English)

A lightweight teleportation mod for Minecraft Forge. Players can teleport to coordinates, to other players, or to their last death location, and can undo their most recent teleport. Cross-dimension teleport and Tab completion are supported without enabling cheats.

## Commands

| Command | Description | Who | Tab completion |
| --- | --- | --- | --- |
| `/otp <x> <y> <z> [dimension]` | Teleport to coordinates; current dimension when omitted | Everyone | Dimension IDs |
| `/tpp <player>` | Teleport to another player, cross-dimension supported | Everyone | Online player names |
| `/grave` | Teleport to your last death location, cross-dimension supported | Everyone | None |
| `/back` | Return to the location before the most recent `/otp`, `/tpp`, or `/grave` teleport; the saved point is cleared after use | Everyone | None |
| `/manage <player> <on\|off>` | Enable or disable a player's teleport features, including offline players | OP only (permission level 2) | Online player names, on/off |

Coordinates accept decimals, e.g. `123.456 64.75 -0.001`. Every teleport validates its target position and fires Forge's teleport event, so protection mods can intercept it.

The death location is recorded when the player respawns after death and is stored with the player's data, so it survives server restarts. `/back` stores only the origin of the most recent successful teleport; if a `/back` attempt is cancelled, the saved point is kept.

### Examples

```
/otp 100 70 200
/otp 0 80 0 minecraft:the_nether
/tpp Steve
/grave
/back
/manage Steve off
```

## Permissions

- `/otp`, `/tpp`, `/grave`, and `/back` are available to all players and do not require cheats or OP.
- `/manage` requires permission level 2 (OP).
- A player disabled with `/manage <player> off` cannot use `/otp`, `/tpp`, `/grave`, or `/back`. The state is stored by player UUID in world data, so offline players can be managed and the state survives restarts.
- The player argument of `/manage` accepts an online player name, an offline player name from the server's profile cache, or a player UUID. If a name cannot be resolved, enter the player's UUID directly. Offline-mode servers also accept names that have never joined. Tab completion lists online player names; enter offline players manually.

## Build

```bash
./gradlew build
```

The jar is generated at `build/libs/onlytp-<version>.jar`.

## License

MITNC License, see [LICENSE](LICENSE).
