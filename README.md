# onlyTP

轻量级的 Minecraft Forge 传送模组。玩家无需开启作弊权限，即可通过指令传送到指定坐标或其他玩家身边，并支持跨维度传送与 Tab 自动补全。

- Minecraft 1.20.1
- Forge 47.3.22 及以上
- Java 17
- 服务端安装即可，客户端可选安装（语言文件在客户端生效）

## 指令

| 指令 | 说明 | 可用对象 | Tab 补全 |
| --- | --- | --- | --- |
| `/otp <x> <y> <z> [dimension]` | 传送到指定坐标；省略维度时传送到当前维度 | 所有玩家 | 维度 ID |
| `/tpp <player>` | 传送到指定玩家所在位置，支持跨维度 | 所有玩家 | 在线玩家名 |
| `/manage <player> <on\|off>` | 启用或禁用指定玩家的传送功能 | 仅 OP（权限等级 2） | 在线玩家名、on/off |

坐标支持小数，例如 `123.456 64.75 -0.001`。传送前会校验坐标是否合法，并触发 Forge 的传送事件，因此可被领地、保护类模组正常拦截。

### 示例

```
/otp 100 70 200
/otp 0 80 0 minecraft:the_nether
/otp 123.456 64.75 -0.001
/tpp Steve
/manage Steve off
```

## 权限

- `/otp` 与 `/tpp` 默认对所有玩家开放，不依赖 `cheats` 或 OP 权限。
- `/manage` 需要权限等级 2（OP），用于关闭某个玩家的传送功能。
- 被 `/manage <player> off` 禁用的玩家无法使用 `/otp` 和 `/tpp`；开关状态会随玩家存档保存，死亡重生或从末地返回后依然有效。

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

A lightweight teleportation mod for Minecraft Forge. Players can teleport to coordinates or to other players, across dimensions, without enabling cheats.

## Commands

| Command | Description | Who | Tab completion |
| --- | --- | --- | --- |
| `/otp <x> <y> <z> [dimension]` | Teleport to coordinates; current dimension when omitted | Everyone | Dimension IDs |
| `/tpp <player>` | Teleport to another player, cross-dimension supported | Everyone | Online player names |
| `/manage <player> <on\|off>` | Enable or disable a player's teleport features | OP only (permission level 2) | Online player names, on/off |

Coordinates accept decimals, e.g. `123.456 64.75 -0.001`. Every teleport validates its target position and fires Forge's teleport event, so protection mods can intercept it.

## Build

```bash
./gradlew build
```

The jar is generated at `build/libs/onlytp-<version>.jar`.

## License

MITNC License, see [LICENSE](LICENSE).
